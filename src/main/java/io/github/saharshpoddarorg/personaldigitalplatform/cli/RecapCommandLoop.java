package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteSearch.NoteMatch;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.NoteFound;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.NoteNotFound;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.RecapRequest;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.SearchResults;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.UnsupportedMode;
import io.github.saharshpoddarorg.personaldigitalplatform.study.RecapView;
import io.github.saharshpoddarorg.personaldigitalplatform.study.StudyCheckpoints;
import io.github.saharshpoddarorg.personaldigitalplatform.study.StudySource;
import io.github.saharshpoddarorg.personaldigitalplatform.study.StudyActivity;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

/** Runs one invocation. Quick lookup retains only the latest list of choices. */
public final class RecapCommandLoop
{

    enum Outcome
    {

        COMPLETE,
        UNSUPPORTED_MODE
    }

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
    public Outcome run() throws IOException, NoteAccessFailure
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
                            .orElseGet(RecapCommand.Done::new);
            // New lookups check access inside StudySource. Other commands can display cached state.
            if (!(command instanceof RecapCommand.Done || command instanceof RecapCommand.Lookup)) {
                source.requireAccess();
            }

            RecapRequest request;
            switch (command) {
                case RecapCommand.Pause pause -> {
                    if (exploration.pause(pause.name())) {
                        return Outcome.COMPLETE;
                    }
                    continue;
                }
                case RecapCommand.CheckpointManagement management -> {
                    exploration.manageCheckpoint(management);
                    continue;
                }
                case RecapCommand.Recovery restore -> {
                    if (!restoreAllowed) {
                        output.showCheckpointNotice(CheckpointNotice.RESTORE_TOO_LATE);
                    }
                    else if (exploration.restore(restore)) {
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
            if (options.explore()) {
                exploration.execute(new StudyActivity.Lookup(request));
                continue;
            }
            var study = source.prepareForStudy(request, options.mode());
            switch (study.result()) {
                case UnsupportedMode _ -> {
                    return Outcome.UNSUPPORTED_MODE;
                }
                case NoteNotFound _ -> output.showUnknownReference();
                case SearchResults search -> {
                    output.showView(RecapView.of(request, study));
                    quickChoices = search.matches();
                }
                case NoteFound _ -> {
                    output.showView(RecapView.of(request, study));
                    return Outcome.COMPLETE;
                }
            }
        }
    }
}
