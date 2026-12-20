package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.cli.RecapCommand.ExplorationAction;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteSearch.NoteMatch;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapRecommendationProvider;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.ExecutionMode;
import io.github.saharshpoddarorg.personaldigitalplatform.study.ExplorationSession;
import io.github.saharshpoddarorg.personaldigitalplatform.study.ExplorationSessions;
import io.github.saharshpoddarorg.personaldigitalplatform.study.RecapView;
import io.github.saharshpoddarorg.personaldigitalplatform.study.StudyCheckpoints;
import io.github.saharshpoddarorg.personaldigitalplatform.study.StudySource;
import io.github.saharshpoddarorg.personaldigitalplatform.study.StudyView;
import io.github.saharshpoddarorg.personaldigitalplatform.study.StudyActivity;
import io.github.saharshpoddarorg.personaldigitalplatform.study.StudyTransition;
import io.github.saharshpoddarorg.personaldigitalplatform.study.StudyWorkflowEngine;
import io.github.saharshpoddarorg.personaldigitalplatform.study.WorkflowEngine;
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

    public void handle(@NotNull RecapCommand.Exploration command) throws NoteAccessFailure
    {
        switch (command) {
            case RecapCommand.CloseSession(var outcome, var confirmed) -> {
                output.showSessionClosure(sessions.activeNumber(), outcome, confirmed);
                if (confirmed) {
                    sessions.closeActiveSession(outcome);
                    output.showActiveSession(sessions);
                }
            }
            case RecapCommand.Revision action -> execute(revision.interpret(action));
            case RecapCommand.SetObjective(var label) -> setObjectiveLabel(label);
            case ExplorationAction.SHOW_SUGGESTIONS_SETTING -> showSuggestionsSetting();
            case ExplorationAction.ENABLE_SUGGESTIONS -> setSuggestionsEnabled(true);
            case ExplorationAction.DISABLE_SUGGESTIONS -> setSuggestionsEnabled(false);
            case ExplorationAction.SHOW_OBJECTIVE -> showObjective();
            case ExplorationAction.PREVIEW_RESTART -> output.showRestartPreview();
            case ExplorationAction.CONFIRM_RESTART -> restartActiveSession();
            case RecapCommand.Review(var request) -> execute(request);
            case RecapCommand.Enhance(var addition) -> execute(new StudyActivity.Enhance(addition));
            case RecapCommand.EditEnhancement(var addition) -> execute(new StudyActivity.EditEnhancement(addition));
            case RecapCommand.StartDraft(var text) -> startDraft(text);
            case ExplorationAction.SHOW_DRAFT -> showDraft();
            case ExplorationAction.DISCARD_DRAFT -> discardDraft();
            case ExplorationAction.NEW -> execute(StudyActivity.Navigation.NEW_SESSION);
            case RecapCommand.ResumeRevision(int number) -> execute(new StudyActivity.ResumeRevision(number));
            case RecapCommand.SwitchSession(int number) -> execute(new StudyActivity.SwitchSession(number));
            case ExplorationAction.BACK -> execute(StudyActivity.Navigation.BACK);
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

    public void manageCheckpoint(@NotNull RecapCommand.CheckpointManagement command) throws NoteAccessFailure
    {
        if (saves.isEmpty()) {
            output.showCheckpointNotice(CheckpointNotice.RESTORE_UNAVAILABLE);
            return;
        }
        var checkpoints = saves.get();
        try {
            switch (command) {
                case RecapCommand.ListSaves _ -> output.showSaves(checkpoints.list(source, java.time.Instant.now()));
                case RecapCommand.Inspect(var name) -> output.showInspection(checkpoints.inspect(name, source));
                case RecapCommand.Delete(var name, var confirmed) -> {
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

    public boolean restore(@NotNull RecapCommand.Recovery command) throws NoteAccessFailure
    {
        if (saves.isEmpty()) {
            output.showCheckpointNotice(CheckpointNotice.RESTORE_UNAVAILABLE);
            return false;
        }
        try {
            var restored = switch (command) {
                case RecapCommand.Restore(var name) -> saves.get().restore(name, source);
                case RecapCommand.Recover recovery ->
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
        if (command instanceof RecapCommand.Recover recovery) {
            output.showCheckpointNotice(switch (recovery.kind()) {
                case EXACT -> CheckpointNotice.RECOVERED;
                case FRESH -> CheckpointNotice.REOPENED;
                case OUTER -> CheckpointNotice.OUTER_RECOVERED;
                case OUTER_WITHOUT_DRAFT -> CheckpointNotice.OUTER_WITHOUT_DRAFT;
            });
        }
        output.showActiveSession(sessions);
        var current = sessions.active().currentView();
        if (command instanceof RecapCommand.Recover recovery &&
                recovery.kind() == StudyCheckpoints.RecoveryMode.FRESH) {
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
        if (suggestionsEnabled && view instanceof RecapView.Note note) {
            var recap = note.result().note();
            boolean hasDraft = session.draft().isPresent();
            recommendations.recommend(recap, hasDraft)
                    .ifPresent(output::showSuggestion);
        }
    }

    private void display(@NotNull StudyView frame)
    {
        switch (frame) {
            case StudyView.Enhancement preview -> output.showEnhancement(preview);
            case StudyView.Question revision -> output.showRevision(revision);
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
            case StudyTransition.Review(var result, var preview) -> {
                output.showEnhancement(preview);
                output.showReviewResult(result);
            }
            case StudyTransition.Lookup(var view) -> presentLookup(view);
            case StudyTransition.Revision result -> revision.present(result).ifPresent(this::display);
            case StudyTransition.Focus focus -> {
                if (activity != StudyActivity.Navigation.BACK) {
                    output.showActiveSession(sessions);
                }
                showReturningFrame(focus.view());
            }
            case StudyTransition.UnavailableSession(int number) -> showUnavailableSession(number);
            case StudyTransition.Rejected.NOTE_REQUIRED -> output.showDraftStart(ExplorationSession.DraftStart.NOTE_REQUIRED, canSave());
            case StudyTransition.Rejected.DRAFT_EXISTS -> output.showDraftStart(ExplorationSession.DraftStart.ALREADY_EXISTS, canSave());
            case StudyTransition.Rejected.DRAFT_REQUIRED -> output.showNoDraft();
            case StudyTransition.Rejected.ENHANCEMENT_REQUIRED -> output.showEnhancementRequired();
            case StudyTransition.Rejected.NOTE_MISSING -> output.showUnknownReference();
            case StudyTransition.Rejected.NO_REVISION -> output.showRevisionNotice(RevisionNotice.NO_REVISION);
            case StudyTransition.Rejected.MODE_UNAVAILABLE -> output.showRevisionNotice(RevisionNotice.MODE_UNAVAILABLE);
        }
    }

    private void startDraft(@NotNull String text)
    {
        output.showDraftStart(sessions.active().startDraft(text), canSave());
    }

    private void showDraft()
    {
        var session = sessions.active();
        session.draft().ifPresentOrElse(output::showDraft, output::showNoDraft);
        if (session.currentView().orElse(null) instanceof RecapView view) {
            showDraftWarning(view);
        }
    }

    private void discardDraft()
    {
        var session = sessions.active();
        if (session.draft().isEmpty()) {
            output.showNoDraft();
            return;
        }
        boolean preview = session.currentView().orElse(null) instanceof StudyView.Enhancement;
        session.discardDraft();
        output.showDraftDiscarded();
        if (preview) {
            showReturningFrame(session.currentView());
        }
    }

    private void setObjectiveLabel(@NotNull String label)
    {
        sessions.active().setObjectiveLabel(label);
        showObjective();
    }

    private void showObjective()
    {
        output.showObjective(sessions.active().objectiveLabel());
    }

    private void restartActiveSession()
    {
        sessions.restartActiveSession();
        output.showRestarted(sessions.activeNumber());
        showObjective();
    }

    private void showUnavailableSession(int number)
    {
        var outcome = sessions.closedOutcome(number);
        if (outcome.isPresent()) {
            output.showClosedSession(number, outcome.get());
            return;
        }
        output.showInputError(RecapCommandParser.InputProblem.INVALID_SESSION);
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
        var session = sessions.active();
        try {
            switch (session.refresh(source, mode)) {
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
                    session.currentView()
                            .ifPresent(this::display);
                }
            }
        }
        catch (NoteAccessFailure failure) {
            reportRecoverableFailure(failure);
            output.showRefreshUnavailable();
        }
    }
}
