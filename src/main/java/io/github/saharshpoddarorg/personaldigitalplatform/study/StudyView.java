package io.github.saharshpoddarorg.personaldigitalplatform.study;

import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/** Immutable focus of a study session. An unrevealed question has no visible guidance. */
public sealed interface StudyView permits RecapView, StudyView.Question
{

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
