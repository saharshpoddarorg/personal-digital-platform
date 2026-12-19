package io.github.saharshpoddarorg.personaldigitalplatform.recap;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteReference;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteSearch;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.ExecutionMode;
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
    void bothMissingAndBlankSearchTopicsAreInvalidArguments()
    {
        assertThrows(IllegalArgumentException.class, () -> new RecapWorkflow.SearchNotes(null));
        assertThrows(IllegalArgumentException.class, () -> new RecapWorkflow.SearchNotes("\u2003"));
    }

    @Test
    void nullRequestOrModeCannotReachTheSourceOrBecomeAnUnsupportedResult()
    {
        var search = mock(NoteSearch.class);
        var reader = mock(RecapReader.class);
        var workflow = new RecapWorkflow(search, reader);
        var request = new RecapWorkflow.SearchNotes("topic");

        assertThrows(NullPointerException.class, () -> workflow.prepare(request, null));
        assertThrows(NullPointerException.class, () -> workflow.prepare(null, ExecutionMode.BOUNDED_AI));
        verifyNoInteractions(search, reader);
    }

    @Test
    void recordsRejectNullValuesBeforeStoringThem()
    {
        assertThrows(NullPointerException.class, () -> new RecapWorkflow.SelectNote(null));
        assertThrows(NullPointerException.class, () -> new RecapWorkflow.StudyResult(null, List.of()));
    }

    @Test
    void threeComponentRecordPatternsStillWorkWithAnEnrichedReader() throws NoteAccessFailure
    {
        var note = new RecapReader.RecapNote("Title", "Source", Optional.of("Summary"));
        var questions = List.of(new RevisionQuestion("Prompt", "Answer"));
        StudyReader reader = reference -> Optional.of(new StudyReader.StudyNote(note, questions));
        var workflow = new RecapWorkflow(topic -> List.of(), reader);
        var request = new RecapWorkflow.SelectNote(new NoteReference("one.md"));

        var result = workflow.prepare(request, ExecutionMode.NON_AI);
        String title = switch (result) {
            case RecapWorkflow.NoteFound(RecapReader.RecapNote(var name, _, _)) -> name;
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
        var match = new NoteSearch.NoteMatch(new NoteReference("one.md"), "One", "one.md");
        var response = new ArrayList<>(List.of(match));
        var workflow = new RecapWorkflow(topic -> response, reference -> Optional.empty());

        var result = workflow.prepare(new RecapWorkflow.SearchNotes("one"), ExecutionMode.NON_AI);
        var snapshot = assertInstanceOf(RecapWorkflow.SearchResults.class, result);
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
        var note = new RecapReader.RecapNote("One", "one.md", Optional.empty());
        var workflow = new RecapWorkflow(topic -> List.of(),
                reference -> known.equals(reference) ? Optional.of(note) : Optional.empty());

        assertEquals(new RecapWorkflow.NoteFound(note),
                workflow.prepare(new RecapWorkflow.SelectNote(known), ExecutionMode.NON_AI));
        assertEquals(new RecapWorkflow.NoteNotFound(missing),
                workflow.prepare(new RecapWorkflow.SelectNote(missing), ExecutionMode.NON_AI));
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
        var unsupported = new RecapWorkflow.UnsupportedMode(mode);
        assertEquals(unsupported, workflow.prepare(new RecapWorkflow.SearchNotes("strategy"), mode));
        var selection = new RecapWorkflow.SelectNote(new NoteReference("strategy.md"));
        assertEquals(unsupported, workflow.prepare(selection, mode));
        verifyNoInteractions(search, reader);
    }
}
