package io.github.saharshpoddarorg.personaldigitalplatform.recap;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteReference;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteSearch;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.ExecutionMode;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

class RecapWorkflowTest
{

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
