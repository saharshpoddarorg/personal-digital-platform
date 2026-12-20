package io.github.saharshpoddarorg.personaldigitalplatform.recap;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.NoteReference;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteMatch;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteSearch;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.note.RecapNote;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.note.RecapReader;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.note.RevisionQuestion;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.note.StudyNote;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.note.StudyReader;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.request.SearchNotes;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.request.SelectNote;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.result.NoteFound;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.result.NoteNotFound;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.result.SearchResults;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.result.StudyResult;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.result.UnsupportedMode;
import io.github.saharshpoddarorg.personaldigitalplatform.workflow.ExecutionMode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

class RecapWorkflowTest
{

    @Test
    void searchRejectsUnicodeWhitespace()
    {
        assertThrows(IllegalArgumentException.class, () -> new SearchNotes("\u2003"));
    }

    @Test
    void searchResultsCannotCarryRevisionQuestions()
    {
        var results = new SearchResults(List.of());
        var questions = List.of(new RevisionQuestion("Prompt", "Answer"));
        assertThrows(IllegalArgumentException.class, () -> new StudyResult(results, questions));
    }

    @Test
    void threeComponentRecordPatternsStillWorkWithAnEnrichedReader() throws NoteAccessFailure
    {
        var note = new RecapNote("Title", "Source", Optional.of("Summary"));
        var questions = List.of(new RevisionQuestion("Prompt", "Answer"));
        StudyReader reader = reference -> Optional.of(new StudyNote(note, questions));
        var workflow = new RecapWorkflow(topic -> List.of(), reader);
        var request = new SelectNote(new NoteReference("one.md"));

        var result = workflow.prepare(request, ExecutionMode.NON_AI);
        String title = switch (result) {
            case NoteFound(RecapNote(var name, _, _)) -> name;
            default -> throw new AssertionError(result);
        };
        assertEquals("Title", title);
        assertEquals(questions, workflow.prepareForStudy(request, ExecutionMode.NON_AI)
                .questions());
        assertEquals(note, reader.read(request.reference())
                .orElseThrow());
    }

    @Test
    void displayedMatchesAreAnImmutableSnapshotOfTheSearchResponse() throws NoteAccessFailure
    {
        var match = new NoteMatch(new NoteReference("one.md"), "One", "one.md");
        var response = new ArrayList<>(List.of(match));
        var workflow = new RecapWorkflow(topic -> response, reference -> Optional.empty());

        var result = workflow.prepare(new SearchNotes("one"), ExecutionMode.NON_AI);
        var snapshot = assertInstanceOf(SearchResults.class, result);
        response.clear();
        assertEquals(List.of(match), snapshot.matches());
        assertThrows(UnsupportedOperationException.class, () -> snapshot.matches()
                .clear());
    }

    @Test
    void aNoteWithoutARecapIsDistinctFromAMissingReference() throws NoteAccessFailure
    {
        var known = new NoteReference("one.md");
        var missing = new NoteReference("missing.md");
        var note = new RecapNote("One", "one.md", Optional.empty());
        var workflow = new RecapWorkflow(topic -> List.of(),
                reference -> known.equals(reference) ? Optional.of(note) : Optional.empty());

        assertEquals(new NoteFound(note),
                workflow.prepare(new SelectNote(known), ExecutionMode.NON_AI));
        assertEquals(new NoteNotFound(missing),
                workflow.prepare(new SelectNote(missing), ExecutionMode.NON_AI));
    }

    @ParameterizedTest
    @EnumSource(value = ExecutionMode.class, names = {"BOUNDED_AI", "AGENT_LED"})
    void unavailableModeCannotFallBackToSearchOrRead(ExecutionMode mode) throws NoteAccessFailure
    {
        var search = mock(NoteSearch.class);
        var reader = mock(RecapReader.class);
        var workflow = new RecapWorkflow(search, reader);

        assertEquals(Set.of(ExecutionMode.NON_AI), workflow.availableModes());
        assertFalse(workflow.supports(mode));
        var unsupported = new UnsupportedMode(mode);
        assertEquals(unsupported, workflow.prepare(new SearchNotes("strategy"), mode));
        var selection = new SelectNote(new NoteReference("strategy.md"));
        assertEquals(unsupported, workflow.prepare(selection, mode));
        verifyNoInteractions(search, reader);
    }
}
