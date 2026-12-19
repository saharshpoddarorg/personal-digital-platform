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

import java.io.IOException;
import java.nio.CharBuffer;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.times;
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

    private final RecapCliHarness cli = new RecapCliHarness();

    @Test
    void changedNoteWarnsWithoutReplacingDraftOrRereadingOnReturn() throws NoteAccessFailure
    {
        var reference = stubChangedNote();
        var commands = "ref:one.md\n/draft Keep this\n/new\n/switch 1\n/refresh\n/draft\n/back\n/draft\n";
        assertEquals(0, run(new Scanner(commands), "--explore"));

        String text = cli.transcript();
        assertEquals(2, text.lines()
                .filter("Keep this"::equals)
                .count());
        assertEquals(2, text.lines()
                .filter(line -> line.contains("differs from your draft"))
                .count());
        assertTrue(text.indexOf("After") < text.indexOf("differs from your draft"));
        verify(reader, times(2))
                .read(reference);
        verifyNoMoreInteractions(reader, search);
    }

    @Test
    void missingRefreshKeepsDraftAndDifferentNoteDoesNotTriggerAConflict() throws NoteAccessFailure
    {
        var first = new NoteReference("one.md");
        var second = new NoteReference("two.md");
        when(reader.read(first))
                .thenReturn(Optional.of(new RecapReader.RecapNote("One", "one.md", Optional.empty())))
                .thenReturn(Optional.empty());
        when(reader.read(second))
                .thenReturn(Optional.of(new RecapReader.RecapNote("Two", "two.md", Optional.empty())));
        assertEquals(0, run(new Scanner("ref:one.md\n/draft Keep this\n/refresh\nref:two.md\n/draft\n"), "--explore"));
        String text = cli.transcript();
        assertTrue(text.contains("Could not refresh"));
        assertTrue(text.contains("Draft for One [ref:one.md]"));
        assertTrue(text.lines()
                .anyMatch("Keep this"::equals));
        assertEquals(0, text.lines()
                .filter(line -> line.contains("differs from your draft"))
                .count());
    }

    @ParameterizedTest
    @ValueSource(strings = {"/back", "/new", "/history", "/sessions", "/refresh", "/done", "/discard-draft"})
    void extraArgumentsNeitherStartSearchNorReplaceChoices(String action) throws NoteAccessFailure
    {
        var reference = new NoteReference("one.md");
        var match = new NoteSearch.NoteMatch(reference, "One", "one.md");
        when(search.find("topic"))
                .thenReturn(List.of(match));
        when(reader.read(reference))
                .thenReturn(Optional.of(new RecapReader.RecapNote("One", "one.md", Optional.empty())));

        assertEquals(0, run(new Scanner("topic\n" + action + "\t extra\n1\n/done\n"), "--explore"));
        assertTrue(cli.transcript()
                .contains("does not accept arguments"));
        verify(search)
                .find("topic");
        verify(reader)
                .read(reference);
        verifyNoMoreInteractions(search, reader);
    }

    @ParameterizedTest
    @ValueSource(strings = {"BOUNDED_AI", "AGENT_LED"})
    void rejectsUnavailableModeBeforeReadingInput(String mode)
    {
        var input = new Scanner(buffer -> { throw new AssertionError("Unexpected prompt read"); });
        assertEquals(2, run(input, "--mode=" + mode));
        assertTrue(cli.diagnostics()
                .contains("Unsupported mode: " + mode));
        verifyNoInteractions(search, reader);
    }

    @ParameterizedTest
    @ValueSource(strings = {"ref:one.md", "topic"})
    void deniedRefreshEndsAllSessionsBeforeCachedContentCanReturn(String lookup) throws NoteAccessFailure
    {
        var reference = new NoteReference("one.md");
        var note = new RecapReader.RecapNote("One", "one.md", Optional.of("Original recap"));
        var denial = new NoteAccessFailure(
                lookup.equals("topic") ? NoteAccessFailure.Operation.LIST_NOTES : NoteAccessFailure.Operation.READ_NOTE,
                "private/path", NoteAccessFailure.Reason.ACCESS_DENIED, new SecurityException());
        var reads = when(reader.read(reference))
                .thenReturn(Optional.of(note));
        if (lookup.equals("topic")) {
            when(search.find("topic"))
                    .thenReturn(List.of())
                    .thenThrow(denial);
        }
        else {
            reads.thenReturn(Optional.of(note))
                    .thenThrow(denial);
        }

        String commands = "ref:one.md\n/draft Private draft\n/new\n" + lookup +
                "\n/refresh\n/switch 1\n/draft\n/history\n/back\n";
        assertEquals(1, run(new Scanner(commands), "--explore"));
        assertTrue(cli.diagnostics()
                .contains("Access denied"));
        assertFalse(cli.diagnostics()
                .contains("private/path"));
        assertFalse(cli.transcript()
                .contains("Private draft"));
        assertFalse(cli.transcript()
                .contains("Restored snapshot"));
        assertFalse(cli.transcript()
                .contains("Visit history:"));
        assertFalse(cli.transcript()
                .contains("Keeping the previous snapshot"));
    }

    @Test
    void deniedQuickLookupOmitsTheSourcePath() throws NoteAccessFailure
    {
        when(search.find("topic"))
                .thenThrow(new NoteAccessFailure(NoteAccessFailure.Operation.LIST_NOTES,
                "private/path", NoteAccessFailure.Reason.ACCESS_DENIED, new SecurityException()));
        assertEquals(1, run(new Scanner("topic\n")));
        assertTrue(cli.diagnostics()
                .contains("Access denied"));
        assertFalse(cli.diagnostics()
                .contains("private/path"));
    }

    @Test
    void failedSearchRefreshAfterOtherRetainsDisplayedChoices() throws NoteAccessFailure
    {
        var reference = new NoteReference("one.md");
        var match = new NoteSearch.NoteMatch(reference, "One", "one.md");
        when(search.find("topic"))
                .thenReturn(List.of(match))
                .thenThrow(new NoteAccessFailure(NoteAccessFailure.Operation.LIST_NOTES, "notes", new IOException()));

        assertEquals(0, run(new Scanner("topic\nOther\n/refresh\n1\n/done\n"), "--explore"));
        assertTrue(cli.diagnostics()
                .contains("Could not list sample notes"));
        verify(reader)
                .read(reference);
        verify(search, times(2))
                .find("topic");
        verifyNoMoreInteractions(search);
    }

    @Test
    void switchingRestoresTheNoteAndOnlyRefreshReadsItsNewContents() throws NoteAccessFailure
    {
        var reference = stubChangedNote();

        assertEquals(0, run(new Scanner("ref:one.md\n/new\n/switch 1\n/refresh\n/refresh\n/back\n/history\n"), "--explore"));

        String text = cli.transcript();
        assertEquals(List.of("Before", "Before", "After", "Before"),
                text.lines()
                        .filter(line -> line.equals("Before") || line.equals("After"))
                        .toList());
        assertTrue(text.contains("No change to the displayed result."));
        assertEquals(1, text.lines()
                .filter(line -> line.startsWith("Suggestion:"))
                .count());
        assertEquals(2, text.lines()
                .filter("  Note: One"::equals)
                .count());
        verify(reader, times(3))
                .read(reference);
    }

    @ParameterizedTest
    @ValueSource(strings = {"/refresh", "Other\n/refresh"})
    void refreshedNumberingAndPreviousNumberingSelectTheirOwnReferences(String refresh) throws NoteAccessFailure
    {
        var a = new NoteSearch.NoteMatch(new NoteReference("a.md"), "A", "a.md");
        var b = new NoteSearch.NoteMatch(new NoteReference("b.md"), "B", "b.md");
        when(search.find("topic"))
                .thenReturn(List.of(a, b))
                .thenReturn(List.of(b, a));
        when(reader.read(a.reference()))
                .thenReturn(Optional.of(new RecapReader.RecapNote("A", "a.md", Optional.empty())));
        when(reader.read(b.reference()))
                .thenReturn(Optional.of(new RecapReader.RecapNote("B", "b.md", Optional.empty())));

        assertEquals(0, run(new Scanner("topic\n" + refresh + "\n1\n/back\n/back\n1\n"), "--explore"));

        assertEquals(List.of("Source: b.md", "Source: a.md"),
                cli.transcript()
                        .lines()
                        .filter(line -> line.startsWith("Source:"))
                        .toList());
        verify(search, times(2))
                .find("topic");
    }

    @Test
    void missingAndFailedRefreshLeaveTheSnapshotAvailableForRetry() throws NoteAccessFailure
    {
        var reference = new NoteReference("one.md");
        var original = new RecapReader.RecapNote("One", "one.md", Optional.empty());
        when(reader.read(reference))
                .thenReturn(Optional.of(original))
                .thenReturn(Optional.empty())
                .thenThrow(new NoteAccessFailure(NoteAccessFailure.Operation.READ_NOTE, "one.md", new IOException()))
                .thenReturn(Optional.of(original));

        assertEquals(0, run(new Scanner("/refresh\nref:one.md\n/refresh\n/refresh\n/refresh\n/history\n"), "--explore"));

        String text = cli.transcript();
        assertTrue(text.contains("Open a note or search first."));
        assertTrue(text.contains("Unknown sample reference"));
        assertTrue(cli.diagnostics()
                .contains("Could not read one.md"));
        assertTrue(text.contains("No change to the displayed result."));
        assertFalse(text.contains("Suggestion:"));
        assertEquals(1, text.lines()
                .filter("  Note: One"::equals)
                .count());
    }

    @Test
    void backUsesTheDisplayedSnapshotWithoutRepeatingAccess() throws NoteAccessFailure
    {
        var first = new NoteReference("one.md");
        var second = new NoteReference("two.md");
        when(reader.read(first))
                .thenReturn(Optional.of(new RecapReader.RecapNote("One", "one.md", Optional.empty())));
        when(reader.read(second))
                .thenReturn(Optional.of(new RecapReader.RecapNote("Two", "two.md", Optional.empty())));

        assertEquals(0, run(new Scanner("ref:one.md\nref:two.md\n/new\n/switch 1\n/back\n/done\n"), "--explore"));
        verify(reader)
                .read(first);
        verify(reader)
                .read(second);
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
        assertEquals("", cli.diagnostics());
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
        assertEquals("Technical failure: Could not read terminal input." + System.lineSeparator(), cli.diagnostics());
        verifyNoInteractions(search, reader);
    }

    private NoteReference stubChangedNote() throws NoteAccessFailure
    {
        var reference = new NoteReference("one.md");
        var original = new RecapReader.RecapNote("One", "one.md", Optional.of("Before"));
        var changed = new RecapReader.RecapNote("One", "one.md", Optional.of("After"));
        when(reader.read(reference))
                .thenReturn(Optional.of(original))
                .thenReturn(Optional.of(changed));
        return reference;
    }

    private int run(Scanner input, String... args)
    {
        return cli.run(new RecapWorkflow(search, reader), input, args);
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
