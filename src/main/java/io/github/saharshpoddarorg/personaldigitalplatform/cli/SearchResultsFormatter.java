package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteSearch.NoteMatch;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.SearchResults;
import org.jetbrains.annotations.NotNull;

import java.util.StringJoiner;

final class SearchResultsFormatter {
    /**
     * Numbers matches from one in selection order, including title, source and ref: token.
     * For an empty result, suggests trying another topic.
     */
    @NotNull String formatNumberedChoices(@NotNull SearchResults results) {
        var matches = results.matches();
        if (matches.isEmpty()) {
            return "No matching sample notes. Try another topic.";
        }
        var lines = new StringJoiner(System.lineSeparator());
        for (int i = 0; i < matches.size(); i++) {
            lines.add(formatChoice(i + 1, matches.get(i)));
        }
        return lines.toString();
    }

    private static @NotNull String formatChoice(int number, @NotNull NoteMatch match) {
        String reference = RecapInput.REFERENCE_PREFIX + match.reference().value();
        return "%d. %s [%s] %s".formatted(number, match.title(), match.sourceDescription(), reference);
    }
}
