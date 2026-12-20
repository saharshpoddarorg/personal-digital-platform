package io.github.saharshpoddarorg.personaldigitalplatform.study.transition;

import org.jetbrains.annotations.NotNull;

public record ObjectiveChanged(@NotNull String label) implements StudyTransition
{
}
