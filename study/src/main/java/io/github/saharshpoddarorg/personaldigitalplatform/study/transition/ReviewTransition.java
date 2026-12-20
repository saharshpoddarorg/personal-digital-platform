package io.github.saharshpoddarorg.personaldigitalplatform.study.transition;

import io.github.saharshpoddarorg.personaldigitalplatform.study.model.EnhancementView;
import org.jetbrains.annotations.NotNull;

public record ReviewTransition(@NotNull ReviewResult result, @NotNull EnhancementView preview)
        implements StudyTransition
{
}
