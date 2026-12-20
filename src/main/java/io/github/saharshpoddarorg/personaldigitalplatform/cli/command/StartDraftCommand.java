package io.github.saharshpoddarorg.personaldigitalplatform.cli.command;

import org.jetbrains.annotations.NotNull;

public record StartDraftCommand(@NotNull String text) implements ExplorationCommand
{
}
