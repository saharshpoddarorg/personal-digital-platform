package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.study.ExplorationSession;
import io.github.saharshpoddarorg.personaldigitalplatform.study.ExplorationSessions;
import io.github.saharshpoddarorg.personaldigitalplatform.study.Visit;
import io.github.saharshpoddarorg.personaldigitalplatform.text.LineEndings;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/** Formats the return path's current focus separately from chronological visits. */
final class RecapSessionFormatter
{

    @NotNull
    String formatDraft(@NotNull ExplorationSession.Draft draft)
    {
        var original = draft.original();
        String heading =
                "Draft for " +
                        original.result().note().title() +
                        " [" +
                        RecapCommandSyntax.formatReference(original.request().reference()) +
                        "]";
        return LineEndings.SYSTEM.join(heading, draft.text());
    }

    @NotNull
    String formatHistory(@NotNull List<@NotNull Visit> visits)
    {
        if (visits.isEmpty()) {
            return "No visits yet.";
        }
        var lines = LineEndings.SYSTEM.newJoiner();
        lines.add("Visit history:");
        for (var visit : visits) {
            lines.add("  " + label(visit));
        }
        return lines.toString();
    }

    @NotNull
    String formatSessions(@NotNull ExplorationSessions sessions)
    {
        var lines = LineEndings.SYSTEM.newJoiner();
        lines.add("Sessions:");
        int number = 1;
        for (var visit : sessions.currentVisitsBySession()) {
            String marker = number == sessions.activeNumber() ? "* " : "  ";
            String title =
                    visit.map(RecapSessionFormatter::label)
                            .orElse("Topic prompt");
            String description =
                    sessions.closedOutcome(number)
                            .map(Enum::name)
                            .orElse(title);
            lines.add(marker + NumberedChoices.label(number, description));
            number++;
        }
        lines.add("* ACTIVE. Other open sessions are SUSPENDED.");
        return lines.toString();
    }

    @NotNull
    private static String label(@NotNull Visit visit)
    {
        return switch (visit.kind()) {
            case SEARCH -> "Search: " + visit.subject();
            case REVISION -> "Revision: " + visit.subject();
            case NOTE -> "Note: " + visit.subject();
        };
    }
}
