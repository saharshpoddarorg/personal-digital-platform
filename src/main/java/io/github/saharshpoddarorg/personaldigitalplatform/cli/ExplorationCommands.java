package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.cli.RecapCommand.ExplorationAction;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteSearch.NoteMatch;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapRecommendationProvider;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.ExecutionMode;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.NoteFound;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.NoteNotFound;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.SearchResults;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.StudyResult;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.UnsupportedMode;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

/** Coordinates exploration commands. Only a new or changed view adds a visit. */
final class ExplorationCommands
{

    private ExplorationSessions sessions = new ExplorationSessions();
    private final RecapRecommendationProvider recommendations = new RecapRecommendationProvider();
    private boolean suggestionsEnabled = true;
    private final RevisionCommands revision;
    private final RecapCliSource source;
    private final Optional<StudyCheckpoints> saves;
    private final RecapOutput output;
    private final ExecutionMode mode;

    ExplorationCommands(@NotNull RecapCliSource source, @NotNull Optional<StudyCheckpoints> saves,
                        @NotNull RecapOutput output, @NotNull ExecutionMode mode)
    {
        this.source = source;
        this.saves = mode == ExecutionMode.NON_AI ? saves : Optional.empty();
        this.output = output;
        this.mode = mode;
        this.revision = new RevisionCommands(mode, output);
    }

    @NotNull
    List<@NotNull NoteMatch> currentChoices()
    {
        return sessions.active().navigation().currentChoices();
    }

    void handle(@NotNull RecapCommand.Exploration command) throws NoteAccessFailure
    {
        switch (command) {
            case RecapCommand.CloseSession(var outcome, var confirmed) -> {
                output.showSessionClosure(sessions.activeNumber(), outcome, confirmed);
                if (confirmed) {
                    sessions.closeActiveSession(outcome);
                    output.showActiveSession(sessions);
                }
            }
            case RecapCommand.Revision action -> revise(action);
            case RecapCommand.SetObjective(var label) -> setObjectiveLabel(label);
            case ExplorationAction.SHOW_SUGGESTIONS_SETTING -> showSuggestionsSetting();
            case ExplorationAction.ENABLE_SUGGESTIONS -> setSuggestionsEnabled(true);
            case ExplorationAction.DISABLE_SUGGESTIONS -> setSuggestionsEnabled(false);
            case ExplorationAction.SHOW_OBJECTIVE -> showObjective();
            case ExplorationAction.PREVIEW_RESTART -> output.showRestartPreview();
            case ExplorationAction.CONFIRM_RESTART -> restartActiveSession();
            case RecapCommand.StartDraft(var text) -> startDraft(text);
            case ExplorationAction.SHOW_DRAFT -> showDraft();
            case ExplorationAction.DISCARD_DRAFT -> discardDraft();
            case ExplorationAction.NEW -> startSession();
            case RecapCommand.SwitchSession(int number) -> switchSession(number);
            case ExplorationAction.BACK -> back();
            case ExplorationAction.REFRESH -> refresh();
            case ExplorationAction.HISTORY -> showHistory();
            case ExplorationAction.SESSIONS -> showSessions();
        }
    }

    boolean canSave()
    {
        return saves.isPresent();
    }

    boolean pause(@NotNull String name) throws NoteAccessFailure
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

