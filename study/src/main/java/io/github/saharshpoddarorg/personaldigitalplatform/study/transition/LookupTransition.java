package io.github.saharshpoddarorg.personaldigitalplatform.study.transition;

import io.github.saharshpoddarorg.personaldigitalplatform.study.model.RecapView;
import org.jetbrains.annotations.NotNull;

public record LookupTransition(@NotNull RecapView view) implements StudyTransition
{
}
