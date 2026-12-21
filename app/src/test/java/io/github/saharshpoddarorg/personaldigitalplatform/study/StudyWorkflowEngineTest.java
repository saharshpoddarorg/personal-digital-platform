package io.github.saharshpoddarorg.personaldigitalplatform.study;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.NoteReference;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.request.SelectNote;
import io.github.saharshpoddarorg.personaldigitalplatform.storage.markdown.MarkdownNoteRepository;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.AnswerQuestion;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.EditEnhancement;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.LookupActivity;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.NavigationActivity;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.OpenEnhancement;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.ResumeRevision;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.ReviewDecision;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.ReviewEnhancement;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.RevisionActivity;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.SessionActivity;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.StudyActivity;
import io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.StudyCheckpoints;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.NoteView;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.QuestionView;
import io.github.saharshpoddarorg.personaldigitalplatform.study.session.ExplorationSessions;
import io.github.saharshpoddarorg.personaldigitalplatform.study.source.StudySource;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.FocusTransition;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.RefreshTransition;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.RefreshResult;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.RejectedActivity;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.RevisionResult;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.RevisionTransition;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.StudyTransition;
import io.github.saharshpoddarorg.personaldigitalplatform.workflow.ExecutionMode;
import io.github.saharshpoddarorg.personaldigitalplatform.workflow.WorkflowEngine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.fail;

class StudyWorkflowEngineTest
{
    @TempDir
    Path directory;
    private final AtomicBoolean allowed = new AtomicBoolean(true);
    private final ExplorationSessions sessions = new ExplorationSessions();
    private StudySource source;
    private RecapWorkflow workflow;
    private WorkflowEngine<StudyActivity, StudyTransition> engine;

    @BeforeEach
    void setup() throws IOException
    {
        var notes = new MarkdownNoteRepository(directory);
        Files.writeString(directory.resolve("a.md"), """
                # Alpha
                ## Recap
                Summary
                ## Question 1
                Why?
                ## Answer 1
                Because
                """);
        Files.writeString(directory.resolve("b.md"), "# Beta");
        workflow = new RecapWorkflow(notes, notes);
        source = new StudySource(workflow, allowed::get);
        engine = new StudyWorkflowEngine(source, ExecutionMode.NON_AI, sessions);
    }

    private LookupActivity select(String name)
    {
        return new LookupActivity(new SelectNote(new NoteReference(name)));
    }

    @Test
    void onlyActualVisitsConsumeCapacityAndRejectedPreviewsLeaveNoDraft() throws Exception
    {
        var bounded = new ExplorationSessions(2, 1);
        var limited = new StudyWorkflowEngine(source, ExecutionMode.NON_AI, bounded);
        var lookup = select("a.md");
        limited.execute(lookup);
        var initial = bounded.active().currentView();
        var unchanged = assertInstanceOf(RefreshTransition.class, limited.execute(SessionActivity.REFRESH));
        assertEquals(RefreshResult.UNCHANGED, unchanged.result());
        assertEquals(RejectedActivity.VISIT_LIMIT, limited.execute(RevisionActivity.START));
        assertEquals(RejectedActivity.VISIT_LIMIT, limited.execute(new OpenEnhancement(Optional.of("Idea"))));
        assertEquals(Optional.empty(), bounded.active().draft());
        Files.writeString(directory.resolve("a.md"), "# Changed");
        assertEquals(RejectedActivity.VISIT_LIMIT, limited.execute(SessionActivity.REFRESH));
        assertEquals(initial, bounded.active().currentView());
        limited.execute(NavigationActivity.BACK);
        assertEquals(RejectedActivity.VISIT_LIMIT, limited.execute(lookup));
        limited.execute(SessionActivity.RESTART);
        limited.execute(lookup);
        assertEquals(1, bounded.active().history().size());
        assertEquals(RejectedActivity.VISIT_LIMIT, limited.execute(lookup));
    }

