package io.github.saharshpoddarorg.personaldigitalplatform.study;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteReference;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapReader.RecapNote;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.ExecutionMode;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.NoteFound;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.SearchNotes;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.SearchResults;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.SelectNote;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RevisionQuestion;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExplorationSessionsTest
{

    @ParameterizedTest
    @ValueSource(strings = {"", "  ", "\t\u2003"})
    void rejectsBlankObjectivesWithoutReplacingExistingText(String invalid)
    {
        var session = new ExplorationSessions()
                .active();
        session.setObjectiveLabel("  keep  ");
        assertThrows(IllegalArgumentException.class, () -> session.setObjectiveLabel(invalid));
        assertEquals(Optional.of("  keep  "), session.objectiveLabel());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "  ", "\t\u2003"})
    void rejectsBlankDraftsBeforeTheyEnterTheSession(String invalid)
    {
        var session = new ExplorationSessions()
                .active();
        var note = new RecapNote("One", "sample", Optional.empty());
        var view = new RecapView.Note(new SelectNote(new NoteReference("one")), new NoteFound(note), List.of());
        session.visit(view);
        assertThrows(IllegalArgumentException.class, () -> session.startDraft(invalid));
        assertTrue(session.draft()
                .isEmpty());
        session.startDraft("  keep  ");
        assertEquals("  keep  ", session.draft()
                .orElseThrow()
                .text());
    }

    @Test
    void missingClosureOutcomeCannotDiscardLiveWork()
    {
        var sessions = new ExplorationSessions();
        var original = sessions.active();
        original.setObjectiveLabel("Keep");
        assertThrows(NullPointerException.class, () -> sessions.closeActiveSession(null));
        assertSame(original, sessions.active());
        assertEquals(1, sessions.count());
        assertTrue(sessions.closedOutcome(1)
                .isEmpty());
    }

    @Test
    void rejectsADraftWithNoOrigin()
    {
        assertThrows(NullPointerException.class, () -> new ExplorationSession.Draft(null, "Text"));
    }

    @Test
    void answeringUpdatesTheCurrentViewWithoutChangingTheEarlierSnapshot()
    {
        var session = new ExplorationSessions()
                .active();
        var request = new SelectNote(new NoteReference("one"));
        var note = new RecapNote("One", "sample", Optional.empty());
        session.visit(new RecapView.Note(request, new NoteFound(note), List.of(new RevisionQuestion("Q", "A"))));

        var revision = session.revision();
        assertEquals(SessionRevision.Result.UPDATED, revision.start(ExecutionMode.NON_AI));
        var question = assertInstanceOf(StudyView.Question.class, session.currentView()
                .orElseThrow());
        revision.answer("My answer");
        var comparison = assertInstanceOf(StudyView.Question.class, session.currentView()
                .orElseThrow());
        assertTrue(question.visibleGuidance()
                .isEmpty());
        assertEquals(Optional.of("A"), comparison.visibleGuidance());
        assertEquals(SessionRevision.Result.FINISHED, revision.next());
        assertInstanceOf(RecapView.Note.class, session.currentView()
                .orElseThrow());
    }

    @Test
    void invalidSwitchKeepsTheNewSessionAndValidSwitchRestoresTheFirst()
    {
        var sessions = new ExplorationSessions();
        var first = sessions.active();
        first.navigation()
                .visit(new RecapView.Search(new SearchNotes("example"), new SearchResults(List.of())));
        sessions.startNewSession();
        var second = sessions.active();

        assertFalse(sessions.switchTo(3));
        assertSame(second, sessions.active());
        assertTrue(second.navigation()
                .history()
                .isEmpty());
        assertTrue(sessions.switchTo(1));
        assertSame(first, sessions.active());
        assertTrue(first.navigation()
                .current()
                .isPresent());
    }
}
