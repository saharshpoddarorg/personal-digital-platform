package io.github.saharshpoddarorg.personaldigitalplatform.cli.command;

public sealed interface ExplorationCommand extends RecapCommand
        permits CloseSessionCommand, ResumeRevisionCommand, SwitchSessionCommand, ReviewEnhancementCommand,
                EnhanceCommand, EditEnhancementCommand, StartDraftCommand, SetObjectiveCommand, RevisionCommand,
                ExplorationAction
{
}
