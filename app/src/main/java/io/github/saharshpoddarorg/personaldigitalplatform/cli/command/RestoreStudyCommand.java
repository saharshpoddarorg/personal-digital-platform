package io.github.saharshpoddarorg.personaldigitalplatform.cli.command;

import org.jetbrains.annotations.NotNull;

public record RestoreStudyCommand(@NotNull String name) implements RecoveryCommand
{
}
