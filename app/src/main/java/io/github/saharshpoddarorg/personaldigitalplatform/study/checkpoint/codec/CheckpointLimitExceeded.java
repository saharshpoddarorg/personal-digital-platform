package io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.codec;

import org.jetbrains.annotations.NotNull;

import java.io.IOException;

/** Safe metadata only. UTFDataFormatException can include part of the original text. */
public final class CheckpointLimitExceeded extends IOException
{
    private static final long serialVersionUID = 1L;
    @NotNull private final CheckpointLimit limit;
    private final int sessionNumber;

    public CheckpointLimitExceeded(@NotNull CheckpointLimit limit, int sessionNumber)
    {
        super(limit.name());
        this.limit = limit;
        this.sessionNumber = sessionNumber;
    }

    @NotNull
    public CheckpointLimit limit()
    {
        return limit;
    }

    /** Zero identifies a limit on the whole checkpoint. */
    public int sessionNumber()
    {
        return sessionNumber;
    }
}
