package io.github.saharshpoddarorg.personaldigitalplatform.study.transition;

import io.github.saharshpoddarorg.personaldigitalplatform.study.model.SessionOutcome;
import org.jetbrains.annotations.NotNull;

public record SessionClosed(int sessionNumber, @NotNull SessionOutcome outcome, int activeNumber)
        implements StudyTransition
{
}