    @Test
    void fullRevisionCanContinueAndFullPreviewCanBeEditedWithoutNewVisits() throws Exception
    {
        var bounded = new ExplorationSessions(2, 2);
        var limited = new StudyWorkflowEngine(source, ExecutionMode.NON_AI, bounded);
        limited.execute(select("a.md"));
        limited.execute(RevisionActivity.START);
        var question = bounded.active().currentView();
        assertEquals(RejectedActivity.VISIT_LIMIT, limited.execute(RevisionActivity.REVISIT_NOTE));
        assertEquals(question, bounded.active().currentView());
        assertInstanceOf(RevisionTransition.class, limited.execute(new AnswerQuestion("Still here")));

        limited.execute(NavigationActivity.NEW_SESSION);
        limited.execute(select("a.md"));
        limited.execute(new OpenEnhancement(Optional.of("Original")));
        assertInstanceOf(FocusTransition.class, limited.execute(new OpenEnhancement(Optional.empty())));
        limited.execute(new EditEnhancement("Edited"));
        assertEquals(RejectedActivity.VISIT_LIMIT, limited.execute(RevisionActivity.REVISIT_NOTE));
        limited.execute(NavigationActivity.BACK);
        assertEquals(RejectedActivity.VISIT_LIMIT, limited.execute(new OpenEnhancement(Optional.empty())));
        assertEquals("Edited", bounded.active().draft().orElseThrow().text());
    }

    @Test
    void verifiedRestoreAndActivityReturnPreserveComparisonWithoutReplayingInput() throws Exception
    {
        engine.execute(select("a.md"));
        engine.execute(RevisionActivity.START);
        var comparison = assertInstanceOf(RevisionTransition.class,
                engine.execute(new AnswerQuestion("My answer")));
        var question = assertInstanceOf(QuestionView.class, comparison.view().orElseThrow());
        assertEquals("My answer", question.response().orElseThrow());
        assertEquals("Because", question.visibleGuidance().orElseThrow());
        engine.execute(select("b.md"));
        var history = sessions.active().history();
        engine.execute(NavigationActivity.NEW_SESSION);
        var store = new StudyCheckpoints(directory.resolve("saves"), directory);
        store.pause("example", source, sessions);
        var restored = store.restore("example", source);
        var resumed = new StudyWorkflowEngine(source, ExecutionMode.NON_AI, restored);
        var focus = assertInstanceOf(FocusTransition.class,
                resumed.execute(new ResumeRevision(1)));
        assertEquals(comparison.view(), focus.view());
        assertEquals(history, restored.active().history());
        var finished = assertInstanceOf(RevisionTransition.class,
                resumed.execute(RevisionActivity.NEXT));
        assertEquals(RevisionResult.FINISHED, finished.result());
        assertInstanceOf(NoteView.class, finished.view().orElseThrow());
        assertEquals("My answer", question.response().orElseThrow());
    }

    @Test
    void revokedSourceBlocksBothCachedNavigationAndAnswers() throws Exception
    {
        engine.execute(select("a.md"));
        engine.execute(RevisionActivity.START);
        var before = sessions.active().currentView();
        allowed.set(false);
        assertThrows(NoteAccessFailure.class, () -> engine.execute(
                new ReviewEnhancement(ReviewDecision.APPLY, "id")));
        assertThrows(NoteAccessFailure.class, () -> engine.execute(new AnswerQuestion("Blocked")));
        assertThrows(NoteAccessFailure.class, () -> engine.execute(NavigationActivity.BACK));
        assertThrows(NoteAccessFailure.class, () -> engine.execute(NavigationActivity.NEW_SESSION));
        assertEquals(before, sessions.active().currentView());
        assertEquals(1, sessions.count());
    }

    @ParameterizedTest
    @EnumSource(value = ExecutionMode.class, names = {"BOUNDED_AI", "AGENT_LED"})
    void unsupportedModesRejectBeforeAccessOrMutation(ExecutionMode mode) throws Exception
    {
        var guarded = new StudySource(workflow, () -> fail("Unexpected source access"));
        var unavailable = new StudyWorkflowEngine(guarded, mode, sessions);
        for (StudyActivity request : new StudyActivity[] {select("a.md"), NavigationActivity.NEW_SESSION,
                RevisionActivity.START, new ResumeRevision(1),
                new OpenEnhancement(Optional.of("Idea")), new EditEnhancement("Edit"),
                new ReviewEnhancement(ReviewDecision.REVIEW, ""),
                new ReviewEnhancement(ReviewDecision.APPROVE, "id"),
                new ReviewEnhancement(ReviewDecision.REJECT, "id"),
                new ReviewEnhancement(ReviewDecision.APPLY, "id")}) {
            assertEquals(RejectedActivity.MODE_UNAVAILABLE, unavailable.execute(request));
        }
        assertEquals(1, sessions.count());
        assertEquals(0, sessions.active().history().size());
    }
}
