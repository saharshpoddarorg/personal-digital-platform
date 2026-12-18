package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.RecapRequest;
import io.github.saharshpoddarorg.personaldigitalplatform.revision.GuidedRevision;

import java.util.List;
import java.util.Optional;

/** Parsed version 1 data. No live sessions or source content are needed to read it. */
record SavedStudy(int activeNumber, List<Session> sessions)
{

    record Session(Optional<String> objective, Optional<Draft> draft, List<Frame> frames,
                   List<RecapNavigation.Visit> history)
    {
    }

    record Draft(View origin, String text)
    {
    }

    record Frame(View view, Optional<GuidedRevision.Position> position)
    {
    }

    record View(RecapRequest request, byte[] version)
    {
    }
}
