package io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.codec;

import io.github.saharshpoddarorg.personaldigitalplatform.study.model.EnhancementReview;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public record SavedDraft(@NotNull SavedView origin, @NotNull String text, @NotNull Optional<EnhancementReview> review)
{
}
