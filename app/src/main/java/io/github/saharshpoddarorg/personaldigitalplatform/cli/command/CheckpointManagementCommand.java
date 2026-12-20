package io.github.saharshpoddarorg.personaldigitalplatform.cli.command;

public sealed interface CheckpointManagementCommand extends RecapCommand
        permits ListSavesCommand, InspectSaveCommand, DeleteSaveCommand
{
}
