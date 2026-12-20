package io.github.saharshpoddarorg.personaldigitalplatform.cli.command;

import org.jetbrains.annotations.NotNull;

public record DeleteSaveCommand(@NotNull String name, boolean confirmed) implements CheckpointManagementCommand
{
}
