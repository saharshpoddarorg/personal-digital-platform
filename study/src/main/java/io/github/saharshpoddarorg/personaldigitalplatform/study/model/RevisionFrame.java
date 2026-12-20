package io.github.saharshpoddarorg.personaldigitalplatform.study.model;

import io.github.saharshpoddarorg.personaldigitalplatform.revision.GuidedRevision;
import org.jetbrains.annotations.NotNull;

public record RevisionFrame(@NotNull NoteView origin, @NotNull GuidedRevision exercise) implements StudyFrame
{
}
