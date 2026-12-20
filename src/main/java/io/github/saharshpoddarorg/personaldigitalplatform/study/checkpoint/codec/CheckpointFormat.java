package io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.codec;

import java.io.IOException;

/** Shared wire tags and collection limits for the study model. */
public final class CheckpointFormat
{

    public static final String VISIT_ENHANCEMENT = "ENHANCEMENT";
    public static final int ENHANCEMENT_FRAME = 2;
    public static final String SESSION_OPEN = "OPEN";
    public static final String SESSION_COMPLETED = "COMPLETED";
    public static final String SESSION_ABANDONED = "ABANDONED";
    public static final String VISIT_SEARCH = "SEARCH";
    public static final String VISIT_NOTE = "NOTE";
    public static final String VISIT_REVISION = "REVISION";
    private static final int MAX_ITEMS = 1024;

    public static final String STATUS_REVIEWED = "REVIEWED";
    public static final String STATUS_APPROVED = "APPROVED";
    public static final String STATUS_REJECTED = "REJECTED";
    public static final String STATUS_APPLIED = "APPLIED";

    private CheckpointFormat()
    {
    }

    public static int validateItemCount(int size) throws IOException
    {
        if (size < 0 || size > MAX_ITEMS) {
            throw new IOException("Checkpoint limit exceeded");
        }
        return size;
    }
}
