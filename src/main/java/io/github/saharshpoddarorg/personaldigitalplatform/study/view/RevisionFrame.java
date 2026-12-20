package io.github.saharshpoddarorg.personaldigitalplatform.study.view;

import io.github.saharshpoddarorg.personaldigitalplatform.revision.GuidedRevision;
import org.jetbrains.annotations.NotNull;

public record RevisionFrame(@NotNull NoteView origin, @NotNull GuidedRevision exercise) implements StudyFrame
{
}
