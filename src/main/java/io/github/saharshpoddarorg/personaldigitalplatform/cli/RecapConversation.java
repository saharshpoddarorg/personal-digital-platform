package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.cli.RecapCommand.ExplorationAction;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.RecapCommand.Submit;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.RecapCommand.SwitchSession;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteSearch.NoteMatch;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.RecapRequest;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.NoteFound;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.NoteNotFound;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.SearchResults;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.UnsupportedMode;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

/** Runs one invocation. Quick lookup retains only the latest list of choices. */
final class RecapConversation
{

    enum Outcome
    {
        COMPLETE,
        UNSUPPORTED_MODE
    }

    private final RecapCliSource source;
    private final RecapInput input;
    private final RecapOutput output;
    private final RecapOptions options;
    private final RecapExploration exploration;
    private boolean restoreAllowed = true;

    RecapConversation(
        @NotNull RecapCliSource source,
        @NotNull RecapInput input,
        @NotNull RecapOutput output,
        @NotNull RecapOptions options)
    {
        this.source = source;
        this.input = input;
        this.output = output;
        this.options = options;
        this.exploration = new RecapExploration(source, output, options.mode());
    }

    @NotNull
    Outcome run() throws IOException, NoteAccessFailure
    {
        List<@NotNull NoteMatch> quickChoices = List.of();
        if (options.explore()) {
            output.showExplorationHelp();
            if (source.saves().isPresent()) {
                output.showCheckpointHelp();
            }
        }
        while (true) {
            var next = nextRequest(quickChoices);
            if (next.isEmpty()) {
                return Outcome.COMPLETE;
            }
            var request = next.get();
            switch (source.prepare(request, options.mode())) {
                case UnsupportedMode _ -> {
                    return Outcome.UNSUPPORTED_MODE;
                }
                case NoteNotFound _ -> output.showUnknownReference();
                case SearchResults search -> {
                    present(RecapView.of(request, search));
                    if (!options.explore()) {
                        quickChoices = search.matches();
                    }
                }
                case NoteFound found -> {
                    present(RecapView.of(request, found));
                    if (!options.explore()) {
                        return Outcome.COMPLETE;
                    }
                }
            }
        }
    }

    /** Handle exploration actions until the user submits a lookup or ends the conversation. */
    @NotNull
    private Optional<RecapRequest> nextRequest(@NotNull List<@NotNull NoteMatch> quickChoices)
            throws IOException, NoteAccessFailure
    {
        while (true) {
            var choices = options.explore() ? exploration.choices() : quickChoices;
            var command = input.readCommand(output, options.explore(), choices);
            if (command.isPresent() && command.get() != ExplorationAction.DONE) {
                source.requireAccess();
            }
            if (!(command.orElse(null) instanceof RecapCommand.Checkpoint)) {
                restoreAllowed = false;
            }
            switch (command.orElse(ExplorationAction.DONE)) {
                case RecapCommand.Checkpoint(var pause, var name) -> {
                    if (pause) {
                        if (exploration.pause(name)) {
                            return Optional.empty();
                        }
                    }
                    else if (restoreAllowed) {
                        restoreAllowed = !exploration.restore(name);
                    }
                    else {
                        output.showCheckpointStatus("Restore only at the start of a new exploration.");
                    }
                }
                case ExplorationAction.DONE -> {
                    return Optional.empty();
                }
                case Submit(var request) -> {
                    return Optional.of(request);
                }
                case RecapCommand.Revision action -> exploration.revise(action);
                case RecapCommand.SetObjective(var label) -> exploration.setObjectiveLabel(label);
                case ExplorationAction.SHOW_SUGGESTIONS_SETTING -> exploration.showSuggestionsSetting();
                case ExplorationAction.ENABLE_SUGGESTIONS -> exploration.setSuggestionsEnabled(true);
                case ExplorationAction.DISABLE_SUGGESTIONS -> exploration.setSuggestionsEnabled(false);
                case ExplorationAction.SHOW_OBJECTIVE -> exploration.showObjective();
                case ExplorationAction.PREVIEW_RESTART -> output.showRestartPreview();
                case ExplorationAction.CONFIRM_RESTART -> exploration.restartActiveSession();
                case RecapCommand.StartDraft(var text) -> exploration.startDraft(text);
                case ExplorationAction.SHOW_DRAFT -> exploration.showDraft();
                case ExplorationAction.DISCARD_DRAFT -> exploration.discardDraft();
                case ExplorationAction.NEW -> exploration.startSession();
                case SwitchSession(int number) -> exploration.switchSession(number);
                case ExplorationAction.BACK -> exploration.back();
                case ExplorationAction.REFRESH -> exploration.refresh();
                case ExplorationAction.HISTORY -> exploration.showHistory();
                case ExplorationAction.SESSIONS -> exploration.showSessions();
            }
        }
    }

    private void present(@NotNull RecapView view)
    {
        if (options.explore()) {
            exploration.presentLookup(view);
        }
        else {
            output.showView(view);
        }
    }
}
