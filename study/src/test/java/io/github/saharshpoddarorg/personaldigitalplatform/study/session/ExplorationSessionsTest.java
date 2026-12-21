package io.github.saharshpoddarorg.personaldigitalplatform.study.session;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.NoteReference;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.note.RecapNote;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.note.RevisionQuestion;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.request.SearchNotes;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.request.SelectNote;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.result.NoteFound;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.result.SearchResults;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.NoteView;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.QuestionView;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.SearchView;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.SessionOutcome;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.RevisionResult;
import io.github.saharshpoddarorg.personaldigitalplatform.workflow.ExecutionMode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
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
    @ValueSource(ints = {0, 2, 3})
    void invalidOutcomeLeavesAllSessionsOpen(int invalidNumber)
    {
        var sessions = new ExplorationSessions();
        sessions.startNewSession();
        var outcomes = new LinkedHashMap<Integer, SessionOutcome>();
        outcomes.put(1, SessionOutcome.COMPLETED);
        outcomes.put(invalidNumber, SessionOutcome.ABANDONED);

        assertThrows(IllegalArgumentException.class, () -> sessions.restoreOutcomes(outcomes));

        assertTrue(sessions.outcomes().isEmpty());
        assertTrue(sessions.switchTo(1));
        sessions.startNewSession();
        assertTrue(sessions.closedOutcome(3).isEmpty());
    }

    @Test
    void restoringOutcomesClosesOnlyTheSelectedInactiveSession()
    {
        var sessions = new ExplorationSessions();
        sessions.startNewSession();
        sessions.restoreOutcomes(Map.of(1, SessionOutcome.COMPLETED));

        assertEquals(Optional.of(SessionOutcome.COMPLETED), sessions.closedOutcome(1));
        assertFalse(sessions.switchTo(1));
        assertEquals(2, sessions.activeNumber());
    }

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
        var view = new NoteView(new SelectNote(new NoteReference("one")), new NoteFound(note), List.of());
        session.visit(view);
        assertThrows(IllegalArgumentException.class, () -> session.startDraft(invalid));
        assertTrue(session.draft()
                .isEmpty());
        session.startDraft("  keep  ");
        assertEquals("  keep  ", session.draft()
                .orElseThrow()
                .text());
    }

    @ParameterizedTest
    @EnumSource(SessionOutcome.class)
    void closingRecordsTheOutcomeAndStartsAFreshSession(SessionOutcome outcome)
    {
        var sessions = new ExplorationSessions();
        sessions.active().setObjectiveLabel("First objective");

        sessions.closeActiveSession(outcome);

        assertEquals(Optional.of(outcome), sessions.closedOutcome(1));
        assertFalse(sessions.switchTo(1));
        assertEquals(2, sessions.activeNumber());
        assertTrue(sessions.active().objectiveLabel().isEmpty());
    }

    @Test
    void answeringUpdatesTheCurrentViewWithoutChangingTheEarlierSnapshot()
    {
        var session = new ExplorationSessions()
                .active();
        var request = new SelectNote(new NoteReference("one"));
        var note = new RecapNote("One", "sample", Optional.empty());
        session.visit(new NoteView(request, new NoteFound(note), List.of(new RevisionQuestion("Q", "A"))));

        var revision = session.revision();
        assertEquals(RevisionResult.UPDATED, revision.start(ExecutionMode.NON_AI));
        var question = assertInstanceOf(QuestionView.class, session.currentView()
                .orElseThrow());
        revision.answer("My answer");
        var comparison = assertInstanceOf(QuestionView.class, session.currentView()
                .orElseThrow());
        assertTrue(question.visibleGuidance()
                .isEmpty());
        assertEquals(Optional.of("A"), comparison.visibleGuidance());
        assertEquals(RevisionResult.FINISHED, revision.next());
        assertInstanceOf(NoteView.class, session.currentView()
                .orElseThrow());
    }

    @Test
    void invalidSwitchKeepsTheNewSessionAndValidSwitchRestoresTheFirst()
    {
        var sessions = new ExplorationSessions();
        var first = sessions.active();
        first.navigation()
                .visit(new SearchView(new SearchNotes("example"), new SearchResults(List.of())));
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

    @Test
    void fullCollectionProtectsTheActiveSlotEvenForDirectCallers()
    {
        assertThrows(IllegalArgumentException.class, () -> new ExplorationSessions(0));
        var sessions = new ExplorationSessions(1);
        var active = sessions.active();
        assertThrows(IllegalStateException.class, sessions::startNewSession);
        assertThrows(IllegalStateException.class, () -> sessions.closeActiveSession(SessionOutcome.COMPLETED));
        assertSame(active, sessions.active());
        assertTrue(sessions.outcomes().isEmpty());
    }
}
