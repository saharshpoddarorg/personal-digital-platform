package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteSearch.NoteMatch;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapReader.RecapNote;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.SearchResults;
import io.github.saharshpoddarorg.personaldigitalplatform.text.LineEndings;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;
import java.util.StringJoiner;

/** Renders workflow results as terminal text without writing to a stream. */
final class RecapResultFormatter
{

    @NotNull
    String format(@NotNull RecapView view)
    {
        return switch (view) {
            case RecapView.Search search -> formatNumberedChoices(search.result());
            case RecapView.Note note -> formatRecapWithSource(note.result().note());
        };
    }

    /**
     * Numbers matches from one in selection order, including title, source and ref: token.
     * For an empty result, suggests trying another topic.
     */
    @NotNull
    private static String formatNumberedChoices(@NotNull SearchResults results)
    {
        var matches = results.matches();
        if (matches.isEmpty()) {
            return "No matching sample notes. Try another topic.";
        }
        var lines = new StringJoiner(LineEndings.SYSTEM);
        for (int i = 0; i < matches.size(); i++) {
            lines.add(formatChoice(i + 1, matches.get(i)));
        }
        return lines.toString();
    }

    @NotNull
    private static String formatChoice(int number, @NotNull NoteMatch match)
    {
        String reference = RecapCommandSyntax.formatReference(match.reference());
        // Match the ASCII digits accepted by the command parser in every locale.
        return String.format(Locale.ROOT,
                "%d. %s [%s] %s",
                number, match.title(), match.sourceDescription(), reference);
    }

    /**
     * Includes the title and source, followed by the authored text with its spacing intact.
     * If the recap is absent, directs the reader to the source.
     */
    @NotNull
    private static String formatRecapWithSource(@NotNull RecapNote note)
    {
        var lines = new StringJoiner(LineEndings.SYSTEM);
        lines.add(note.title());
        lines.add("Source: " + note.source());
        var recap = note.authoredRecap();
        if (recap.isPresent()) {
            // The authored block uses LF even on terminals with CRLF line endings.
            lines.add("Authored recap:" + LineEndings.LF + recap.get());
        }
        else {
            lines.add("No authored recap available. See the source note above.");
        }
        return lines.toString();
    }
}
