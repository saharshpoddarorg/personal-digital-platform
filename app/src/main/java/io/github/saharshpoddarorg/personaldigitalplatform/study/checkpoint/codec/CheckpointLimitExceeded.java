package io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.codec;

import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.util.List;

/** Safe metadata only. UTFDataFormatException can include part of the original text. */
public final class CheckpointLimitExceeded extends IOException
{
    private static final long serialVersionUID = 1L;
    @NotNull private final CheckpointLimit limit;
    private final int sessionNumber;
    private final long payloadBytes;
    @NotNull private final List<SessionUsage> usage;

    public CheckpointLimitExceeded(@NotNull CheckpointLimit limit, int sessionNumber)
    {
        super(limit.name());
        this.limit = limit;
        this.sessionNumber = sessionNumber;
        payloadBytes = 0;
        usage = List.of();
    }

    public CheckpointLimitExceeded(long payloadBytes, @NotNull List<SessionUsage> usage)
    {
        super(CheckpointLimit.PAYLOAD.name());
        limit = CheckpointLimit.PAYLOAD;
        sessionNumber = 0;
        this.payloadBytes = payloadBytes;
        this.usage = List.copyOf(usage);
    }

    /** Includes the shared header, excludes the file checksum. Zero when no complete measurement exists. */
    public long payloadBytes()
    {
        return payloadBytes;
    }

    @NotNull
    public List<SessionUsage> usage()
    {
        return usage;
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
