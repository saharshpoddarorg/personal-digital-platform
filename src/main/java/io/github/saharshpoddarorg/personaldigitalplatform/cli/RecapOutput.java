package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.cli.RecapNavigation.Visit;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapRecommendationProvider.Suggestion;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.ExecutionMode;
import org.jetbrains.annotations.NotNull;

import java.io.PrintStream;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/** Routes recap messages to the appropriate stream and flushes interactive prompts. */
final class RecapOutput
{

    private final RevisionFormatter revisionFormatter = new RevisionFormatter();
    private final RecapCliMessages messages = new RecapCliMessages();
    private final RecapResultFormatter resultFormatter = new RecapResultFormatter();
    private final RecapSessionFormatter sessionFormatter = new RecapSessionFormatter();
    private final PrintStream out;
    private final PrintStream err;

    RecapOutput(@NotNull PrintStream out, @NotNull PrintStream err)
    {
        this.out = out;
        this.err = err;
    }

    void showCheckpointHelp()
    {
        out.println(RecapCommandSyntax.PAUSE + " NAME saves all sessions including drafts, history and current responses"
                + " unencrypted in ~/.pdp-study until manually deleted, then exits. Use a new name each time."
                + " Start with " + RecapCommandSyntax.RESTORE + " NAME to reopen.");
    }

    void showCheckpointStatus(String message)
    {
        out.println(message);
    }

    void showExplorationHelp()
    {
        out.println(messages.explorationHelp());
    }

    void showRevision(@NotNull StudyFrame.Revision revision)
    {
        out.println(revisionFormatter.format(revision));
    }

    void showRevisionNotice(@NotNull RevisionInteraction.RevisionNotice notice)
    {
        out.println(revisionFormatter.notice(notice));
    }

    void showSuggestion(@NotNull Suggestion suggestion)
    {
        out.println(messages.suggestion(suggestion));
    }

    void showSuggestionsSetting(boolean enabled)
    {
        out.println(messages.suggestionsSetting(enabled));
    }

    void showObjective(@NotNull Optional<String> label)
    {
        out.println(messages.objective(label));
    }

    void showRestartPreview()
    {
        out.println(messages.restartPreview());
    }

    void showRestarted(int number)
    {
        out.println(messages.restarted(number));
    }

    void showDraftStart(@NotNull RecapCliSession.DraftStart result)
    {
        out.println(messages.draftStart(result));
    }

    void showDraft(@NotNull RecapCliSession.Draft draft)
    {
        out.println(sessionFormatter.formatDraft(draft));
    }

    void showNoDraft()
    {
        out.println(messages.noDraft());
    }

    void showDraftWarning()
    {
        out.println(messages.draftWarning());
    }

    void showDraftDiscarded()
    {
        out.println(messages.draftDiscarded());
    }

    void showHistory(@NotNull List<@NotNull Visit> visits)
    {
        out.println(sessionFormatter.formatHistory(visits));
    }

    void showActiveSession(@NotNull RecapSessionSwitcher sessions)
    {
        out.println(messages.activeSession(sessions.activeNumber(), sessions.count()));
    }

    void showSessions(@NotNull RecapSessionSwitcher sessions)
    {
        out.println(sessionFormatter.formatSessions(sessions));
    }

    void showSnapshotNotice()
    {
        out.println(messages.snapshotNotice());
    }

    void showNothingToRefresh()
    {
        out.println(messages.nothingToRefresh());
    }

    void showUnchanged()
    {
        out.println(messages.unchanged());
    }

    void showChanged()
    {
        out.println(messages.changed());
    }

    void showRefreshUnavailable()
    {
        out.println(messages.refreshUnavailable());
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

    void showInputError(@NotNull RecapCommandParser.InputProblem problem)
    {
        out.println(messages.inputError(problem));
    }

    void showUnknownReference()
    {
        out.println(messages.unknownReference());
    }

    void showView(@NotNull RecapView view)
    {
        out.println(resultFormatter.format(view));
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