    void manageCheckpoint(@NotNull RecapCommand.CheckpointManagement command) throws NoteAccessFailure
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
        catch (IOException | java.io.UncheckedIOException | UnsupportedOperationException | SecurityException failure) {
            output.showCheckpointNotice(CheckpointNotice.MANAGEMENT_FAILED);
        }
    }

    boolean restore(@NotNull RecapCommand.Recovery command) throws NoteAccessFailure
    {
        if (saves.isEmpty()) {
            output.showCheckpointNotice(CheckpointNotice.RESTORE_UNAVAILABLE);
            return false;
        }
        try {
            sessions = switch (command) {
                case RecapCommand.Restore(var name) -> saves.get().restore(name, source);
                case RecapCommand.Recover recovery -> saves.get().recover(
                        recovery.name(), recovery.number(), recovery.kind(), source);
            };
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
            });
        }
        output.showActiveSession(sessions);
        var current = sessions.active().navigation().current();
        if (command instanceof RecapCommand.Recover recovery && recovery.kind() == StudyCheckpoints.RecoveryMode.FRESH) {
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
    void presentLookup(@NotNull RecapView view)
    {
        visit(view);
        if (suggestionsEnabled && view instanceof RecapView.Note note) {
            recommendations.recommend(note.result().note(), sessions.active().draft().isPresent())
                    .ifPresent(output::showSuggestion);
        }
    }

    private void visit(@NotNull StudyFrame frame)
    {
        sessions.active().navigation().visit(frame);
        display(frame);
    }

    private void display(@NotNull StudyFrame frame)
    {
        switch (frame) {
            case StudyFrame.Revision revision -> output.showRevision(revision);
            case RecapView view -> {
                output.showView(view);
                showDraftWarning(view);
            }
        }
    }

    private void showDraftWarning(@NotNull RecapView view)
    {
        if (sessions.active().draft().filter(draft -> draft.hasChangedRecapForSameNote(view)).isPresent()) {
            output.showDraftWarning();
        }
    }

    private void revise(@NotNull RecapCommand.Revision command)
    {
        revision.handle(command, sessions.active().navigation()).ifPresent(this::display);
    }

    private void startDraft(@NotNull String text)
    {
        output.showDraftStart(sessions.active().startDraft(text), canSave());
    }

    private void showDraft()
    {
        var session = sessions.active();
        session.draft().ifPresentOrElse(output::showDraft, output::showNoDraft);
        if (session.navigation().current().orElse(null) instanceof RecapView view) {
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
        session.discardDraft();
        output.showDraftDiscarded();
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

    private void startSession()
    {
        sessions.startNewSession();
        output.showActiveSession(sessions);
    }

    private void switchSession(int number)
    {
        if (sessions.isClosed(number)) {
            output.showClosedSession(number, sessions.sessionStatus(number));
            return;
        }
        if (!sessions.switchTo(number)) {
            output.showInputError(RecapCommandParser.InputProblem.INVALID_SESSION);
            return;
        }
        output.showActiveSession(sessions);
        showReturningFrame(sessions.active().navigation().current());
    }

    private void back()
    {
        showReturningFrame(sessions.active().navigation().back());
    }

    private void showHistory()
    {
        output.showHistory(sessions.active().navigation().history());
    }

    private void showSessions()
    {
        output.showSessions(sessions);
    }

    private void showReturningFrame(@NotNull Optional<StudyFrame> returningFrame)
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
        var current = sessions.active().navigation().current();
        if (current.isEmpty()) {
            output.showNothingToRefresh();
            return;
        }
        // Only repeat deterministic, read-only operations in this experiment.
        if (mode != ExecutionMode.NON_AI) {
            output.showRefreshUnavailable();
            return;
        }
        if (!(current.get() instanceof RecapView view)) {
            output.showRevisionNotice(RevisionNotice.PINNED_QUESTION);
            return;
        }
        try {
            applyRefresh(view, source.prepareForStudy(view.request(), mode));
        }
        catch (NoteAccessFailure failure) {
            reportRecoverableFailure(failure);
            output.showRefreshUnavailable();
        }
    }

    private void applyRefresh(@NotNull RecapView view, @NotNull StudyResult study)
    {
        switch (study.result()) {
            case NoteNotFound _ -> {
                output.showUnknownReference();
                output.showRefreshUnavailable();
            }
            case UnsupportedMode _ -> output.showRefreshUnavailable();
            case SearchResults _, NoteFound _ -> {
                var refreshed = RecapView.of(view.request(), study);
                if (view.equals(refreshed)) {
                    output.showUnchanged();
                    return;
                }
                output.showChanged();
                visit(refreshed);
            }
        }
    }
}
