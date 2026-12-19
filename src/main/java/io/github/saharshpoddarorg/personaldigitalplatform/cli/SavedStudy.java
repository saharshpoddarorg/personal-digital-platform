package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.cli.RecapNavigation.Visit;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.RecapRequest;
import io.github.saharshpoddarorg.personaldigitalplatform.revision.GuidedRevision;

import org.jetbrains.annotations.NotNull;

import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Parsed checkpoint data. No live sessions or source content are needed to read it. */
record SavedStudy(int activeNumber, @NotNull List<@NotNull Session> sessions,
                  @NotNull Map<Integer, ExplorationSessions.Outcome> outcomes)
{
    SavedStudy(int activeNumber, List<Session> sessions)
    {
        this(activeNumber, sessions, Map.of());
    }

    record Session(
        @NotNull Optional<String> objective,
        @NotNull Optional<Draft> draft,
        @NotNull List<@NotNull Frame> frames,
        @NotNull List<@NotNull Visit> history)
    {
    }

    record Draft(@NotNull View origin, @NotNull String text)
    {
    }

    record Frame(@NotNull View view, @NotNull Optional<GuidedRevision.Position> position)
    {
    }

    record View(@NotNull RecapRequest request, @NotNull String version)
    {
        View(RecapRequest request, byte[] digest)
        {
            this(request, HexFormat.of().formatHex(digest));
        }

        boolean matches(byte[] digest)
        {
            return version.equals(HexFormat.of().formatHex(digest));
        }
    }
}
