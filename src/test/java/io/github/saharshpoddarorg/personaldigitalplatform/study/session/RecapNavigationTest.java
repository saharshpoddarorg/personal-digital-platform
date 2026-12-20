package io.github.saharshpoddarorg.personaldigitalplatform.study.session;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.NoteReference;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteMatch;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.note.RecapNote;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.request.SearchNotes;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.request.SelectNote;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.result.NoteFound;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.result.SearchResults;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.result.StudyResult;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.NoteView;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.RecapView;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.SearchView;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RecapNavigationTest
{

    private final NoteReference reference = new NoteReference("example.md");
    private final NoteMatch match = new NoteMatch(reference, "Example", "example.md");
    private final SearchView search = new SearchView(
            new SearchNotes("example"), new SearchResults(List.of(match)));
    private final NoteView note = new NoteView(new SelectNote(reference),
            new NoteFound(new RecapNote("Example", "example.md", Optional.empty())), List.of());

    @Test
    void backRestoresTheOriginalRequestAndChoicesWithoutRemovingVisits()
    {
        var navigation = new RecapNavigation();
        navigation.visit(search);
        navigation.visit(note);
        assertTrue(navigation.currentChoices()
                .isEmpty());

        var visits = navigation.history();
        assertEquals(Optional.of(search), navigation.back());
        assertEquals(List.of(match), navigation.currentChoices());
        assertTrue(navigation.back()
                .isEmpty());
        assertTrue(navigation.currentChoices()
                .isEmpty());
        assertEquals(2, visits.size());
        assertEquals(visits, navigation.history());
    }

    @Test
    void snapshotsRejectMismatchedRequestsAndResults()
    {
        assertThrows(IllegalArgumentException.class, () -> RecapView.of(search.request(), new StudyResult(note.result(), List.of())));
        assertThrows(IllegalArgumentException.class, () -> RecapView.of(note.request(), new StudyResult(search.result(), List.of())));
    }
}
