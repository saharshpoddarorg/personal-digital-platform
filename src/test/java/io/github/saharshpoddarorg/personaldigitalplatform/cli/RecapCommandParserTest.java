package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteReference;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteSearch.NoteMatch;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.SearchNotes;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.SearchResults;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.SelectNote;
import io.github.saharshpoddarorg.personaldigitalplatform.study.RecapView;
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

class RecapCommandParserTest
{

    private final List<NoteMatch> matches = List.of(
            new NoteMatch(new NoteReference(" note.md"), "First", "one"),
            new NoteMatch(new NoteReference("note.md"), "Second", "two"));

    @ParameterizedTest
    @ValueSource(strings = {"/draft", "/draft example", "/discard-draft"})
    void draftCommandsStayOrdinaryTopicsInQuickLookup(String line) throws RecapCommandParser.InvalidInput
    {
        assertEquals(new RecapCommand.Lookup(new SearchNotes(line)),
                RecapCommandParser.parse(line, matches, false));
    }

    @Test
    void selectionAcceptsAnExplicitPlusSign() throws RecapCommandParser.InvalidInput
    {
        var expected = new SelectNote(matches.getFirst()
                .reference());
        assertEquals(new RecapCommand.Lookup(expected),
                RecapCommandParser.parse("+1", matches, true));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/switch +1", "/switch ١"})
    void sessionNumbersRequireUnsignedAsciiDigits(String line)
    {
        var error = assertThrows(RecapCommandParser.InvalidInput.class,
                () -> RecapCommandParser.parse(line, matches, true));
        assertEquals(RecapCommandParser.InputProblem.INVALID_SESSION, error.problem());
    }

    @Test
    void switchAcceptsWhitespaceAndLeadingZeros() throws RecapCommandParser.InvalidInput
    {
        assertEquals(new RecapCommand.SwitchSession(1),
                RecapCommandParser.parse("  /switch\t 001  ", matches, true));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/switch 1", "/refresh"})
    void quickLookupTreatsNavigationAsTopicText(String line) throws RecapCommandParser.InvalidInput
    {
        assertEquals(new RecapCommand.Lookup(new SearchNotes(line)),
                RecapCommandParser.parse(line, matches, false));
    }

    @Test
    void explorationPreservesBothEndsOfAReference() throws RecapCommandParser.InvalidInput
    {
        var expected = new SelectNote(new NoteReference(" note.md "));
        assertEquals(new RecapCommand.Lookup(expected),
                RecapCommandParser.parse("  ref: note.md ", matches, true));
    }

    @Test
    void copiedReferencePreservesLeadingSpace() throws RecapCommandParser.InvalidInput
    {
        String row = displayedChoices()
                .getFirst();
        assertTrue(row.endsWith("ref: note.md"), row);
        String reference = row.substring(row.indexOf("ref:"));
        assertEquals(new RecapCommand.Lookup(new SelectNote(matches.getFirst()
                .reference())),
                RecapCommandParser.parse(reference, matches, false));
    }

    @Test
    @ResourceLock(Resources.LOCALE)
    void displayedNumberIsSelectableUnderArabicLocale() throws RecapCommandParser.InvalidInput
    {
        Locale previous = Locale.getDefault(Locale.Category.FORMAT);
        try {
            Locale.setDefault(Locale.Category.FORMAT, Locale.forLanguageTag("ar-EG"));
            String row = displayedChoices()
                    .getLast();
            assertTrue(row.startsWith("2. "), row);
            String number = row.substring(0, row.indexOf('.'));
            assertEquals(new RecapCommand.Lookup(new SelectNote(matches.getLast()
                    .reference())),
                    RecapCommandParser.parse(number, matches, false));
        }
        finally {
            Locale.setDefault(Locale.Category.FORMAT, previous);
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"ref:", "ref: ", "ref:\t"})
    void rejectsBlankReferences(String command)
    {
        var error = assertThrows(RecapCommandParser.InvalidInput.class,
                () -> RecapCommandParser.parse(command, matches, false));
        assertEquals(RecapCommandParser.InputProblem.BLANK_REFERENCE, error.problem());
    }

    private List<String> displayedChoices()
    {
        var formatter = new RecapResultFormatter();
        var view = new RecapView.Search(new SearchNotes("note"), new SearchResults(matches));
        return formatter.format(view)
                .lines()
                .toList();
    }

    @ParameterizedTest
    @ValueSource(strings = {"/objective", "/objective Sample", "/restart", "/restart confirm", "/suggestions off"})
    void sessionManagementIsOrdinaryTopicTextInQuickLookup(String line) throws RecapCommandParser.InvalidInput
    {
        assertEquals(new RecapCommand.Lookup(new SearchNotes(line)), RecapCommandParser.parse(line, matches, false));
    }

    @Test
    void onlyExactExplorationTokensAreReserved() throws RecapCommandParser.InvalidInput
    {
        assertEquals(new RecapCommand.Lookup(new SearchNotes("/backlog ideas")),
                RecapCommandParser.parse("/backlog ideas", matches, true));
        assertEquals(new RecapCommand.Lookup(new SearchNotes("/back now")),
                RecapCommandParser.parse("/back now", matches, false));
        assertEquals(new RecapCommand.StartDraft("two  words"),
                RecapCommandParser.parse(" /draft\t two  words ", matches, true));
    }
}
