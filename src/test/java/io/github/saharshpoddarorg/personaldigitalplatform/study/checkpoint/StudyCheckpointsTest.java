package io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint;

import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow;
import io.github.saharshpoddarorg.personaldigitalplatform.study.session.ExplorationSessions;
import io.github.saharshpoddarorg.personaldigitalplatform.study.source.StudySource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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
}
