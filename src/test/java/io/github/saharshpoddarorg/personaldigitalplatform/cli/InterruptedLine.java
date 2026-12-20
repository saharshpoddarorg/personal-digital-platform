package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import java.io.IOException;
import java.nio.CharBuffer;

public final class InterruptedLine implements Readable
{

    private boolean started;

    @Override
    public int read(CharBuffer buffer) throws IOException
    {
        if (started) {
            throw new IOException();
        }
        started = true;
        String partial = "ref:note";
        buffer.put(partial);
        return partial.length();
    }
}
