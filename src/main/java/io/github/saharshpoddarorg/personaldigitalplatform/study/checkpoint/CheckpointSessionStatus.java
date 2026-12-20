package io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint;

import org.jetbrains.annotations.NotNull;

public record CheckpointSessionStatus(int number, boolean active, @NotNull CheckpointVerification verification)
{
}
