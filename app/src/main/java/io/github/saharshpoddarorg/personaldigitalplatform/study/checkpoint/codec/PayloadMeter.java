package io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.codec;

import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Count actual wire bytes. Once the bounded buffer fills, count only and never return a partial payload. */
public final class PayloadMeter extends OutputStream
{
    private final CheckpointBuffer buffer = new CheckpointBuffer();
    private final List<SessionUsage> sessions = new ArrayList<>();
    private long bytes;
    private long sessionStart;
    private long editableBytes;

    @Override
    public void write(int value) throws IOException
    {
        if (++bytes <= CheckpointBuffer.MAX_PAYLOAD_BYTES) {
            buffer.write(value);
        }
    }

    @Override
    public void write(byte @NotNull [] data, int offset, int length) throws IOException
    {
        Objects.checkFromIndexSize(offset, length, data.length);
        bytes += length;
        if (bytes <= CheckpointBuffer.MAX_PAYLOAD_BYTES) {
            buffer.write(data, offset, length);
        }
    }

    public long size()
    {
        return bytes;
    }

    public void beginSession()
    {
        sessionStart = bytes;
        editableBytes = 0;
    }

    public void recordText(long start)
    {
        // writeUTF prefixes each string with an unsigned short, even for empty text.
        editableBytes += bytes - start - Short.BYTES;
    }

    public void endSession(long historyBytes)
    {
        sessions.add(new SessionUsage(sessions.size() + 1, bytes - sessionStart, historyBytes, editableBytes));
    }

    public byte @NotNull [] finish() throws CheckpointLimitExceeded
    {
        if (bytes > CheckpointBuffer.MAX_PAYLOAD_BYTES) {
            throw new CheckpointLimitExceeded(bytes, sessions);
        }
        return buffer.toByteArray();
    }
}
