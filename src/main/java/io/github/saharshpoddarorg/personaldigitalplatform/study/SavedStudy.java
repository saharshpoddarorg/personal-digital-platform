package io.github.saharshpoddarorg.personaldigitalplatform.study;

import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.RecapRequest;
import io.github.saharshpoddarorg.personaldigitalplatform.revision.GuidedRevision;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Parsed checkpoint data. No live sessions or source content are needed to read it. */
public record SavedStudy(
        int activeNumber,
        @NotNull List<@NotNull Session> sessions,
        @NotNull Map<Integer, ExplorationSessions.Outcome> outcomes)
{

    @NotNull
    public Session openSession(int number) throws IOException
    {
        if (outcomes.containsKey(number) || !ExplorationSessions.containsSessionNumber(number, sessions.size())) {
            throw new IOException("Invalid session");
        }
        return sessions.get(number - 1);
    }

    public record Session(
        @NotNull Optional<String> objective,
        @NotNull Optional<Draft> draft,
        @NotNull List<@NotNull Frame> frames,
        @NotNull List<@NotNull Visit> history)
    {

        @NotNull
        Session withoutDraft()
        {
            return new Session(objective, Optional.empty(), frames, history);
        }
    }

    public record Draft(@NotNull View origin, @NotNull String text, @NotNull Optional<EnhancementReview> review)
    {
    }

    public record Frame(@NotNull View view, @NotNull Optional<GuidedRevision.Position> position, boolean enhancement)
    {

        public Frame(@NotNull View view, @NotNull Optional<GuidedRevision.Position> position)
        {
            this(view, position, false);
        }
    }

    public record View(@NotNull RecapRequest request, @NotNull String version)
    {

        public View(@NotNull RecapRequest request, byte @NotNull [] digest)
        {
            this(request, HexFormat.of().formatHex(digest));
        }

        public boolean matches(byte @NotNull [] digest)
        {
            return version.equals(HexFormat.of().formatHex(digest));
        }
    }
}
