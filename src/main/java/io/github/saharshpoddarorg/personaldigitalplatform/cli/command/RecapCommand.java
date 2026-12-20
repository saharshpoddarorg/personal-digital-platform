package io.github.saharshpoddarorg.personaldigitalplatform.cli.command;

/** Typed commands produced from interactive input. */
public sealed interface RecapCommand
        permits PauseCommand, RecoveryCommand, CheckpointManagementCommand, LookupCommand, DoneCommand,
                ExplorationCommand
{
}
