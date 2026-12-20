package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.CheckpointManagementCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.CloseSessionCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.DeleteSaveCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.EditEnhancementCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.EnhanceCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.ExplorationAction;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.ExplorationCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.InspectSaveCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.ListSavesCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.RecoverSessionCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.RecoveryCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.RestoreStudyCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.ResumeRevisionCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.ReviewEnhancementCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.RevisionCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.SetObjectiveCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.StartDraftCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.SwitchSessionCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.input.InputProblem;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.output.CheckpointNotice;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.output.RecapOutput;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.output.RevisionNotice;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteMatch;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.recommendation.RecapRecommendationProvider;
import io.github.saharshpoddarorg.personaldigitalplatform.study.StudyWorkflowEngine;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.CloseSession;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.EditEnhancement;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.NavigationActivity;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.OpenEnhancement;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.ResumeRevision;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.SessionActivity;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.SetObjective;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.StartDraft;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.StudyActivity;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.SwitchSession;
import io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.RecoveryMode;
import io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.StudyCheckpoints;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.EnhancementView;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.NoteView;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.QuestionView;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.RecapView;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.StudyView;
import io.github.saharshpoddarorg.personaldigitalplatform.study.session.DraftStartResult;
import io.github.saharshpoddarorg.personaldigitalplatform.study.session.ExplorationSessions;
import io.github.saharshpoddarorg.personaldigitalplatform.study.source.StudySource;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.DraftDiscarded;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.DraftStarted;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.FocusTransition;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.LookupTransition;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.ObjectiveChanged;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.RefreshTransition;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.RejectedActivity;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.ReviewTransition;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.RevisionTransition;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.SessionClosed;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.SessionRestarted;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.StudyTransition;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.UnavailableSession;
import io.github.saharshpoddarorg.personaldigitalplatform.workflow.ExecutionMode;
import io.github.saharshpoddarorg.personaldigitalplatform.workflow.WorkflowEngine;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Optional;

/** Coordinates exploration commands. Only a new or changed view adds a visit. */
public final class ExplorationCommands
{

    private ExplorationSessions sessions;
    private WorkflowEngine<StudyActivity, StudyTransition> engine;
    private final RecapRecommendationProvider recommendations = new RecapRecommendationProvider();
    private boolean suggestionsEnabled = true;
    private final RevisionCommands revision;
    private final StudySource source;
    private final Optional<StudyCheckpoints> saves;
    private final RecapOutput output;
    private final ExecutionMode mode;

    public ExplorationCommands(
            @NotNull StudySource source,
            @NotNull Optional<StudyCheckpoints> saves,
            @NotNull RecapOutput output,
            @NotNull ExecutionMode mode)
    {
        this.source = source;
        this.saves = mode == ExecutionMode.NON_AI ? saves : Optional.empty();
        this.output = output;
        this.mode = mode;
        this.revision = new RevisionCommands(output);
        bind(new ExplorationSessions());
    }

    private void bind(ExplorationSessions sessions)
    {
        this.sessions = sessions;
        this.engine = new StudyWorkflowEngine(source, mode, sessions);
    }

    @NotNull
    public List<@NotNull NoteMatch> currentChoices()
    {
        return sessions.active()
                .currentChoices();
    }

    public void handle(@NotNull ExplorationCommand command) throws NoteAccessFailure
    {
        switch (command) {
            case CloseSessionCommand(var outcome, var confirmed) -> {
                if (confirmed) {
                    execute(new CloseSession(outcome));
                }
                else {
                    output.showSessionClosure(sessions.activeNumber(), outcome, false);
                }
            }
            case RevisionCommand action -> execute(revision.interpret(action));
            case SetObjectiveCommand(var label) -> execute(new SetObjective(label));
            case ExplorationAction.SHOW_SUGGESTIONS_SETTING -> showSuggestionsSetting();
            case ExplorationAction.ENABLE_SUGGESTIONS -> setSuggestionsEnabled(true);
            case ExplorationAction.DISABLE_SUGGESTIONS -> setSuggestionsEnabled(false);
            case ExplorationAction.SHOW_OBJECTIVE -> showObjective();
            case ExplorationAction.PREVIEW_RESTART -> output.showRestartPreview();
            case ExplorationAction.CONFIRM_RESTART -> execute(SessionActivity.RESTART);
            case ReviewEnhancementCommand(var request) -> execute(request);
            case EnhanceCommand(var addition) -> execute(new OpenEnhancement(addition));
            case EditEnhancementCommand(var addition) -> execute(new EditEnhancement(addition));
            case StartDraftCommand(var text) -> execute(new StartDraft(text));
            case ExplorationAction.SHOW_DRAFT -> showDraft();
            case ExplorationAction.DISCARD_DRAFT -> execute(SessionActivity.DISCARD_DRAFT);
            case ExplorationAction.NEW -> execute(NavigationActivity.NEW_SESSION);
            case ResumeRevisionCommand(int number) -> execute(new ResumeRevision(number));
            case SwitchSessionCommand(int number) -> execute(new SwitchSession(number));
            case ExplorationAction.BACK -> execute(NavigationActivity.BACK);
            case ExplorationAction.REFRESH -> refresh();
            case ExplorationAction.HISTORY -> showHistory();
            case ExplorationAction.SESSIONS -> showSessions();
        }
    }

