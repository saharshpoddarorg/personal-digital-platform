package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapReader.RecapNote;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.ExecutionMode;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.SearchResults;
import org.jetbrains.annotations.NotNull;

import java.io.PrintStream;
import java.util.List;
import java.util.Set;

/** Routes recap messages to the appropriate stream and flushes interactive prompts. */
final class RecapOutput
{

    private final RecapCliMessages messages = new RecapCliMessages();
    private final RecapResultFormatter resultFormatter = new RecapResultFormatter();
    private final PrintStream out;
    private final PrintStream err;

    RecapOutput(@NotNull PrintStream out, @NotNull PrintStream err)
    {
        this.out = out;
        this.err = err;
    }

    void showExplorationHelp()
    {
        out.println(messages.explorationHelp());
    }

    void showHistory(@NotNull List<String> visits)
    {
        out.println(visits.isEmpty() ? "No visits yet." : "Visit history:");
        visits.forEach(visit -> out.println("  " + visit));
    }

    void showActiveSession(@NotNull RecapSessions sessions)
    {
        out.println("Active session " + sessions.activeNumber() + " of " + sessions.count()
                + ".");
    }

    void showSessions(@NotNull RecapSessions sessions)
    {
        out.println("Sessions:");
        int number = 1;
        for (var focus : sessions.focuses()) {
            String marker = number == sessions.activeNumber() ? "* " : "  ";
            out.println(marker + number + ". " + focus.orElse("Topic prompt"));
            number++;
        }
    }

    void showSnapshotNotice()
    {
        out.println("Restored snapshot. Use " + RecapCommandSyntax.Navigation.REFRESH.token()
                + " to check the source.");
    }

    void showNothingToRefresh()
    {
        out.println("Open a note or search first.");
    }

    void showUnchanged()
    {
        out.println("No change to the displayed result.");
    }

    void showChanged()
    {
        out.println("Result changed. Use " + RecapCommandSyntax.Navigation.BACK.token()
                + " to compare with the previous view.");
    }

    void showRefreshUnavailable()
    {
        out.println("Could not refresh. Keeping the previous snapshot.");
    }

    void showUsage()
    {
        err.println(messages.usage());
    }

    void showExecutionMode(@NotNull ExecutionMode mode)
    {
        out.println(messages.executionMode(mode));
    }

    void showUnsupportedMode(@NotNull ExecutionMode mode, @NotNull Set<@NotNull ExecutionMode> available)
    {
        err.println(messages.unsupportedMode(mode, available));
    }

    void promptForTopic()
    {
        printPrompt(messages.topicPrompt());
    }

    void promptForSelection()
    {
        printPrompt(messages.selectionPrompt());
    }

    void promptForOtherTopic()
    {
        printPrompt(messages.otherTopicPrompt());
    }

    private void printPrompt(@NotNull String prompt)
    {
        out.print(prompt);
        out.flush();
    }

    void showInputError(@NotNull RecapCommandSyntax.InputProblem problem)
    {
        out.println(messages.inputError(problem));
    }

    void showUnknownReference()
    {
        out.println(messages.unknownReference());
    }

    void showNumberedChoices(@NotNull SearchResults results)
    {
        out.println(resultFormatter.formatNumberedChoices(results));
    }

    void showRecapWithSource(@NotNull RecapNote note)
    {
        out.println(resultFormatter.formatRecapWithSource(note));
    }

    void showInputReadFailure()
    {
        err.println(messages.inputReadError());
    }

    void showAccessFailure(@NotNull NoteAccessFailure failure)
    {
        err.println(messages.accessError(failure));
    }
}
