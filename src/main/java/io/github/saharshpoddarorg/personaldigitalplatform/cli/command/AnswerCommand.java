package io.github.saharshpoddarorg.personaldigitalplatform.cli.command;

import org.jetbrains.annotations.NotNull;

public record AnswerCommand(@NotNull String text) implements RevisionCommand
{
}
