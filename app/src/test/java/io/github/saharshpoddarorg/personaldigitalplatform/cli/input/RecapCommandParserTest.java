package io.github.saharshpoddarorg.personaldigitalplatform.cli.input;

import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.EditEnhancementCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.LookupCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.PauseCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.RecapCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.RecoverSessionCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.RestoreStudyCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.ResumeRevisionCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.ReviewEnhancementCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.RevisionAction;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.StartDraftCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.SwitchSessionCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.output.RecapResultFormatter;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.NoteReference;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteMatch;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.request.SearchNotes;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.request.SelectNote;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.result.SearchResults;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.ReviewDecision;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.ReviewEnhancement;
import io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.RecoveryMode;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.SearchView;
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
    @ValueSource(strings = {"/refresh", "/draft example", "/switch 1", "/back now"})
    void quickLookupTreatsCommandsAsTopicText(String line) throws InvalidInput
    {
        assertEquals(new LookupCommand(new SearchNotes(line)),
                RecapCommandParser.parse(line, matches, false));
    }

    @Test
    void selectionAcceptsAnExplicitPlusSign() throws InvalidInput
    {
        var expected = new SelectNote(matches.getFirst()
                .reference());
        assertEquals(new LookupCommand(expected),
                RecapCommandParser.parse("+1", matches, true));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/switch +1", "/switch ١", "/resume abc", "/resume -1", "/resume 1 extra"})
    void sessionNumbersRequireUnsignedAsciiDigits(String line)
    {
        var error = assertThrows(InvalidInput.class,
                () -> RecapCommandParser.parse(line, matches, true));
        assertEquals(InputProblem.INVALID_SESSION, error.problem());
    }

    @Test
    void switchAcceptsWhitespaceAndLeadingZeros() throws InvalidInput
    {
        assertEquals(new SwitchSessionCommand(1),
                RecapCommandParser.parse("  /switch\t 001  ", matches, true));
    }

    @Test
    void optionalTextArgumentsAndMissingRequiredTextUseTypedErrors() throws InvalidInput
    {
        assertEquals(new PauseCommand("morning"),
                RecapCommandParser.parse("/pause morning", matches, true));
        assertEquals(new RestoreStudyCommand(""),
                RecapCommandParser.parse("/restore", matches, true));
        assertEquals(new EditEnhancementCommand("two  words"),
                RecapCommandParser.parse("/edit two  words", matches, true));

        var missingEdit = assertThrows(InvalidInput.class,
                () -> RecapCommandParser.parse("/edit", matches, true));
        assertEquals(InputProblem.MISSING_EDIT, missingEdit.problem());
        var missingAnswer = assertThrows(InvalidInput.class,
                () -> RecapCommandParser.parse("/answer", matches, true));
        assertEquals(InputProblem.MISSING_ANSWER, missingAnswer.problem());
    }

    @Test
    void fixedRevisionCommandsRejectArguments() throws InvalidInput
    {
        assertEquals(RevisionAction.NEXT,
                RecapCommandParser.parse("/next", matches, true));

        var unexpected = assertThrows(InvalidInput.class,
                () -> RecapCommandParser.parse("/next now", matches, true));
        assertEquals(InputProblem.UNEXPECTED_ARGUMENT, unexpected.problem());
    }

    @ParameterizedTest
    @ValueSource(strings = {"/complete now", "/abandon later"})
    void closeSessionRejectsUnexpectedArguments(String line)
    {
        var error = assertThrows(InvalidInput.class,
                () -> RecapCommandParser.parse(line, matches, true));
        assertEquals(InputProblem.UNEXPECTED_ARGUMENT, error.problem());
    }

    @ParameterizedTest
    @ValueSource(strings = {"/review extra", "/approve", "/reject", "/apply"})
    void reviewCommandsRequireTheirSpecificShape(String line)
    {
        var error = assertThrows(InvalidInput.class,
                () -> RecapCommandParser.parse(line, matches, true));
        assertEquals(InputProblem.INVALID_REVIEW, error.problem());
    }

    @ParameterizedTest
    @ValueSource(strings = {"/resume", "/resume 001"})
    void resumeSupportsRevisionAndSessionRoutes(String line) throws InvalidInput
    {
        RecapCommand expected = line.equals("/resume")
                ? RevisionAction.RESUME
                : new ResumeRevisionCommand(1);
        assertEquals(expected, RecapCommandParser.parse(line, matches, true));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/recover", "/recover save ١", "/reopen save -1", "/outer save +1 without-draft"})
    void malformedRecoveryArgumentsAreCheckpointErrors(String line)
    {
        var error = assertThrows(InvalidInput.class, () -> RecapCommandParser.parse(line, matches, true));
        assertEquals(InputProblem.INVALID_CHECKPOINT, error.problem());
    }

    @Test
    void recoverySeparatesSessionNumberOverflowFromSessionAvailability() throws InvalidInput
    {
        assertEquals(new RecoverSessionCommand("save", Integer.MAX_VALUE, RecoveryMode.EXACT),
                RecapCommandParser.parse("/recover save 2147483647", matches, true));

        var overflow = assertThrows(InvalidInput.class,
                () -> RecapCommandParser.parse("/recover save 2147483648", matches, true));
        assertEquals(InputProblem.INVALID_SESSION, overflow.problem());
    }

    @Test
    void overflowingChoiceIsASelectionErrorOnlyWhenChoicesAreDisplayed() throws InvalidInput
    {
        String line = "2147483648";
        var error = assertThrows(InvalidInput.class, () -> RecapCommandParser.parse(line, matches, true));
        assertEquals(InputProblem.INVALID_NUMBER, error.problem());
        assertEquals(new LookupCommand(new SearchNotes(line)), RecapCommandParser.parse(line, List.of(), true));
    }

    @Test
    void reviewCommandsPreserveTheirDecisionIds() throws InvalidInput
    {
        assertEquals(new ReviewEnhancementCommand(
                        new ReviewEnhancement(
                                ReviewDecision.REVIEW, "")),
                RecapCommandParser.parse("/review", matches, true));
        assertEquals(new ReviewEnhancementCommand(
                        new ReviewEnhancement(
                                ReviewDecision.APPROVE, "A-1")),
                RecapCommandParser.parse("/approve A-1", matches, true));
    }

    @Test
    void explorationPreservesBothEndsOfAReference() throws InvalidInput
    {
        var expected = new SelectNote(new NoteReference(" note.md "));
        assertEquals(new LookupCommand(expected),
                RecapCommandParser.parse("  ref: note.md ", matches, true));
    }

    @Test
    void copiedReferencePreservesLeadingSpace() throws InvalidInput
    {
        String row = displayedChoices()
                .getFirst();
        assertTrue(row.endsWith("ref: note.md"), row);
        String reference = row.substring(row.indexOf("ref:"));
        assertEquals(new LookupCommand(new SelectNote(matches.getFirst()
                .reference())),
                RecapCommandParser.parse(reference, matches, false));
    }

    @Test
    @ResourceLock(Resources.LOCALE)
    void displayedNumberIsSelectableUnderArabicLocale() throws InvalidInput
    {
        Locale previous = Locale.getDefault(Locale.Category.FORMAT);
        try {
            Locale.setDefault(Locale.Category.FORMAT, Locale.forLanguageTag("ar-EG"));
            String row = displayedChoices()
                    .getLast();
            assertTrue(row.startsWith("2. "), row);
            String number = row.substring(0, row.indexOf('.'));
            assertEquals(new LookupCommand(new SelectNote(matches.getLast()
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
        var error = assertThrows(InvalidInput.class,
                () -> RecapCommandParser.parse(command, matches, false));
        assertEquals(InputProblem.BLANK_REFERENCE, error.problem());
    }

    private List<String> displayedChoices()
    {
        var formatter = new RecapResultFormatter();
        var view = new SearchView(new SearchNotes("note"), new SearchResults(matches));
        return formatter.format(view)
                .lines()
                .toList();
    }

    @Test
    void onlyExactExplorationTokensAreReserved() throws InvalidInput
    {
        assertEquals(new LookupCommand(new SearchNotes("/backlog ideas")),
                RecapCommandParser.parse("/backlog ideas", matches, true));
        assertEquals(new StartDraftCommand("two  words"),
                RecapCommandParser.parse(" /draft\t two  words ", matches, true));
    }

    @Test
    void directCheckpointParsingRejectsAnEmptyCommand()
    {
        var parser = new CheckpointCommandParser(new String[0]);
        var failure = assertThrows(InvalidInput.class, parser::parse);
        assertEquals(InputProblem.INVALID_CHECKPOINT, failure.problem());
    }

    @ParameterizedTest
    @ValueSource(strings = {"+1", "-1", "١"})
    void directSessionParsingRequiresUnsignedAsciiDigits(String token)
    {
        var failure = assertThrows(InvalidInput.class, () -> CommandNumber.SESSION.parse(token));
        assertEquals(InputProblem.INVALID_SESSION, failure.problem());
    }
}