    public boolean canSave()
    {
        return saves.isPresent();
    }

    public boolean pause(@NotNull String name) throws NoteAccessFailure
    {
        if (saves.isEmpty()) {
            output.showCheckpointNotice(CheckpointNotice.PAUSE_FAILED);
            return false;
        }
        try {
            var result = saves.get().pause(name, source, sessions);
            output.showCheckpointNotice(switch (result) {
                case PUBLISHED -> CheckpointNotice.PAUSED;
                case PUBLISHED_WITH_CLEANUP_WARNING -> CheckpointNotice.PAUSED_WITH_CLEANUP_WARNING;
            });
            return true;
        }
        catch (NoteAccessFailure failure) {
            reportRecoverableFailure(failure);
        }
        catch (IOException | UnsupportedOperationException | SecurityException failure) {
            // File paths and saved data stay out of terminal diagnostics.
        }
        output.showCheckpointNotice(CheckpointNotice.PAUSE_FAILED);
        return false;
    }

    public void manageCheckpoint(@NotNull CheckpointManagementCommand command) throws NoteAccessFailure
    {
        if (saves.isEmpty()) {
            output.showCheckpointNotice(CheckpointNotice.RESTORE_UNAVAILABLE);
            return;
        }
        var checkpoints = saves.get();
        try {
            switch (command) {
                case ListSavesCommand _ -> output.showSaves(checkpoints.list(source, java.time.Instant.now()));
                case InspectSaveCommand(var name) -> output.showInspection(checkpoints.inspect(name, source));
                case DeleteSaveCommand(var name, var confirmed) -> {
                    if (!confirmed) {
                        output.showCheckpointNotice(CheckpointNotice.DELETE_PREVIEW);
                        return;
                    }
                    checkpoints.delete(name, source);
                    output.showCheckpointNotice(CheckpointNotice.DELETED);
                }
            }
        }
        catch (NoteAccessFailure failure) {
            reportRecoverableFailure(failure);
        }
        catch (IOException | UncheckedIOException | UnsupportedOperationException | SecurityException failure) {
            output.showCheckpointNotice(CheckpointNotice.MANAGEMENT_FAILED);
        }
    }

    public boolean restore(@NotNull RecoveryCommand command) throws NoteAccessFailure
    {
        if (saves.isEmpty()) {
            output.showCheckpointNotice(CheckpointNotice.RESTORE_UNAVAILABLE);
            return false;
        }
        try {
            var restored = switch (command) {
                case RestoreStudyCommand(var name) -> saves.get().restore(name, source);
                case RecoverSessionCommand recovery ->
                        saves.get().recover(recovery.name(), recovery.number(), recovery.kind(), source);
            };
            bind(restored);
        }
        catch (NoteAccessFailure failure) {
            reportRecoverableFailure(failure);
            return false;
        }
        catch (IOException | UnsupportedOperationException | SecurityException failure) {
            output.showCheckpointNotice(CheckpointNotice.RESTORE_FAILED);
            return false;
        }
        if (command instanceof RecoverSessionCommand recovery) {
            output.showCheckpointNotice(switch (recovery.kind()) {
                case EXACT -> CheckpointNotice.RECOVERED;
                case FRESH -> CheckpointNotice.REOPENED;
                case OUTER -> CheckpointNotice.OUTER_RECOVERED;
                case OUTER_WITHOUT_DRAFT -> CheckpointNotice.OUTER_WITHOUT_DRAFT;
            });
        }
        output.showActiveSession(sessions);
        var current = sessions.active().currentView();
        if (command instanceof RecoverSessionCommand recovery &&
                recovery.kind() == RecoveryMode.FRESH) {
            current.ifPresent(this::display);
        }
        else {
            showReturningFrame(current);
        }
        return true;
    }

    private void reportRecoverableFailure(@NotNull NoteAccessFailure failure) throws NoteAccessFailure
    {
        // Denial must end the run before any cached view can be displayed.
        if (failure.isAccessDenied()) {
            throw failure;
        }
        output.showAccessFailure(failure);
    }

    private void setSuggestionsEnabled(boolean enabled)
    {
        suggestionsEnabled = enabled;
        showSuggestionsSetting();
    }

    private void showSuggestionsSetting()
    {
        output.showSuggestionsSetting(suggestionsEnabled);
    }

