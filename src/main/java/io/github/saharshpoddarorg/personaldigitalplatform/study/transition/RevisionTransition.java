package io.github.saharshpoddarorg.personaldigitalplatform.study.transition;

import io.github.saharshpoddarorg.personaldigitalplatform.study.RevisionResult;
import io.github.saharshpoddarorg.personaldigitalplatform.study.view.StudyView;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public record RevisionTransition(@NotNull RevisionResult result, @NotNull Optional<StudyView> view)
        implements StudyTransition
{
}
