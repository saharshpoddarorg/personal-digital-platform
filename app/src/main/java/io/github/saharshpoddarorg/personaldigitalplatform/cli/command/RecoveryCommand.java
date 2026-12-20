package io.github.saharshpoddarorg.personaldigitalplatform.cli.command;

public sealed interface RecoveryCommand extends RecapCommand
        permits RecoverSessionCommand, RestoreStudyCommand
{
}
