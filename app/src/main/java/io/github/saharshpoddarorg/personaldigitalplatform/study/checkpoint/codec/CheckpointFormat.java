package io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.codec;

import org.jetbrains.annotations.NotNull;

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
    public static final int MAX_ITEMS = 1024;

    public static final String STATUS_REVIEWED = "REVIEWED";
    public static final String STATUS_APPROVED = "APPROVED";
    public static final String STATUS_REJECTED = "REJECTED";
    public static final String STATUS_APPLIED = "APPLIED";

    private CheckpointFormat()
    {
    }

    /** DataOutput.writeUTF counts UTF-16 units independently, including each half of a surrogate pair. */
    public static boolean fitsText(@NotNull String value)
    {
        int remaining = 65535;
        for (int i = 0; i < value.length(); i++) {
            char unit = value.charAt(i);
            remaining -= unit >= 1 && unit <= 127 ? 1 : unit <= 2047 ? 2 : 3;
            if (remaining < 0) {
                return false;
            }
        }
        return true;
    }

    public static int validateItemCount(int size) throws IOException
    {
        if (size < 0 || size > MAX_ITEMS) {
            throw new IOException("Checkpoint limit exceeded");
        }
        return size;
    }
}
