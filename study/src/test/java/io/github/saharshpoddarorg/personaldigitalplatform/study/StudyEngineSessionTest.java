package io.github.saharshpoddarorg.personaldigitalplatform.study;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.NoteReference;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.note.RecapNote;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.request.SelectNote;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.CloseSession;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.LookupActivity;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.NavigationActivity;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.OpenEnhancement;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.SessionActivity;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.SetObjective;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.StartDraft;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.StudyActivity;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.SwitchSession;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.SessionOutcome;
import io.github.saharshpoddarorg.personaldigitalplatform.study.session.ExplorationSessions;
import io.github.saharshpoddarorg.personaldigitalplatform.study.source.StudySource;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.DraftDiscarded;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.DraftStarted;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.ObjectiveChanged;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.RefreshResult;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.RefreshTransition;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.RejectedActivity;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.SessionClosed;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.SessionRestarted;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.UnavailableSession;
import io.github.saharshpoddarorg.personaldigitalplatform.workflow.ExecutionMode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StudyEngineSessionTest
{

    private final ExplorationSessions sessions = new ExplorationSessions();
    private Optional<RecapNote> note = Optional.of(new RecapNote("Alpha", "a.md", Optional.empty()));
    private final RecapWorkflow workflow = new RecapWorkflow(topic -> List.of(), reference -> note);
    private boolean allowed = true;
    private final StudySource source = new StudySource(workflow, () -> allowed);
    private final StudyWorkflowEngine engine = new StudyWorkflowEngine(source, ExecutionMode.NON_AI, sessions);
    private final LookupActivity lookup = new LookupActivity(new SelectNote(new NoteReference("a.md")));

    @Test
    void restartRetainsOnlyTheObjectiveAndLeavesOtherSessionsAlone() throws NoteAccessFailure
    {
        var sibling = sessions.active();
        engine.execute(NavigationActivity.NEW_SESSION);
        assertEquals(new ObjectiveChanged("Learn"), engine.execute(new SetObjective("Learn")));
        engine.execute(lookup);
        engine.execute(new StartDraft("Temporary"));

        assertEquals(new SessionRestarted(2, Optional.of("Learn")), engine.execute(SessionActivity.RESTART));

        assertEquals(2, sessions.count());
        assertEquals(2, sessions.activeNumber());
        assertEquals(Optional.of("Learn"), sessions.active().objectiveLabel());
        assertTrue(sessions.active().draft().isEmpty());
        assertTrue(sessions.active().history().isEmpty());
        assertTrue(sessions.active().currentView().isEmpty());
        assertSame(sibling, sessions.allSessions().getFirst());
    }

    @ParameterizedTest
    @EnumSource(SessionOutcome.class)
    void closingAnEarlierSessionAppendsANewOne(SessionOutcome outcome) throws NoteAccessFailure
    {
        engine.execute(NavigationActivity.NEW_SESSION);
        engine.execute(new SetObjective("Keep"));
        var sibling = sessions.active();
        engine.execute(new SwitchSession(1));

        assertEquals(new SessionClosed(1, outcome, 3), engine.execute(new CloseSession(outcome)));

        assertEquals(3, sessions.activeNumber());
        assertTrue(sessions.active().objectiveLabel().isEmpty());
        assertEquals(Optional.of(outcome), sessions.closedOutcome(1));
        assertEquals(new UnavailableSession(1), engine.execute(new SwitchSession(1)));
        engine.execute(new SwitchSession(2));
        assertSame(sibling, sessions.active());
        assertEquals(Optional.of("Keep"), sibling.objectiveLabel());
    }

    @Test
    void draftChangesReportRejectionsAndReturnOnlyFromAPreview() throws NoteAccessFailure
    {
        var start = new StartDraft("My answer");
        assertEquals(RejectedActivity.NOTE_REQUIRED, engine.execute(start));
        engine.execute(lookup);
        var note = sessions.active().currentView();
        var started = assertInstanceOf(DraftStarted.class, engine.execute(start));
        assertEquals("My answer", started.draft().text());
        assertEquals(RejectedActivity.DRAFT_EXISTS, engine.execute(new StartDraft("Other")));
        assertEquals(new DraftDiscarded(Optional.empty()), engine.execute(SessionActivity.DISCARD_DRAFT));
        assertEquals(RejectedActivity.DRAFT_REQUIRED, engine.execute(SessionActivity.DISCARD_DRAFT));

        engine.execute(new OpenEnhancement(Optional.of("Preview")));
        assertEquals(new DraftDiscarded(note), engine.execute(SessionActivity.DISCARD_DRAFT));
        assertTrue(sessions.active().draft().isEmpty());
        assertEquals(note, sessions.active().currentView());
    }

    @Test
    void refreshReturnsOnlyChangedViewsAndKeepsTheLastViewWhenMissing() throws NoteAccessFailure
    {
        var refresh = SessionActivity.REFRESH;
        assertEquals(new RefreshTransition(RefreshResult.NOTHING_TO_REFRESH, Optional.empty()), engine.execute(refresh));
        engine.execute(lookup);
        assertEquals(new RefreshTransition(RefreshResult.UNCHANGED, Optional.empty()), engine.execute(refresh));

        note = Optional.of(new RecapNote("Updated", "a.md", Optional.empty()));
        var changed = assertInstanceOf(RefreshTransition.class, engine.execute(refresh));
        assertEquals(RefreshResult.UPDATED, changed.result());
        assertTrue(changed.updatedView().isPresent());
        assertEquals(sessions.active().currentView(), changed.updatedView());
        note = Optional.empty();
        assertEquals(new RefreshTransition(RefreshResult.MISSING, Optional.empty()), engine.execute(refresh));
        assertEquals(changed.updatedView(), sessions.active().currentView());
        assertEquals(2, sessions.active().history().size());
    }

    @Test
    void sessionChangesRequireAccessAndAnAvailableMode() throws NoteAccessFailure
    {
        engine.execute(lookup);
        engine.execute(new StartDraft("Preserve"));
        var original = sessions.active();
        var draft = original.draft();
        var view = original.currentView();
        allowed = false;
        var unavailable = new StudyWorkflowEngine(source, ExecutionMode.AGENT_LED, sessions);
        var changes = List.<StudyActivity>of(
                SessionActivity.RESTART, new CloseSession(SessionOutcome.COMPLETED), new SetObjective("Denied"),
                new StartDraft("Denied"), SessionActivity.DISCARD_DRAFT, SessionActivity.REFRESH);
        for (var change : changes) {
            assertThrows(NoteAccessFailure.class, () -> engine.execute(change));
            assertEquals(RejectedActivity.MODE_UNAVAILABLE, unavailable.execute(change));
        }
        assertSame(original, sessions.active());
        assertEquals(draft, original.draft());
        assertEquals(view, original.currentView());
        assertTrue(original.objectiveLabel().isEmpty());
        assertTrue(sessions.outcomes().isEmpty());
    }
}
