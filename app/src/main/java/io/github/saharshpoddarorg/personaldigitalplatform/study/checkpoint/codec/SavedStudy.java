package io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.codec;

import io.github.saharshpoddarorg.personaldigitalplatform.study.model.SessionOutcome;
import io.github.saharshpoddarorg.personaldigitalplatform.study.session.ExplorationSessions;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/** Parsed checkpoint data. No live sessions or source content are needed to read it. */
public record SavedStudy(
        int activeNumber,
        @NotNull List<@NotNull SavedSession> sessions,
        @NotNull Map<Integer, SessionOutcome> outcomes)
{

    public SavedStudy
    {
        sessions = List.copyOf(sessions);
        outcomes = Map.copyOf(outcomes);
        int count = sessions.size();
        if (count > CheckpointFormat.MAX_ITEMS || !ExplorationSessions.containsSessionNumber(activeNumber, count)
                || outcomes.containsKey(activeNumber)) {
            throw new IllegalArgumentException("Invalid active session or session count");
        }
        for (int number : outcomes.keySet()) {
            if (!ExplorationSessions.containsSessionNumber(number, count)) {
                throw new IllegalArgumentException("Unknown closed session");
            }
        }
    }

    @NotNull
    public SavedSession openSession(int number) throws IOException
    {
        if (outcomes.containsKey(number) || !ExplorationSessions.containsSessionNumber(number, sessions.size())) {
            throw new IOException("Invalid session");
        }
        return sessions.get(number - 1);
    }
}
