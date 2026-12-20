package io.github.saharshpoddarorg.personaldigitalplatform.cli.command;

import org.jetbrains.annotations.NotNull;

public record InspectSaveCommand(@NotNull String name) implements CheckpointManagementCommand
{
}
