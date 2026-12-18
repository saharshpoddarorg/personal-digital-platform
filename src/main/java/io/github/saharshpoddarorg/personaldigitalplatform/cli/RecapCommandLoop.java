package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteSearch.NoteMatch;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.NoteFound;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.NoteNotFound;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.RecapRequest;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.SearchResults;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.UnsupportedMode;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.util.List;

/** Runs one invocation. Quick lookup retains only the latest list of choices. */
final class RecapCommandLoop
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
    private final ExplorationCommands exploration;

    RecapCommandLoop(
        @NotNull RecapCliSource source,
        @NotNull RecapInput input,
        @NotNull RecapOutput output,
        @NotNull RecapOptions options)
    {
        this.source = source;
        this.input = input;
        this.output = output;
        this.options = options;
        this.exploration = new ExplorationCommands(source, output, options.mode());
    }

    @NotNull
    Outcome run() throws IOException, NoteAccessFailure
    {
        List<@NotNull NoteMatch> quickChoices = List.of();
        if (options.explore()) {
            output.showExplorationHelp();
            if (source.saves().isPresent()) {
                output.showCheckpointStatus(CheckpointStatus.HELP);
            }
        }
        boolean restoreAllowed = true;
        while (true) {
            var choices = options.explore() ? exploration.currentChoices() : quickChoices;
            var command = input.readCommand(output, options.explore(), choices).orElseGet(RecapCommand.Done::new);
            if (!(command instanceof RecapCommand.Done)) {
                source.requireAccess();
            }

            RecapRequest request;
            switch (command) {
                case RecapCommand.Pause pause -> {
                    if (exploration.applyCheckpoint(pause)) {
                        return Outcome.COMPLETE;
                    }
                    continue;
                }
                case RecapCommand.Restore restore -> {
                    if (!restoreAllowed) {
                        output.showCheckpointStatus(CheckpointStatus.RESTORE_TOO_LATE);
                    }
                    else if (exploration.applyCheckpoint(restore)) {
                        restoreAllowed = false;
                    }
                    continue;
                }
                case RecapCommand.Done _ -> {
                    return Outcome.COMPLETE;
                }
                case RecapCommand.Exploration action -> {
                    restoreAllowed = false;
                    exploration.handle(action);
                    continue;
                }
                case RecapCommand.Lookup lookup -> request = lookup.request();
            }

            restoreAllowed = false;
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
