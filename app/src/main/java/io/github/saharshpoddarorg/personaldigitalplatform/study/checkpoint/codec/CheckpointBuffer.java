package io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.codec;

import org.jetbrains.annotations.NotNull;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;

/** Reject oversized saves before allocating space for the rest of the sessions. */
public final class CheckpointBuffer extends OutputStream
{

    public static final int MAX_PAYLOAD_BYTES = 1024 * 1024;
    private final ByteArrayOutputStream bytes = new ByteArrayOutputStream();

    @Override
    public void write(int value) throws IOException
    {
        requireSpace(1);
        bytes.write(value);
    }

    @Override
    public void write(byte[] data, int offset, int length) throws IOException
    {
        requireSpace(length);
        bytes.write(data, offset, length);
    }

    public byte @NotNull [] toByteArray()
    {
        return bytes.toByteArray();
    }

    private void requireSpace(int length) throws IOException
    {
        if (length > MAX_PAYLOAD_BYTES - bytes.size()) {
            throw new CheckpointLimitExceeded(CheckpointLimit.PAYLOAD, 0);
        }
    }
}
