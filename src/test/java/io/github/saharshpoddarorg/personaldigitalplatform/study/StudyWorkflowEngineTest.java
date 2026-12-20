package io.github.saharshpoddarorg.personaldigitalplatform.study;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteReference;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.ExecutionMode;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.SelectNote;
import io.github.saharshpoddarorg.personaldigitalplatform.storage.markdown.MarkdownNoteRepository;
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

    private StudyActivity.Lookup select(String name)
    {
        return new StudyActivity.Lookup(new SelectNote(new NoteReference(name)));
    }

    @Test
    void verifiedRestoreAndActivityReturnPreserveComparisonWithoutReplayingInput() throws Exception
    {
        engine.execute(select("a.md"));
        engine.execute(StudyActivity.Revision.START);
        var comparison = assertInstanceOf(StudyTransition.Revision.class,
                engine.execute(new StudyActivity.Answer("My answer")));
        var question = assertInstanceOf(StudyView.Question.class, comparison.view().orElseThrow());
        assertEquals("My answer", question.response().orElseThrow());
        assertEquals("Because", question.visibleGuidance().orElseThrow());
        engine.execute(select("b.md"));
        var history = sessions.active().history();
        engine.execute(StudyActivity.Navigation.NEW_SESSION);
        var store = new StudyCheckpoints(directory.resolve("saves"), directory);
        store.pause("example", source, sessions);
        var restored = store.restore("example", source);
        var resumed = new StudyWorkflowEngine(source, ExecutionMode.NON_AI, restored);
        var focus = assertInstanceOf(StudyTransition.Focus.class,
                resumed.execute(new StudyActivity.ResumeRevision(1)));
        assertEquals(comparison.view(), focus.view());
        assertEquals(history, restored.active().history());
        var finished = assertInstanceOf(StudyTransition.Revision.class,
                resumed.execute(StudyActivity.Revision.NEXT));
        assertEquals(SessionRevision.Result.FINISHED, finished.result());
        assertInstanceOf(RecapView.Note.class, finished.view().orElseThrow());
        assertEquals("My answer", question.response().orElseThrow());
    }

    @Test
    void revokedSourceBlocksBothCachedNavigationAndAnswers() throws Exception
    {
        engine.execute(select("a.md"));
        engine.execute(StudyActivity.Revision.START);
        var before = sessions.active().currentView();
        allowed.set(false);
        assertThrows(NoteAccessFailure.class, () -> engine.execute(
                new StudyActivity.ReviewEnhancement(StudyActivity.Decision.APPLY, "id")));
        assertThrows(NoteAccessFailure.class, () -> engine.execute(new StudyActivity.Answer("Blocked")));
        assertThrows(NoteAccessFailure.class, () -> engine.execute(StudyActivity.Navigation.BACK));
        assertThrows(NoteAccessFailure.class, () -> engine.execute(StudyActivity.Navigation.NEW_SESSION));
        assertEquals(before, sessions.active().currentView());
        assertEquals(1, sessions.count());
    }

    @ParameterizedTest
    @EnumSource(value = ExecutionMode.class, names = {"BOUNDED_AI", "AGENT_LED"})
    void unsupportedModesRejectBeforeAccessOrMutation(ExecutionMode mode) throws Exception
    {
        var guarded = new StudySource(workflow, () -> fail("Unexpected source access"));
        var unavailable = new StudyWorkflowEngine(guarded, mode, sessions);
        for (StudyActivity request : new StudyActivity[] {select("a.md"), StudyActivity.Navigation.NEW_SESSION,
                StudyActivity.Revision.START, new StudyActivity.ResumeRevision(1),
                new StudyActivity.Enhance(Optional.of("Idea")), new StudyActivity.EditEnhancement("Edit"),
                new StudyActivity.ReviewEnhancement(StudyActivity.Decision.REVIEW, ""),
                new StudyActivity.ReviewEnhancement(StudyActivity.Decision.APPROVE, "id"),
                new StudyActivity.ReviewEnhancement(StudyActivity.Decision.REJECT, "id"),
                new StudyActivity.ReviewEnhancement(StudyActivity.Decision.APPLY, "id")}) {
            assertEquals(StudyTransition.Rejected.MODE_UNAVAILABLE, unavailable.execute(request));
        }
        assertEquals(1, sessions.count());
        assertEquals(0, sessions.active().history().size());
    }
}
