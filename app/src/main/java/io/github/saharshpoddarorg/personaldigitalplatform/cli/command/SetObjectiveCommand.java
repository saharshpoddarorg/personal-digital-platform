package io.github.saharshpoddarorg.personaldigitalplatform.cli.command;

import org.jetbrains.annotations.NotNull;

public record SetObjectiveCommand(@NotNull String label) implements ExplorationCommand
{
}
