package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapReader.RecapNote;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.ExecutionMode;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.SearchResults;
import org.jetbrains.annotations.NotNull;

import java.io.PrintStream;
import java.util.Set;

/** Routes recap messages to the appropriate stream and flushes interactive prompts. */
final class RecapOutput {
    private final RecapCliMessages messages = new RecapCliMessages();
    private final SearchResultsFormatter searchResultsFormatter = new SearchResultsFormatter();
    private final RecapFormatter recapFormatter = new RecapFormatter();
    private final PrintStream out;
    private final PrintStream err;

    RecapOutput(@NotNull PrintStream out, @NotNull PrintStream err) {
        this.out = out;
        this.err = err;
    }

    void showUsage() {
        err.println(messages.formatUsage());
    }

    void showExecutionMode(@NotNull ExecutionMode mode) {
        out.println(messages.formatExecutionMode(mode));
    }

    void showUnsupportedMode(
            @NotNull ExecutionMode mode,
            @NotNull Set<@NotNull ExecutionMode> available
    ) {
        err.println(messages.formatUnsupportedMode(mode, available));
    }

    void promptForInput(boolean hasChoices) {
        printPrompt(messages.inputPrompt(hasChoices));
    }

    void promptForOtherTopic() {
        printPrompt(messages.otherTopicPrompt());
    }

    private void printPrompt(@NotNull String prompt) {
        out.print(prompt);
        out.flush();
    }

    void showInputProblem(@NotNull RecapInput.InputProblem problem) {
        out.println(messages.formatInputProblem(problem));
    }

    void showUnknownReference() {
        out.println(messages.unknownReference());
    }

    void showNumberedChoices(@NotNull SearchResults results) {
        out.println(searchResultsFormatter.formatNumberedChoices(results));
    }

    void showRecapWithSource(@NotNull RecapNote note) {
        out.println(recapFormatter.formatRecapWithSource(note));
    }

    void showAccessFailure(@NotNull NoteAccessFailure failure) {
        err.println(messages.formatAccessFailure(failure));
    }
}
