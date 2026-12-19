package io.github.saharshpoddarorg.personaldigitalplatform.revision;

import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.ExecutionMode;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RevisionQuestion;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GuidedRevisionTest
{

    private final RevisionQuestion question = new RevisionQuestion("Why?", "Compare the contract.");

    @ParameterizedTest
    @EnumSource(value = ExecutionMode.class, names = {"BOUNDED_AI", "AGENT_LED"})
    void unavailableModesCannotStartAnAuthoredFallback(ExecutionMode mode)
    {
        assertFalse(GuidedRevision.supports(mode));
        assertThrows(IllegalArgumentException.class, () -> new GuidedRevision(mode, List.of(question)));
    }

    @Test
    void rejectsMissingQuestionFieldsAndPreservesAuthoredSpacing()
    {
        assertThrows(IllegalArgumentException.class, () -> new RevisionQuestion(" ", "Answer"));
        assertThrows(IllegalArgumentException.class, () -> new RevisionQuestion("Prompt", "\u2003"));
        assertThrows(NullPointerException.class, () -> new RevisionQuestion("Prompt", null));
        assertEquals("  Why?  ", new RevisionQuestion("  Why?  ", "Answer")
                .prompt());
    }

    @Test
    void liveAndRestoredResponsesRequireContent()
    {
        var revision = new GuidedRevision(ExecutionMode.NON_AI, List.of(question));
        assertThrows(IllegalArgumentException.class, () -> revision.answer(" \t"));
        assertThrows(IllegalArgumentException.class,
                () -> new GuidedRevision.Position(1, true, Optional.of(" \t")));
        assertTrue(revision.response()
                .isEmpty());
        revision.answer("  keep  ");
        assertEquals(Optional.of("  keep  "), revision.position()
                .response());
    }

    @Test
    void enforceQuestionBounds()
    {
        assertThrows(IllegalArgumentException.class, () -> new GuidedRevision(ExecutionMode.NON_AI, List.of()));
        assertThrows(IllegalArgumentException.class, () -> new GuidedRevision(ExecutionMode.NON_AI,
                List.of(question, question, question, question)));
    }

    @Test
    void revealAndSkipAreVoluntaryAndAnswersBelongToOneQuestion()
    {
        var activity = new GuidedRevision(ExecutionMode.NON_AI, List.of(question, question, question));
        assertTrue(activity.visibleGuidance()
                .isEmpty());
        assertEquals(GuidedRevision.Step.ANSWER_OR_SKIP_FIRST, activity.next());
        assertEquals(GuidedRevision.Step.SHOW_COMPARISON, activity.answer("My idea"));
        assertEquals(GuidedRevision.Step.ALREADY_REVEALED, activity.answer("Replacement"));
        assertEquals("My idea", activity.response()
                .orElseThrow());
        assertEquals(question.guidance(), activity.visibleGuidance()
                .orElseThrow());
        assertEquals(GuidedRevision.Step.SHOW_QUESTION, activity.next());
        assertEquals(2, activity.number());
        assertTrue(activity.response()
                .isEmpty());
        assertTrue(activity.visibleGuidance()
                .isEmpty());
        assertEquals(GuidedRevision.Step.SHOW_QUESTION, activity.skip());
        assertEquals(GuidedRevision.Step.SHOW_COMPARISON, activity.reveal());
        assertTrue(activity.response()
                .isEmpty());
        assertEquals(GuidedRevision.Step.FINISHED, activity.next());
        assertEquals(GuidedRevision.Step.FINISHED, activity.answer("Too late"));
    }
}
