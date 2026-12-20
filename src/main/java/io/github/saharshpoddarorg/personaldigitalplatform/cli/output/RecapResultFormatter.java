package io.github.saharshpoddarorg.personaldigitalplatform.cli.output;

import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.NumberedChoices;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.RecapCommandSyntax;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteMatch;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.note.RecapNote;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.result.SearchResults;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.NoteView;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.RecapView;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.SearchView;
import io.github.saharshpoddarorg.personaldigitalplatform.text.LineEndings;
import org.jetbrains.annotations.NotNull;

/** Renders workflow results as terminal text without writing to a stream. */
public final class RecapResultFormatter
{

    @NotNull
    public String format(@NotNull RecapView view)
    {
        return switch (view) {
            case SearchView search -> formatNumberedChoices(search.result());
            case NoteView note -> formatRecapWithSource(note.result().note());
        };
    }

    /**
     * Numbers matches from one in selection order, including title, source and ref: token.
     * For an empty result, suggests trying another topic.
     */
    @NotNull
    private String formatNumberedChoices(@NotNull SearchResults results)
    {
        var matches = results.matches();
        if (matches.isEmpty()) {
            return "No matching sample notes. Try another topic.";
        }
        var lines = LineEndings.SYSTEM.newJoiner();
        for (int i = 0; i < matches.size(); i++) {
            lines.add(formatChoice(i + 1, matches.get(i)));
        }
        return lines.toString();
    }

    @NotNull
    private String formatChoice(int number, @NotNull NoteMatch match)
    {
        String reference = RecapCommandSyntax.formatReference(match.reference());
        return NumberedChoices.label(number, match.title()) + " [" + match.sourceDescription() + "] " + reference;
    }

    /**
     * Includes the title and source, followed by the authored text with its spacing intact.
     * If the recap is absent, directs the reader to the source.
     */
    @NotNull
    private String formatRecapWithSource(@NotNull RecapNote note)
    {
        var lines = LineEndings.SYSTEM.newJoiner();
        lines.add(note.title());
        lines.add("Source: " + note.source());
        var recap = note.authoredRecap();
        if (recap.isPresent()) {
            lines.add("Authored recap:");
            lines.add(LineEndings.SYSTEM.normalize(recap.get()));
        }
        else {
            lines.add("No authored recap available. See the source note above.");
        }
        return lines.toString();
    }
}
