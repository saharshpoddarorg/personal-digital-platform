package io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.codec;

import java.util.Arrays;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;

/** Persisted headers are independent of enum spelling and declaration order. */
public enum CheckpointLayout
{

    OPEN_SESSIONS("sample-study/1/NON_AI", false, false, false),
    SESSION_STATUS("sample-study/2/NON_AI", true, false, false),
    ENHANCEMENTS("sample-study/3/NON_AI", true, true, false),
    REVIEWS("sample-study/4/NON_AI", true, true, true);

    @NotNull private final String header;
    private final boolean sessionStatus;
    private final boolean enhancements;
    private final boolean reviews;

    private CheckpointLayout(@NotNull String header, boolean sessionStatus, boolean enhancements, boolean reviews)
    {
        this.header = header;
        this.sessionStatus = sessionStatus;
        this.enhancements = enhancements;
        this.reviews = reviews;
    }

    @NotNull
    public static CheckpointLayout fromHeader(@NotNull String header) throws IOException
    {
        return Arrays.stream(values())
                .filter(layout -> header.equals(layout.header()))
                .findFirst()
                .orElseThrow(() -> new IOException("Unsupported checkpoint header"));
    }

    @NotNull
    public String header()
    {
        return header;
    }

    public boolean includesSessionStatus()
    {
        return sessionStatus;
    }

    public boolean includesEnhancements()
    {
        return enhancements;
    }

    public boolean includesReviews()
    {
        return reviews;
    }
}
