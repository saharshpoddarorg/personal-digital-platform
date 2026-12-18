package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.cli.RecapCommand.ExplorationAction;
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

import java.util.List;
import java.util.Optional;

/** Coordinates exploration commands. Only a new or changed view adds a visit. */
final class ExplorationCommands
{

    private final ExplorationSessions sessions = new ExplorationSessions();
    private final RecapRecommendationProvider recommendations = new RecapRecommendationProvider();
    private boolean suggestionsEnabled = true;
    private final RecapCliSource source;
    private final RecapOutput output;
    private final ExecutionMode mode;

    ExplorationCommands(@NotNull RecapCliSource source, @NotNull RecapOutput output, @NotNull ExecutionMode mode)
    {
        this.source = source;
        this.output = output;
        this.mode = mode;
    }

    @NotNull
    List<@NotNull NoteMatch> currentChoices()
    {
        return sessions.active().navigation().currentChoices();
    }

    void handle(@NotNull RecapCommand.Exploration command) throws NoteAccessFailure
    {
        switch (command) {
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

    private void visit(@NotNull RecapView view)
    {
        sessions.active().navigation().visit(view);
        display(view);
    }

    private void display(@NotNull RecapView view)
    {
        output.showView(view);
        showDraftWarning(view);
    }

    private void showDraftWarning(@NotNull RecapView view)
    {
        if (sessions.active().draft().filter(draft -> draft.hasChangedRecapForSameNote(view)).isPresent()) {
            output.showDraftWarning();
        }
    }

    private void startDraft(@NotNull String text)
    {
        output.showDraftStart(sessions.active().startDraft(text));
    }

    private void showDraft()
    {
        var session = sessions.active();
        session.draft().ifPresentOrElse(output::showDraft, output::showNoDraft);
        session.navigation().current().ifPresent(this::showDraftWarning);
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
        if (!sessions.switchTo(number)) {
            output.showInputError(RecapCommandParser.InputProblem.INVALID_SESSION);
            return;
        }
        output.showActiveSession(sessions);
        displaySnapshot(sessions.active().navigation().current());
    }

    private void back()
    {
        displaySnapshot(sessions.active().navigation().back());
    }

    private void showHistory()
    {
        output.showHistory(sessions.active().navigation().history());
    }

    private void showSessions()
    {
        output.showSessions(sessions);
    }

    private void displaySnapshot(@NotNull Optional<RecapView> snapshot)
    {
        snapshot.ifPresent(view -> {
            output.showSnapshotNotice();
            display(view);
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
        var view = current.get();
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
