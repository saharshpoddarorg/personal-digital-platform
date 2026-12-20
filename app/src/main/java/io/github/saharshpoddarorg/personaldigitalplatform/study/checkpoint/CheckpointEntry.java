package io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint;

import org.jetbrains.annotations.NotNull;

public record CheckpointEntry(@NotNull String name, long ageDays)
{

    private static final int RETENTION_REVIEW_AFTER_DAYS = 30;

    public boolean reviewDue()
    {
        return ageDays >= RETENTION_REVIEW_AFTER_DAYS;
    }
}
