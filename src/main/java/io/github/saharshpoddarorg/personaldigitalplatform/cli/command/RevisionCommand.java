package io.github.saharshpoddarorg.personaldigitalplatform.cli.command;

public sealed interface RevisionCommand extends ExplorationCommand
        permits AnswerCommand, RevisionAction
{
}
