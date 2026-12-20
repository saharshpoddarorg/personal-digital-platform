package io.github.saharshpoddarorg.personaldigitalplatform.study.activity;

import org.jetbrains.annotations.NotNull;

public record ReviewEnhancement(@NotNull ReviewDecision decision, @NotNull String id) implements StudyActivity
{
}
