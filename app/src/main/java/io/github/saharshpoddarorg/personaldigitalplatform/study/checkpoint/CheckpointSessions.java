package io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint;

import io.github.saharshpoddarorg.personaldigitalplatform.recap.request.SearchNotes;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.request.SelectNote;
import io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.codec.CheckpointFormat;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.Visit;
import io.github.saharshpoddarorg.personaldigitalplatform.study.session.ExplorationSessions;
import io.github.saharshpoddarorg.personaldigitalplatform.study.session.VisitLimits;
import org.jetbrains.annotations.NotNull;

/** Supply the same navigation limits on fresh starts, recovery and restore. */
public final class CheckpointSessions
{
    private CheckpointSessions()
    {
    }

    @NotNull
    public static ExplorationSessions create()
    {
        var visits = new VisitLimits(CheckpointFormat.MAX_ITEMS, CheckpointSessions::canStore);
        return new ExplorationSessions(CheckpointFormat.MAX_ITEMS, visits);
    }

    private static boolean canStore(@NotNull Visit visit)
    {
        return switch (visit.request()) {
            // Search visits always use the topic as their subject.
            case SearchNotes(var topic) -> CheckpointFormat.fitsText(topic);
            case SelectNote(var ref) ->
                    CheckpointFormat.fitsText(ref.value()) && CheckpointFormat.fitsText(visit.subject());
        };
    }
}
