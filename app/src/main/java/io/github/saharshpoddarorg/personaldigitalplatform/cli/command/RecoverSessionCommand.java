package io.github.saharshpoddarorg.personaldigitalplatform.cli.command;

import io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.RecoveryMode;
import org.jetbrains.annotations.NotNull;

public record RecoverSessionCommand(@NotNull String name, int number, @NotNull RecoveryMode kind)
        implements RecoveryCommand
{
}
