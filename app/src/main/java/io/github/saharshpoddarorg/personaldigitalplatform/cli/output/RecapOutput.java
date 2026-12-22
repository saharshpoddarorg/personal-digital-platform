package io.github.saharshpoddarorg.personaldigitalplatform.cli.output;

import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.RecapCommandSyntax;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.input.InputProblem;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.recommendation.RecapSuggestion;
import io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.CheckpointEntry;
import io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.CheckpointSessionStatus;
import io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.PauseFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.codec.CheckpointLimitExceeded;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.EnhancementView;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.QuestionView;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.RecapView;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.SessionDraft;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.SessionOutcome;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.Visit;
import io.github.saharshpoddarorg.personaldigitalplatform.study.session.DraftStartResult;
import io.github.saharshpoddarorg.personaldigitalplatform.study.session.ExplorationSessions;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.ReviewResult;
import io.github.saharshpoddarorg.personaldigitalplatform.workflow.ExecutionMode;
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

    public void showSaves(@NotNull List<CheckpointEntry> entries)
    {
        out.println(entries.isEmpty() ? "No matching saves." : "Saved checkpoints (kept until deleted):");
        for (var entry : entries) {
            out.println(entry.name() + " | " + entry.ageDays() + " days old" +
                    (entry.reviewDue() ? " | review retention" : ""));
        }
    }

    public void showInspection(@NotNull List<CheckpointSessionStatus> statuses)
    {
        for (var status : statuses) {
            out.println(sessionFormatter.formatInspection(status));
        }
    }

    public void showCheckpointNotice(@NotNull CheckpointNotice notice)
    {
        showCheckpointNotice(notice, "the configured save directory");
    }

    public void showCheckpointNotice(@NotNull CheckpointNotice notice, @NotNull String directory)
    {
        out.println(messages.checkpointNotice(notice, directory));
    }

    public void showPauseFailure(@NotNull PauseFailure failure)
    {
        out.println(messages.pauseFailure(failure));
    }

    public void showCheckpointLimit(@NotNull CheckpointLimitExceeded failure)
    {
        out.println(messages.checkpointLimit(failure));
    }

    public void showVisitFieldLimit()
    {
        out.println("Visit too large for checkpoint history. Nothing changed. Try a shorter topic or another note.");
    }

    public void showVisitLimit()
    {
        out.println("Visit limit reached. Nothing changed. Back keeps history. Pause or switch to another session.");
    }

    public void showSessionLimit()
    {
        out.println("Session limit reached. Nothing changed. Continue here, switch sessions or pause.");
    }

    public void showExplorationHelp()
    {
        out.println(messages.explorationHelp());
    }

    public void showEnhancement(@NotNull EnhancementView preview, @NotNull Optional<String> destination)
    {
        out.println(sessionFormatter.formatEnhancement(preview, destination));
    }

    public void showReviewResult(@NotNull ReviewResult result)
    {
        if (result != ReviewResult.UPDATED) {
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

    public void showRevision(@NotNull QuestionView revision)
    {
        out.println(revisionFormatter.format(revision));
    }

    public void showRevisionNotice(@NotNull RevisionNotice notice)
    {
        out.println(revisionFormatter.notice(notice));
    }

    public void showSuggestion(@NotNull RecapSuggestion suggestion)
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

    public void showDraftStart(@NotNull DraftStartResult result, boolean canSave)
    {
        out.println(messages.draftStart(result, canSave));
    }

    public void showDraft(@NotNull SessionDraft draft)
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

    public void showSessionClosure(int number, SessionOutcome outcome, boolean confirmed)
    {
        if (confirmed) {
            showClosedSession(number, outcome);
            return;
        }
        String command =
                outcome == SessionOutcome.COMPLETED ?
                        RecapCommandSyntax.COMPLETE : RecapCommandSyntax.ABANDON;
        out.println("To close session " + number + " and discard its live work, type " + command + " " +
                RecapCommandSyntax.CONFIRM + ". Previous saves remain. A new session will start.");
    }

    public void showClosedSession(int number, @NotNull SessionOutcome outcome)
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

    public void showInputError(@NotNull InputProblem problem)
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

    /** Report a retryable read failure. Propagate denial to the CLI exit handler. */
    public void showRecoverableFailure(@NotNull NoteAccessFailure failure) throws NoteAccessFailure
    {
        if (failure.isAccessDenied()) {
            throw failure;
        }
        showAccessFailure(failure);
    }

    public void showAccessFailure(@NotNull NoteAccessFailure failure)
    {
        err.println(messages.accessError(failure));
    }
}
