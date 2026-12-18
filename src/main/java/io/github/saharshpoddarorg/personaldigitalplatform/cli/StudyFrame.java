package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.revision.GuidedRevision;
import org.jetbrains.annotations.NotNull;

/** A position on the current CLI return path. Only recap views can be refreshed. */
sealed interface StudyFrame permits RecapView, StudyFrame.Revision
{
    record Revision(@NotNull RecapView.Note origin, @NotNull GuidedRevision exercise) implements StudyFrame
    {
    }
}
