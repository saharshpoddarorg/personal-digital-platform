package io.github.saharshpoddarorg.personaldigitalplatform.study.transition;

import io.github.saharshpoddarorg.personaldigitalplatform.study.view.EnhancementView;
import org.jetbrains.annotations.NotNull;

public record ReviewTransition(@NotNull ReviewResult result, @NotNull EnhancementView preview)
        implements StudyTransition
{
}
