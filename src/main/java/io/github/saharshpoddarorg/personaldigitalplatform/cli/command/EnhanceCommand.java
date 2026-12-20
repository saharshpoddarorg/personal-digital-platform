package io.github.saharshpoddarorg.personaldigitalplatform.cli.command;

import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public record EnhanceCommand(@NotNull Optional<String> addition) implements ExplorationCommand
{
}
