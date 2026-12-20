package io.github.saharshpoddarorg.personaldigitalplatform.study;

import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.SelectNote;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/** Immutable focus of a study session. An unrevealed question has no visible guidance. */
public sealed interface StudyView permits RecapView, StudyView.Enhancement, StudyView.Question
{

    record Enhancement(
            @NotNull SelectNote request,
            @NotNull String title,
            @NotNull Optional<String> original,
            @NotNull String addition,
            @NotNull Optional<EnhancementReview> review)
            implements StudyView
    {
    }

    record Question(
            @NotNull String title,
            int number,
            int count,
            @NotNull String prompt,
            @NotNull Optional<String> response,
            @NotNull Optional<String> visibleGuidance)
            implements StudyView
    {
    }
}
