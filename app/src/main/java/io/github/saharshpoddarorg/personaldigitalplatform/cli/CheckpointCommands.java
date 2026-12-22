package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.CheckpointManagementCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.DeleteSaveCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.InspectSaveCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.ListSavesCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.RecoverSessionCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.RecoveryCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.RestoreStudyCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.output.CheckpointNotice;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.output.RecapOutput;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.PauseFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.StudyCheckpoints;
import io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.codec.CheckpointLimitExceeded;
import io.github.saharshpoddarorg.personaldigitalplatform.study.session.ExplorationSessions;
import io.github.saharshpoddarorg.personaldigitalplatform.study.source.StudySource;
import io.github.saharshpoddarorg.personaldigitalplatform.workflow.ExecutionMode;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.Instant;
import java.util.Optional;

/** Runs checkpoint commands without retaining a live session set between operations. */
public final class CheckpointCommands
{

    @NotNull private final StudySource source;
    @NotNull private final Optional<StudyCheckpoints> saves;
    @NotNull private final RecapOutput output;

    public CheckpointCommands(
            @NotNull StudySource source,
            @NotNull Optional<StudyCheckpoints> saves,
            @NotNull RecapOutput output,
            @NotNull ExecutionMode mode)
    {
        this.source = source;
        this.saves = mode == ExecutionMode.NON_AI ? saves : Optional.empty();
        this.output = output;
    }

    public boolean canSave()
    {
        return saves.isPresent();
    }

    public void showHelp()
    {
        saves.ifPresent(store -> output.showCheckpointNotice(CheckpointNotice.HELP, store.directoryLabel()));
    }

    public boolean pause(@NotNull String name, @NotNull ExplorationSessions sessions) throws NoteAccessFailure
    {
        if (saves.isEmpty()) {
            output.showCheckpointNotice(CheckpointNotice.PAUSE_UNAVAILABLE);
            return false;
        }
        try {
            var result = saves.get().pause(name, source, sessions);
            output.showCheckpointNotice(switch (result) {
                case PUBLISHED -> CheckpointNotice.PAUSED;
                case PUBLISHED_WITH_CLEANUP_WARNING -> CheckpointNotice.PAUSED_WITH_CLEANUP_WARNING;
            }, saves.get().directoryLabel());
            return true;
        }
        catch (PauseFailure failure) {
            output.showPauseFailure(failure);
            return false;
        }
        catch (CheckpointLimitExceeded failure) {
            output.showCheckpointLimit(failure);
            return false;
        }
        catch (NoteAccessFailure failure) {
            output.showRecoverableFailure(failure);
        }
        catch (IOException | UnsupportedOperationException | SecurityException failure) {
            // File paths and saved data stay out of terminal diagnostics.
        }
        output.showCheckpointNotice(CheckpointNotice.PAUSE_FAILED);
        return false;
    }

    public void manage(@NotNull CheckpointManagementCommand command) throws NoteAccessFailure
    {
        if (saves.isEmpty()) {
            output.showCheckpointNotice(CheckpointNotice.RESTORE_UNAVAILABLE);
            return;
        }
        var checkpoints = saves.get();
        try {
            switch (command) {
                case ListSavesCommand _ -> output.showSaves(checkpoints.list(source, Instant.now()));
                case InspectSaveCommand(var name) -> output.showInspection(checkpoints.inspect(name, source));
                case DeleteSaveCommand(var name, var confirmed) -> {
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
            output.showRecoverableFailure(failure);
        }
        catch (IOException | UncheckedIOException | UnsupportedOperationException | SecurityException failure) {
            output.showCheckpointNotice(CheckpointNotice.MANAGEMENT_FAILED);
        }
    }

    @NotNull
    public Optional<ExplorationSessions> restore(@NotNull RecoveryCommand command) throws NoteAccessFailure
    {
        if (saves.isEmpty()) {
            output.showCheckpointNotice(CheckpointNotice.RESTORE_UNAVAILABLE);
            return Optional.empty();
        }
        ExplorationSessions restored;
        try {
            restored = switch (command) {
                case RestoreStudyCommand(var name) -> saves.get().restore(name, source);
                case RecoverSessionCommand recovery ->
                        saves.get().recover(recovery.name(), recovery.number(), recovery.kind(), source);
            };
        }
        catch (NoteAccessFailure failure) {
            output.showRecoverableFailure(failure);
            return Optional.empty();
        }
        catch (IOException | UnsupportedOperationException | SecurityException failure) {
            output.showCheckpointNotice(CheckpointNotice.RESTORE_FAILED);
            return Optional.empty();
        }
        if (command instanceof RecoverSessionCommand recovery) {
            output.showCheckpointNotice(switch (recovery.kind()) {
                case EXACT -> CheckpointNotice.RECOVERED;
                case FRESH -> CheckpointNotice.REOPENED;
                case OUTER -> CheckpointNotice.OUTER_RECOVERED;
                case OUTER_WITHOUT_DRAFT -> CheckpointNotice.OUTER_WITHOUT_DRAFT;
            });
        }
        return Optional.of(restored);
    }
}