    /** Only a deliberate lookup can offer a next step. Restores and refreshes stay quiet. */
    private void presentLookup(@NotNull RecapView view)
    {
        var session = sessions.active();
        display(view);
        if (suggestionsEnabled && view instanceof NoteView note) {
            var recap = note.result().note();
            boolean hasDraft = session.draft().isPresent();
            recommendations.recommend(recap, hasDraft)
                    .ifPresent(output::showSuggestion);
        }
    }

    private void display(@NotNull StudyView frame)
    {
        switch (frame) {
            case EnhancementView preview -> output.showEnhancement(preview);
            case QuestionView revision -> output.showRevision(revision);
            case RecapView view -> {
                output.showView(view);
                showDraftWarning(view);
            }
        }
    }

    private void showDraftWarning(@NotNull RecapView view)
    {
        if (sessions.active()
                .draft()
                .filter(draft -> draft.hasChangedRecapForSameNote(view))
                .isPresent()) {
            output.showDraftWarning();
        }
    }

    public void execute(@NotNull StudyActivity activity) throws NoteAccessFailure
    {
        switch (engine.execute(activity)) {
            case SessionRestarted(int number, var objective) -> {
                output.showRestarted(number);
                output.showObjective(objective);
            }
            case SessionClosed(int number, var outcome, _) -> {
                output.showSessionClosure(number, outcome, true);
                output.showActiveSession(sessions);
            }
            case ObjectiveChanged(var label) -> output.showObjective(Optional.of(label));
            case DraftStarted _ -> output.showDraftStart(DraftStartResult.STARTED, canSave());
            case DraftDiscarded(var returningView) -> {
                output.showDraftDiscarded();
                showReturningFrame(returningView);
            }
            case RefreshTransition result -> presentRefresh(result);
            case ReviewTransition(var result, var preview) -> {
                output.showEnhancement(preview);
                output.showReviewResult(result);
            }
            case LookupTransition(var view) -> presentLookup(view);
            case RevisionTransition result -> revision.present(result).ifPresent(this::display);
            case FocusTransition focus -> {
                if (activity != NavigationActivity.BACK) {
                    output.showActiveSession(sessions);
                }
                showReturningFrame(focus.view());
            }
            case UnavailableSession(int number) -> showUnavailableSession(number);
            case RejectedActivity.NOTE_REQUIRED -> output.showDraftStart(DraftStartResult.NOTE_REQUIRED, canSave());
            case RejectedActivity.DRAFT_EXISTS -> output.showDraftStart(DraftStartResult.ALREADY_EXISTS, canSave());
            case RejectedActivity.DRAFT_REQUIRED -> output.showNoDraft();
            case RejectedActivity.ENHANCEMENT_REQUIRED -> output.showEnhancementRequired();
            case RejectedActivity.NOTE_MISSING -> output.showUnknownReference();
            case RejectedActivity.NO_REVISION -> output.showRevisionNotice(RevisionNotice.NO_REVISION);
            case RejectedActivity.MODE_UNAVAILABLE -> output.showRevisionNotice(RevisionNotice.MODE_UNAVAILABLE);
        }
    }

    private void showDraft()
    {
        var session = sessions.active();
        session.draft().ifPresentOrElse(output::showDraft, output::showNoDraft);
        if (session.currentView().orElse(null) instanceof RecapView view) {
            showDraftWarning(view);
        }
    }

    private void showObjective()
    {
        output.showObjective(sessions.active().objectiveLabel());
    }

    private void showUnavailableSession(int number)
    {
        var outcome = sessions.closedOutcome(number);
        if (outcome.isPresent()) {
            output.showClosedSession(number, outcome.get());
            return;
        }
        output.showInputError(InputProblem.INVALID_SESSION);
    }

    private void showHistory()
    {
        output.showHistory(sessions.active().history());
    }

    private void showSessions()
    {
        output.showSessions(sessions);
    }

    private void showReturningFrame(@NotNull Optional<StudyView> returningFrame)
    {
        returningFrame.ifPresent(frame -> {
            if (frame instanceof RecapView) {
                output.showSnapshotNotice();
            }
            display(frame);
        });
    }

    private void refresh() throws NoteAccessFailure
    {
        try {
            execute(SessionActivity.REFRESH);
        }
        catch (NoteAccessFailure failure) {
            reportRecoverableFailure(failure);
            output.showRefreshUnavailable();
        }
    }

    private void presentRefresh(@NotNull RefreshTransition refresh)
    {
        switch (refresh.result()) {
            case NOTHING_TO_REFRESH -> output.showNothingToRefresh();
            case UNAVAILABLE -> output.showRefreshUnavailable();
            case PINNED_ENHANCEMENT -> output.showPinnedEnhancement();
            case PINNED_QUESTION -> output.showRevisionNotice(RevisionNotice.PINNED_QUESTION);
            case MISSING -> {
                output.showUnknownReference();
                output.showRefreshUnavailable();
            }
            case UNCHANGED -> output.showUnchanged();
            case UPDATED -> {
                output.showChanged();
                refresh.updatedView().ifPresent(this::display);
            }
        }
    }
}
