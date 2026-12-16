package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteReference;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteSearch.NoteMatch;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.SearchNotes;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.SearchResults;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.SelectNote;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.api.parallel.Resources;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RecapSelectionTest
{

    private final List<NoteMatch> matches = List.of(
            new NoteMatch(new NoteReference(" note.md"), "First", "one"),
            new NoteMatch(new NoteReference("note.md"), "Second", "two"));

    @ParameterizedTest
    @ValueSource(strings = {"/draft", "/draft example", "/discard-draft"})
    void draftCommandsStayOrdinaryTopicsInQuickLookup(String line) throws RecapCommandSyntax.InvalidInput
    {
        assertEquals(new RecapCommandSyntax.Submit(new SearchNotes(line)),
                RecapCommandSyntax.parseCommand(line, matches, false));
    }

    @Test
    void selectionAcceptsAnExplicitPlusSign() throws RecapCommandSyntax.InvalidInput
    {
        var expected = new SelectNote(matches.getFirst().reference());
        assertEquals(new RecapCommandSyntax.Submit(expected),
                RecapCommandSyntax.parseCommand("+1", matches, true));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/switch +1", "/switch ١"})
    void sessionNumbersRequireUnsignedAsciiDigits(String line)
    {
        var error = assertThrows(RecapCommandSyntax.InvalidInput.class,
                () -> RecapCommandSyntax.parseCommand(line, matches, true));
        assertEquals(RecapCommandSyntax.InputProblem.INVALID_SESSION, error.problem());
    }

    @Test
    void switchAcceptsWhitespaceAndLeadingZeros() throws RecapCommandSyntax.InvalidInput
    {
        assertEquals(new RecapCommandSyntax.SwitchSession(1),
                RecapCommandSyntax.parseCommand("  /switch\t 001  ", matches, true));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/switch 1", "/refresh"})
    void quickLookupTreatsNavigationAsTopicText(String line) throws RecapCommandSyntax.InvalidInput
    {
        assertEquals(new RecapCommandSyntax.Submit(new SearchNotes(line)),
                RecapCommandSyntax.parseCommand(line, matches, false));
    }

    @Test
    void explorationPreservesBothEndsOfAReference() throws RecapCommandSyntax.InvalidInput
    {
        var expected = new SelectNote(new NoteReference(" note.md "));
        assertEquals(new RecapCommandSyntax.Submit(expected),
                RecapCommandSyntax.parseCommand("  ref: note.md ", matches, true));
    }

    @Test
    void copiedReferencePreservesLeadingSpace() throws RecapCommandSyntax.InvalidInput
    {
        String row = displayedChoices().getFirst();
        assertTrue(row.endsWith("ref: note.md"), row);
        String reference = row.substring(row.indexOf("ref:"));
        assertEquals(new RecapCommandSyntax.Submit(new SelectNote(matches.getFirst().reference())),
                RecapCommandSyntax.parseCommand(reference, matches, false));
    }

    @Test
    @ResourceLock(Resources.LOCALE)
    void displayedNumberIsSelectableUnderArabicLocale() throws RecapCommandSyntax.InvalidInput
    {
        Locale previous = Locale.getDefault(Locale.Category.FORMAT);
        try {
            Locale.setDefault(Locale.Category.FORMAT, Locale.forLanguageTag("ar-EG"));
            String row = displayedChoices().getLast();
            assertTrue(row.startsWith("2. "), row);
            String number = row.substring(0, row.indexOf('.'));
            assertEquals(new RecapCommandSyntax.Submit(new SelectNote(matches.getLast().reference())),
                    RecapCommandSyntax.parseCommand(number, matches, false));
        }
        finally {
            Locale.setDefault(Locale.Category.FORMAT, previous);
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"ref:", "ref: ", "ref:\t"})
    void rejectsBlankReferences(String command)
    {
        var error = assertThrows(RecapCommandSyntax.InvalidInput.class,
                () -> RecapCommandSyntax.parseCommand(command, matches, false));
        assertEquals(RecapCommandSyntax.InputProblem.BLANK_REFERENCE, error.problem());
    }

    private List<String> displayedChoices()
    {
        var formatter = new RecapResultFormatter();
        var view = new RecapView.Search(new SearchNotes("note"), new SearchResults(matches));
        return formatter.format(view).lines().toList();
    }
}
