package io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.NoteReference;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.note.RecapNote;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.request.SelectNote;
import io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.codec.SavedFrame;
import io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.codec.SavedSession;
import io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.codec.SavedStudy;
import io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.codec.SavedView;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.SessionOutcome;
import io.github.saharshpoddarorg.personaldigitalplatform.study.session.ExplorationSessions;
import io.github.saharshpoddarorg.personaldigitalplatform.study.source.StudySource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StudyCheckpointsTest
{

    @TempDir
    Path directory;

    @Test
    void recoversOneSessionWithoutParsingTerminalCommands() throws Exception
    {
        var sessions = new ExplorationSessions();
        sessions.startNewSession();
        sessions.active()
                .setObjectiveLabel("Practice");
        var source = new StudySource(new RecapWorkflow(topic -> List.of(), ref -> Optional.empty()), () -> true);
        var saves = new StudyCheckpoints(directory.resolve("saves"), directory);
        saves.pause("direct", source, sessions);

        var recovered = saves.recover("direct", 2, RecoveryMode.EXACT, source);
        assertEquals(1, recovered.count());
        assertEquals(Optional.of("Practice"), recovered.active()
                .objectiveLabel());
    }

    @Test
    void retentionReviewStartsOnDayThirty()
    {
        assertFalse(new CheckpointEntry("lesson", 29)
                .reviewDue());
        assertTrue(new CheckpointEntry("lesson", 30)
                .reviewDue());
    }

    @Test
    void rejectsInvalidDirectSessionSelections()
    {
        var empty = new SavedSession(Optional.empty(), Optional.empty(), List.of(), List.of());
        var slots = List.of(empty, empty);
        var closed = Map.of(1, SessionOutcome.COMPLETED);
        assertThrows(IllegalArgumentException.class, () -> new SavedStudy(1, List.of(), Map.of()));
        assertThrows(IllegalArgumentException.class, () -> new SavedStudy(3, slots, Map.of()));
        assertThrows(IllegalArgumentException.class, () -> new SavedStudy(1, slots, closed));
        var future = Map.of(3, SessionOutcome.ABANDONED);
        assertThrows(IllegalArgumentException.class, () -> new SavedStudy(1, slots, future));
    }

    @Test
    void savedCollectionsAreIndependentOfCallerMutations()
    {
        var frames = new ArrayList<SavedFrame>();
        var saved = new SavedSession(Optional.empty(), Optional.empty(), frames, List.of());
        var slots = new ArrayList<>(List.of(saved));
        var outcomes = new HashMap<Integer, SessionOutcome>();
        var study = new SavedStudy(1, slots, outcomes);
        slots.clear();
        outcomes.put(1, SessionOutcome.COMPLETED);
        frames.add(focus());
        assertTrue(study.outcomes().isEmpty());
        assertTrue(study.sessions().getFirst().frames().isEmpty());
    }

    @Test
    void eachReopenReadsFreshContentAndChecksAgainBeforeReturning() throws Exception
    {
        var saved = new SavedSession(Optional.empty(), Optional.empty(), List.of(focus()), List.of());
        var title = new AtomicReference<>("First");
        var changeDuringRead = new AtomicBoolean();
        var workflow = new RecapWorkflow(topic -> List.of(), ref -> {
            String current = title.get();
            if (changeDuringRead.getAndSet(false)) {
                title.set("Changed during restore");
            }
            return Optional.of(new RecapNote(current, "sample", Optional.empty()));
        });
        var restorer = new CheckpointRestorer(new StudySource(workflow, () -> true));
        assertEquals("First", restorer.reopenFocus(saved).active().history().getFirst().subject());
        title.set("Second");
        assertEquals("Second", restorer.reopenFocus(saved).active().history().getFirst().subject());
        changeDuringRead.set(true);
        assertThrows(IOException.class, () -> restorer.reopenFocus(saved));
    }

    private SavedFrame focus()
    {
        var view = new SavedView(new SelectNote(new NoteReference("a.md")), "ignored for fresh lookup");
        return new SavedFrame(view, Optional.empty());
    }
}
