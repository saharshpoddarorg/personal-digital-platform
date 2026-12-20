package io.github.saharshpoddarorg.personaldigitalplatform.study.view;

import io.github.saharshpoddarorg.personaldigitalplatform.recap.request.SelectNote;
import io.github.saharshpoddarorg.personaldigitalplatform.study.EnhancementReview;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public record EnhancementView(
        @NotNull SelectNote request,
        @NotNull String title,
        @NotNull Optional<String> original,
        @NotNull String addition,
        @NotNull Optional<EnhancementReview> review)
        implements StudyView
{
}
