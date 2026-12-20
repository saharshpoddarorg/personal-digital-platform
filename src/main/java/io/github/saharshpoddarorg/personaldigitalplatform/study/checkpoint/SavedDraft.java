package io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint;

import io.github.saharshpoddarorg.personaldigitalplatform.study.EnhancementReview;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public record SavedDraft(@NotNull SavedView origin, @NotNull String text, @NotNull Optional<EnhancementReview> review)
{
}
