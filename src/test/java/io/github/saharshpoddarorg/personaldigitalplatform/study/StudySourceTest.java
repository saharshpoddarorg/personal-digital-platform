package io.github.saharshpoddarorg.personaldigitalplatform.study;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.ExecutionMode;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.SearchNotes;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class StudySourceTest
{

    @Test
    void deniedDirectLookupNeverCallsTheReader()
    {
        var workflow = new RecapWorkflow(topic -> fail("Unexpected search"), ref -> fail("Unexpected read"));
        var source = new StudySource(workflow, () -> false);

        var denial = assertThrows(NoteAccessFailure.class,
                () -> source.prepareForStudy(new SearchNotes("topic"), ExecutionMode.NON_AI));
        assertTrue(denial.isAccessDenied());
    }
}
