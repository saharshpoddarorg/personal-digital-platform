package io.github.saharshpoddarorg.personaldigitalplatform.study.view;

import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public record QuestionView(
        @NotNull String title,
        int number,
        int count,
        @NotNull String prompt,
        @NotNull Optional<String> response,
        @NotNull Optional<String> visibleGuidance)
        implements StudyView
{
}
