package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteSearch;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapReader;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.CharBuffer;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class RecapCliTest
{
    @Mock
    private NoteSearch search;

    @Mock
    private RecapReader reader;

    private final ByteArrayOutputStream errors = new ByteArrayOutputStream();

    @Test
    void endOfInputExitsSuccessfully()
    {
        assertEquals(0, run(new Scanner("")));
        assertEquals("", errors.toString());
        verifyNoInteractions(search, reader);
    }

    @Test
    void readFailureBeforeFirstCommandReportsAnError()
    {
        assertReadFailure(new Scanner(buffer -> { throw new IOException(); }));
    }

    @Test
    void readFailureDiscardsAnIncompleteReference()
    {
        assertReadFailure(new Scanner(new InterruptedLine()));
    }

    private void assertReadFailure(Scanner input)
    {
        assertEquals(1, run(input));
        assertEquals("Technical failure: Could not read terminal input." + System.lineSeparator(), errors.toString());
        verifyNoInteractions(search, reader);
    }

    private int run(Scanner input)
    {
        var workflow = new RecapWorkflow(search, reader);
        var output = new RecapOutput(new PrintStream(OutputStream.nullOutputStream()), new PrintStream(errors));
        try (input) {
            return new RecapCli(workflow, input, output).run(new String[0]);
        }
    }

    private static final class InterruptedLine implements Readable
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
}
