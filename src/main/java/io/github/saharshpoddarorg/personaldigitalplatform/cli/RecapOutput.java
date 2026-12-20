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
public final class RecapOutput
{

    @NotNull private final RevisionFormatter revisionFormatter = new RevisionFormatter();
    @NotNull private final RecapCliMessages messages = new RecapCliMessages();
    @NotNull private final RecapResultFormatter resultFormatter = new RecapResultFormatter();
    @NotNull private final RecapSessionFormatter sessionFormatter = new RecapSessionFormatter();
    @NotNull private final PrintStream out;
    @NotNull private final PrintStream err;

    public RecapOutput(@NotNull PrintStream out, @NotNull PrintStream err)
    {
        this.out = out;
        this.err = err;
    }

    public void showSaves(@NotNull List<StudyCheckpoints.Entry> entries)
    {
        out.println(entries.isEmpty() ? "No matching saves." : "Saved checkpoints (kept until deleted):");
        for (var entry : entries) {
            out.println(entry.name() + " | " + entry.ageDays() + " days old" +
                    (entry.reviewDue() ? " | review retention" : ""));
        }
    }

    public void showInspection(@NotNull List<StudyCheckpoints.SessionStatus> statuses)
    {
        for (var status : statuses) {
            out.println(sessionFormatter.formatInspection(status));
        }
    }

    public void showCheckpointNotice(@NotNull CheckpointNotice notice)
    {
        out.println(messages.checkpointNotice(notice));
    }

    public void showExplorationHelp()
    {
        out.println(messages.explorationHelp());
    }

    public void showEnhancement(@NotNull StudyView.Enhancement preview)
    {
        out.println(sessionFormatter.formatEnhancement(preview));
    }

    public void showReviewResult(@NotNull StudyTransition.ReviewResult result)
    {
        if (result != StudyTransition.ReviewResult.UPDATED) {
            out.println(sessionFormatter.reviewNotice(result));
        }
    }

    public void showEnhancementRequired()
    {
        out.println("Open the draft with " + RecapCommandSyntax.ENHANCE + " before editing.");
    }

    public void showPinnedEnhancement()
    {
        out.println("This preview keeps the original recap. Use " + RecapCommandSyntax.RECAP + " then " +
                RecapCommandSyntax.REFRESH + " to check the source.");
    }

    public void showRevision(@NotNull StudyView.Question revision)
    {
        out.println(revisionFormatter.format(revision));
    }

    public void showRevisionNotice(@NotNull RevisionNotice notice)
    {
        out.println(revisionFormatter.notice(notice));
    }

    public void showSuggestion(@NotNull Suggestion suggestion)
    {
        out.println(messages.suggestion(suggestion));
    }

    public void showSuggestionsSetting(boolean enabled)
    {
        out.println(messages.suggestionsSetting(enabled));
    }

    public void showObjective(@NotNull Optional<String> label)
    {
        out.println(messages.objective(label));
    }

    public void showRestartPreview()
    {
        out.println(messages.restartPreview());
    }

    public void showRestarted(int number)
    {
        out.println(messages.restarted(number));
    }

    public void showDraftStart(@NotNull ExplorationSession.DraftStart result, boolean canSave)
    {
        out.println(messages.draftStart(result, canSave));
    }

    public void showDraft(@NotNull ExplorationSession.Draft draft)
    {
        out.println(sessionFormatter.formatDraft(draft));
    }

    public void showNoDraft()
    {
        out.println(messages.noDraft());
    }

    public void showDraftWarning()
    {
        out.println(messages.draftWarning());
    }

    public void showDraftDiscarded()
    {
        out.println(messages.draftDiscarded());
    }

    public void showHistory(@NotNull List<@NotNull Visit> visits)
    {
        out.println(sessionFormatter.formatHistory(visits));
    }

    public void showActiveSession(@NotNull ExplorationSessions sessions)
    {
        out.println(messages.activeSession(sessions.activeNumber(), sessions.count()));
    }

    public void showSessionClosure(int number, ExplorationSessions.Outcome outcome, boolean confirmed)
    {
        if (confirmed) {
            showClosedSession(number, outcome);
            return;
        }
        String command =
                outcome == ExplorationSessions.Outcome.COMPLETED ?
                        RecapCommandSyntax.COMPLETE : RecapCommandSyntax.ABANDON;
        out.println("To close session " + number + " and discard its live work, type " + command + " " +
                RecapCommandSyntax.CONFIRM + ". Previous saves remain. A new session will start.");
    }

    public void showClosedSession(int number, @NotNull ExplorationSessions.Outcome outcome)
    {
        out.println(sessionFormatter.formatClosedSession(number, outcome));
    }

    public void showSessions(@NotNull ExplorationSessions sessions)
    {
        out.println(sessionFormatter.formatSessions(sessions));
    }

    public void showSnapshotNotice()
    {
        out.println(messages.snapshotNotice());
    }

    public void showNothingToRefresh()
    {
        out.println(messages.nothingToRefresh());
    }

    public void showUnchanged()
    {
        out.println(messages.unchanged());
    }

    public void showChanged()
    {
        out.println(messages.changed());
    }

    public void showRefreshUnavailable()
    {
        out.println(messages.refreshUnavailable());
    }

    public void showUsage()
    {
        err.println(messages.usage());
    }

    public void showExecutionMode(@NotNull ExecutionMode mode)
    {
        out.println(messages.executionMode(mode));
    }

    public void showUnsupportedMode(@NotNull ExecutionMode mode, @NotNull Set<@NotNull ExecutionMode> available)
    {
        err.println(messages.unsupportedMode(mode, available));
    }

    public void promptForTopic()
    {
        printPrompt(messages.topicPrompt());
    }

    public void promptForSelection()
    {
        printPrompt(messages.selectionPrompt());
    }

    public void promptForOtherTopic()
    {
        printPrompt(messages.otherTopicPrompt());
    }

    private void printPrompt(@NotNull String prompt)
    {
        out.print(prompt);
        out.flush();
    }

    public void showInputError(@NotNull RecapCommandParser.InputProblem problem)
    {
        out.println(messages.inputError(problem));
    }

    public void showUnknownReference()
    {
        out.println(messages.unknownReference());
    }

    public void showView(@NotNull RecapView view)
    {
        out.println(resultFormatter.format(view));
    }

    public void showInputReadFailure()
    {
        err.println(messages.inputReadError());
    }

    public void showAccessFailure(@NotNull NoteAccessFailure failure)
    {
        err.println(messages.accessError(failure));
    }
}
