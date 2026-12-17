package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.cli.RevisionInteraction.RevisionNotice;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteSearch.NoteMatch;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapRecommendationProvider;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.ExecutionMode;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.NoteFound;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.NoteNotFound;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.RecapResult;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.SearchResults;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.UnsupportedMode;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

/** Coordinates exploration commands. Only a new or changed view adds a visit. */
final class RecapExploration
{

    private RecapSessionSwitcher sessions = new RecapSessionSwitcher();
    private final RecapRecommendationProvider recommendations = new RecapRecommendationProvider();
    private boolean suggestionsEnabled = true;
    private final RevisionInteraction revision;
    private final RecapCliSource source;
    private final RecapOutput output;
    private final ExecutionMode mode;

    RecapExploration(@NotNull RecapCliSource source, @NotNull RecapOutput output, @NotNull ExecutionMode mode)
    {
        this.source = source;
        this.output = output;
        this.mode = mode;
        this.revision = new RevisionInteraction(mode, output);
    }

    @NotNull
    List<@NotNull NoteMatch> choices()
    {
        return sessions.active().navigation().choices();
    }

    boolean pause(String name) throws NoteAccessFailure
    {
        if (mode == ExecutionMode.NON_AI && source.saves().isPresent()) {
            try {
                source.saves().get().pause(name, source, sessions);
                output.showCheckpointStatus("Paused. Saved all sessions.");
                return true;
            }
            catch (NoteAccessFailure failure) {
                if (failure.isAccessDenied()) {
                    throw failure;
                }
                output.showAccessFailure(failure);
            }
            catch (IOException | IllegalArgumentException | UnsupportedOperationException | SecurityException failure) {
                // Report a generic message below. Paths and saved data stay private.
            }
        }
        output.showCheckpointStatus("Pause failed. Check source and storage. Use a new name (1-48 letters, digits, _ or -).");
        return false;
    }

    boolean restore(String name) throws NoteAccessFailure
    {
        if (mode == ExecutionMode.NON_AI && source.saves().isPresent()) {
            try {
                sessions = source.saves().get().restore(name, source);
            }
            catch (NoteAccessFailure failure) {
                if (failure.isAccessDenied()) {
                    throw failure;
                }
                output.showAccessFailure(failure);
                return false;
            }
            catch (IOException | IllegalArgumentException | UnsupportedOperationException | SecurityException failure) {
                output.showCheckpointStatus("Restore failed. Check name, permissions, format and unchanged sample sources.");
                return false;
            }
            output.showActiveSession(sessions);
            restoreSnapshot(sessions.active().navigation().current());
            return true;
        }
        output.showCheckpointStatus("Restore unavailable for this source or mode.");
        return false;
    }

    void setSuggestionsEnabled(boolean enabled)
    {
        suggestionsEnabled = enabled;
        showSuggestionsSetting();
    }

    void showSuggestionsSetting()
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

    private void visit(@NotNull StudyFrame view)
    {
        sessions.active().navigation().visit(view);
        display(view);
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

    void revise(@NotNull RecapCommand.Revision command)
    {
        revision.handle(command, sessions.active().navigation()).ifPresent(this::display);
    }

    void startDraft(@NotNull String text)
    {
        output.showDraftStart(sessions.active().startDraft(text));
    }

    void showDraft()
    {
        var session = sessions.active();
        session.draft().ifPresentOrElse(output::showDraft, output::showNoDraft);
        if (session.navigation().current().orElse(null) instanceof RecapView view) {
            showDraftWarning(view);
        }
    }

    void discardDraft()
    {
        var session = sessions.active();
        if (session.draft().isEmpty()) {
            output.showNoDraft();
            return;
        }
        session.discardDraft();
        output.showDraftDiscarded();
    }

    void setObjectiveLabel(@NotNull String label)
    {
        sessions.active().setObjectiveLabel(label);
        showObjective();
    }

    void showObjective()
    {
        output.showObjective(sessions.active().objectiveLabel());
    }

    void restartActiveSession()
    {
        sessions.restartActiveSession();
        output.showRestarted(sessions.activeNumber());
        showObjective();
    }

    void startSession()
    {
        sessions.startNewSession();
        output.showActiveSession(sessions);
    }

    void switchSession(int number)
    {
        if (!sessions.switchTo(number)) {
            output.showInputError(RecapCommandParser.InputProblem.INVALID_SESSION);
            return;
        }
        output.showActiveSession(sessions);
        restoreSnapshot(sessions.active().navigation().current());
    }

    void back()
    {
        restoreSnapshot(sessions.active().navigation().back());
    }

    void showHistory()
    {
        output.showHistory(sessions.active().navigation().history());
    }

    void showSessions()
    {
        output.showSessions(sessions);
    }

    private void restoreSnapshot(@NotNull Optional<StudyFrame> snapshot)
    {
        snapshot.ifPresent(view -> {
            if (view instanceof RecapView) {
                output.showSnapshotNotice();
            }
            display(view);
        });
    }

    void refresh() throws NoteAccessFailure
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
            applyRefresh(view, source.prepare(view.request(), mode));
        }
        catch (NoteAccessFailure failure) {
            // All sessions share this source. A denied refresh must not return to cached views.
            if (failure.isAccessDenied()) {
                throw failure;
            }
            output.showAccessFailure(failure);
            output.showRefreshUnavailable();
        }
    }

    private void applyRefresh(@NotNull RecapView view, @NotNull RecapResult result)
    {
        if (view.result().equals(result)) {
            output.showUnchanged();
            return;
        }
        switch (result) {
            case NoteNotFound _ -> {
                output.showUnknownReference();
                output.showRefreshUnavailable();
            }
            case UnsupportedMode _ -> output.showRefreshUnavailable();
            case SearchResults _, NoteFound _ -> {
                output.showChanged();
                visit(RecapView.of(view.request(), result));
            }
        }
    }
}
