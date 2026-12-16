package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.cli.RecapCommandSyntax.Navigation;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.RecapCommandSyntax.Options;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.RecapCommandSyntax.Submit;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.RecapCommandSyntax.SwitchSession;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteSearch.NoteMatch;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.ExecutionMode;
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
    private final Options options;
    private final RecapSessions sessions = new RecapSessions();

    RecapConversation(@NotNull RecapWorkflow workflow, @NotNull RecapInput input,
                      @NotNull RecapOutput output, @NotNull Options options)
    {
        this.workflow = workflow;
        this.input = input;
        this.output = output;
        this.options = options;
    }

    @NotNull
    Outcome run() throws IOException, NoteAccessFailure
    {
        List<@NotNull NoteMatch> quickChoices = List.of();
        if (options.explore()) {
            output.showExplorationHelp();
        }
        while (true) {
            var choices = options.explore() ? sessions.active().choices() : quickChoices;
            var command = input.readCommand(output, options.explore(), choices);
            if (command.isEmpty()) {
                return Outcome.COMPLETE;
            }
            switch (command.get()) {
                case Navigation.DONE -> {
                    return Outcome.COMPLETE;
                }
                case Navigation.REFRESH -> refresh();
                case Navigation.HISTORY -> output.showHistory(sessions.active().history());
                case Navigation.SESSIONS -> output.showSessions(sessions);
                case Navigation.NEW -> {
                    sessions.start();
                    output.showActiveSession(sessions);
                }
                case SwitchSession(int number) -> switchSession(number);
                case Navigation.BACK -> restore(sessions.active().back());
                case Submit(var request) -> {
                    var result = workflow.prepare(request, options.mode());
                    switch (result) {
                        case UnsupportedMode ignored -> {
                            return Outcome.UNSUPPORTED_MODE;
                        }
                        case NoteNotFound ignored -> output.showUnknownReference();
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
        }
    }

    private void switchSession(int number)
    {
        if (!sessions.activate(number)) {
            output.showInputError(RecapCommandSyntax.InputProblem.INVALID_SESSION);
            return;
        }
        output.showActiveSession(sessions);
        restore(sessions.active().current());
    }

    private void restore(@NotNull Optional<RecapView> snapshot)
    {
        snapshot.ifPresent(view -> {
            output.showSnapshotNotice();
            display(view);
        });
    }

    private void refresh()
    {
        var current = sessions.active().current();
        if (current.isEmpty()) {
            output.showNothingToRefresh();
            return;
        }
        // Only repeat deterministic, read-only operations in this experiment.
        if (options.mode() != ExecutionMode.NON_AI) {
            output.showRefreshUnavailable();
            return;
        }
        var view = current.get();
        try {
            var result = workflow.prepare(view.request(), options.mode());
            if (view.result().equals(result)) {
                output.showUnchanged();
                return;
            }
            switch (result) {
                case NoteNotFound ignored -> {
                    output.showUnknownReference();
                    output.showRefreshUnavailable();
                }
                case UnsupportedMode ignored -> output.showRefreshUnavailable();
                case SearchResults search -> showChange(RecapView.of(view.request(), search));
                case NoteFound found -> showChange(RecapView.of(view.request(), found));
            }
        }
        catch (NoteAccessFailure failure) {
            output.showAccessFailure(failure);
            output.showRefreshUnavailable();
        }
    }

    private void showChange(@NotNull RecapView view)
    {
        output.showChanged();
        present(view);
    }

    private void present(@NotNull RecapView view)
    {
        if (options.explore()) {
            sessions.active().visit(view);
        }
        display(view);
    }

    private void display(@NotNull RecapView view)
    {
        switch (view) {
            case RecapView.Search search -> output.showNumberedChoices(search.result());
            case RecapView.Note note -> output.showRecapWithSource(note.result().note());
        }
    }
}
