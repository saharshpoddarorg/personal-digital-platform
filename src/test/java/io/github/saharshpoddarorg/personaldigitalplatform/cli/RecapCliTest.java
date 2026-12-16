package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteReference;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteSearch;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapReader;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.CharBuffer;
import java.util.Optional;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RecapCliTest
{

    @Mock
    private NoteSearch search;

    @Mock
    private RecapReader reader;

    private final ByteArrayOutputStream errors = new ByteArrayOutputStream();

    @ParameterizedTest
    @ValueSource(strings = {"BOUNDED_AI", "AGENT_LED"})
    void rejectsUnavailableModeBeforeReadingInput(String mode)
    {
        var input = new Scanner(buffer -> { throw new AssertionError("Unexpected prompt read"); });
        assertEquals(2, run(input, "--mode=" + mode));
        assertTrue(errors.toString().contains("Unsupported mode: " + mode));
        verifyNoInteractions(search, reader);
    }

    @Test
    void backUsesTheDisplayedSnapshotWithoutRepeatingAccess() throws NoteAccessFailure
    {
        var first = new NoteReference("one.md");
        var second = new NoteReference("two.md");
        when(reader.read(first)).thenReturn(Optional.of(new RecapReader.RecapNote("One", "one.md", Optional.empty())));
        when(reader.read(second)).thenReturn(Optional.of(new RecapReader.RecapNote("Two", "two.md", Optional.empty())));

        assertEquals(0, run(new Scanner("ref:one.md\nref:two.md\n/new\n/switch 1\n/back\n/done\n"), "--explore"));
        verify(reader).read(first);
        verify(reader).read(second);
        verifyNoMoreInteractions(reader, search);
    }

    @Test
    void explorationCannotBypassModeChecksOrAcceptDuplicateFlags()
    {
        assertEquals(2, run(new Scanner("topic"), "--explore", "--mode=AGENT_LED"));
        assertEquals(2, run(new Scanner("topic"), "--explore", "--explore"));
        verifyNoInteractions(search, reader);
    }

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

    private int run(Scanner input, String... args)
    {
        var workflow = new RecapWorkflow(search, reader);
        var output = new RecapOutput(new PrintStream(OutputStream.nullOutputStream()), new PrintStream(errors));
        try (input) {
            return new RecapCli(workflow, input, output).run(args);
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
