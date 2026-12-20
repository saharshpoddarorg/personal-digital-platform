package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapRecommendationProvider.Suggestion;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.ExecutionMode;
import io.github.saharshpoddarorg.personaldigitalplatform.study.ExplorationSession;
import io.github.saharshpoddarorg.personaldigitalplatform.study.ExplorationSessions;
import io.github.saharshpoddarorg.personaldigitalplatform.study.RecapView;
import io.github.saharshpoddarorg.personaldigitalplatform.study.StudyCheckpoints;
import io.github.saharshpoddarorg.personaldigitalplatform.study.StudyTransition;
import io.github.saharshpoddarorg.personaldigitalplatform.study.StudyView;
import io.github.saharshpoddarorg.personaldigitalplatform.study.Visit;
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

    void showSaves(@NotNull List<StudyCheckpoints.Entry> entries)
    {
        out.println(entries.isEmpty() ? "No matching saves." : "Saved checkpoints (kept until deleted):");
        for (var entry : entries) {
            out.println(entry.name() + " | " + entry.ageDays() + " days old"
                    + (entry.reviewDue() ? " | review retention" : ""));
        }
    }

    void showInspection(@NotNull List<StudyCheckpoints.SessionStatus> statuses)
    {
        for (var status : statuses) {
            out.println(sessionFormatter.formatInspection(status));
        }
    }

    void showCheckpointNotice(@NotNull CheckpointNotice notice)
    {
        out.println(messages.checkpointNotice(notice));
    }

    void showExplorationHelp()
    {
        out.println(messages.explorationHelp());
    }

    void showEnhancement(@NotNull StudyView.Enhancement preview)
    {
        out.println(sessionFormatter.formatEnhancement(preview));
    }

    void showReviewResult(@NotNull StudyTransition.ReviewResult result)
    {
        if (result != StudyTransition.ReviewResult.UPDATED) {
            out.println(sessionFormatter.reviewNotice(result));
        }
    }

    void showEnhancementRequired()
    {
        out.println("Open the draft with " + RecapCommandSyntax.ENHANCE + " before editing.");
    }

    void showPinnedEnhancement()
    {
        out.println("This preview keeps the original recap. Use " + RecapCommandSyntax.RECAP + " then " +
                RecapCommandSyntax.REFRESH + " to check the source.");
    }

    void showRevision(@NotNull StudyView.Question revision)
    {
        out.println(revisionFormatter.format(revision));
    }

    void showRevisionNotice(@NotNull RevisionNotice notice)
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

    void showDraftStart(@NotNull ExplorationSession.DraftStart result, boolean canSave)
    {
        out.println(messages.draftStart(result, canSave));
    }

    void showDraft(@NotNull ExplorationSession.Draft draft)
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

    void showActiveSession(@NotNull ExplorationSessions sessions)
    {
        out.println(messages.activeSession(sessions.activeNumber(), sessions.count()));
    }

    void showSessionClosure(int number, ExplorationSessions.Outcome outcome, boolean confirmed)
    {
        if (confirmed) {
            showClosedSession(number, outcome);
            return;
        }
        String command = outcome == ExplorationSessions.Outcome.COMPLETED ?
                RecapCommandSyntax.COMPLETE : RecapCommandSyntax.ABANDON;
        out.println("To close session " + number + " and discard its live work, type " + command
                + " " + RecapCommandSyntax.CONFIRM + ". Previous saves remain. A new session will start.");
    }

    void showClosedSession(int number, @NotNull ExplorationSessions.Outcome outcome)
    {
        out.println(sessionFormatter.formatClosedSession(number, outcome));
    }

    void showSessions(@NotNull ExplorationSessions sessions)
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
