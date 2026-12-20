package io.github.saharshpoddarorg.personaldigitalplatform.study.transition;

import io.github.saharshpoddarorg.personaldigitalplatform.study.model.SessionDraft;
import org.jetbrains.annotations.NotNull;

public record DraftStarted(@NotNull SessionDraft draft) implements StudyTransition
{
}
