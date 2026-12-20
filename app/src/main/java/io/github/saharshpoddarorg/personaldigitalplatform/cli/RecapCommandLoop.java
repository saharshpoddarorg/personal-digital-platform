package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.CheckpointManagementCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.DoneCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.ExplorationCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.LookupCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.PauseCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.RecoveryCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.input.RecapOptions;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.output.CheckpointNotice;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.output.RecapOutput;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteMatch;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.request.RecapRequest;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.result.NoteFound;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.result.NoteNotFound;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.result.SearchResults;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.result.UnsupportedMode;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.LookupActivity;
import io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.StudyCheckpoints;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.RecapView;
import io.github.saharshpoddarorg.personaldigitalplatform.study.source.StudySource;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

/** Runs one invocation. Quick lookup retains only the latest list of choices. */
public final class RecapCommandLoop
{

    @NotNull private final StudySource source;
    @NotNull private final RecapInput input;
    @NotNull private final RecapOutput output;
    @NotNull private final RecapOptions options;
    @NotNull private final ExplorationCommands exploration;

    public RecapCommandLoop(
        @NotNull StudySource source,
        @NotNull Optional<StudyCheckpoints> saves,
        @NotNull RecapInput input,
        @NotNull RecapOutput output,
        @NotNull RecapOptions options)
    {
        this.source = source;
        this.input = input;
        this.output = output;
        this.options = options;
        this.exploration = new ExplorationCommands(source, saves, output, options.mode());
    }

    @NotNull
    public CommandLoopOutcome run() throws IOException, NoteAccessFailure
    {
        List<@NotNull NoteMatch> quickChoices = List.of();
        if (options.explore()) {
            output.showExplorationHelp();
            if (exploration.canSave()) {
                output.showCheckpointNotice(CheckpointNotice.HELP);
            }
        }
        boolean restoreAllowed = true;
        while (true) {
            var choices = options.explore() ? exploration.currentChoices() : quickChoices;
            var command =
                    input.readCommand(output, options.explore(), choices)
                            .orElseGet(DoneCommand::new);
            // New lookups check access inside StudySource. Other commands can display cached state.
            if (!(command instanceof DoneCommand || command instanceof LookupCommand)) {
                source.requireAccess();
            }

            RecapRequest request;
            switch (command) {
                case PauseCommand pause -> {
                    if (exploration.pause(pause.name())) {
                        return CommandLoopOutcome.COMPLETE;
                    }
                    continue;
                }
                case CheckpointManagementCommand management -> {
                    exploration.manageCheckpoint(management);
                    continue;
                }
                case RecoveryCommand restore -> {
                    if (!restoreAllowed) {
                        output.showCheckpointNotice(CheckpointNotice.RESTORE_TOO_LATE);
                    }
                    else if (exploration.restore(restore)) {
                        restoreAllowed = false;
                    }
                    continue;
                }
                case DoneCommand _ -> {
                    return CommandLoopOutcome.COMPLETE;
                }
                case ExplorationCommand action -> {
                    restoreAllowed = false;
                    exploration.handle(action);
                    continue;
                }
                case LookupCommand lookup -> request = lookup.request();
            }

            restoreAllowed = false;
            if (options.explore()) {
                exploration.execute(new LookupActivity(request));
                continue;
            }
            var study = source.prepareForStudy(request, options.mode());
            switch (study.result()) {
                case UnsupportedMode _ -> {
                    return CommandLoopOutcome.UNSUPPORTED_MODE;
                }
                case NoteNotFound _ -> output.showUnknownReference();
                case SearchResults search -> {
                    output.showView(RecapView.of(request, study));
                    quickChoices = search.matches();
                }
                case NoteFound _ -> {
                    output.showView(RecapView.of(request, study));
                    return CommandLoopOutcome.COMPLETE;
                }
            }
        }
    }
}
