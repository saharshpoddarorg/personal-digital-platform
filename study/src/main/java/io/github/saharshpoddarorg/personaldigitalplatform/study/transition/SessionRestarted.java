package io.github.saharshpoddarorg.personaldigitalplatform.study.transition;

import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public record SessionRestarted(int sessionNumber, @NotNull Optional<String> objective) implements StudyTransition
{
}
