package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.cli.RecapCommandSyntax.Navigation;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.RecapCommandSyntax.Submit;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.RecapCommandSyntax.SwitchSession;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteSearch.NoteMatch;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow;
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

    private final RecapWorkflow workflow;
    private final RecapInput input;
    private final RecapOutput output;
    private final RecapOptions options;
    private final RecapExploration exploration;

    RecapConversation(
        @NotNull RecapWorkflow workflow,
        @NotNull RecapInput input,
        @NotNull RecapOutput output,
        @NotNull RecapOptions options)
    {
        this.workflow = workflow;
        this.input = input;
        this.output = output;
        this.options = options;
        this.exploration = new RecapExploration(workflow, output, options.mode());
    }

    @NotNull
    Outcome run() throws IOException, NoteAccessFailure
    {
        List<@NotNull NoteMatch> quickChoices = List.of();
        if (options.explore()) {
            output.showExplorationHelp();
        }
        while (true) {
            var next = nextRequest(quickChoices);
            if (next.isEmpty()) {
                return Outcome.COMPLETE;
            }
            var request = next.get();
            switch (workflow.prepare(request, options.mode())) {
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

    /** Handle navigation until the user submits a lookup or ends the conversation. */
    @NotNull
    private Optional<RecapRequest> nextRequest(@NotNull List<@NotNull NoteMatch> quickChoices) throws IOException
    {
        while (true) {
            var choices = options.explore() ? exploration.choices() : quickChoices;
            var command = input.readCommand(output, options.explore(), choices);
            switch (command.orElse(Navigation.DONE)) {
                case Navigation.DONE -> {
                    return Optional.empty();
                }
                case Submit(var request) -> {
                    return Optional.of(request);
                }
                case Navigation.NEW -> exploration.startSession();
                case SwitchSession(int number) -> exploration.switchSession(number);
                case Navigation.BACK -> exploration.back();
                case Navigation.REFRESH -> exploration.refresh();
                case Navigation.HISTORY -> exploration.showHistory();
                case Navigation.SESSIONS -> exploration.showSessions();
            }
        }
    }

    private void present(@NotNull RecapView view)
    {
        if (options.explore()) {
            exploration.visit(view);
        }
        else {
            output.showView(view);
        }
    }
}
