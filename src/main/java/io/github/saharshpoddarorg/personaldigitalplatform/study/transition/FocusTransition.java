package io.github.saharshpoddarorg.personaldigitalplatform.study.transition;

import io.github.saharshpoddarorg.personaldigitalplatform.study.model.StudyView;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public record FocusTransition(int sessionNumber, @NotNull Optional<StudyView> view) implements StudyTransition
{
}
