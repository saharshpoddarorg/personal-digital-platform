package io.github.saharshpoddarorg.personaldigitalplatform.study.activity;

import io.github.saharshpoddarorg.personaldigitalplatform.study.model.SessionOutcome;
import org.jetbrains.annotations.NotNull;

/** Confirmed closure. A preview is a client operation. */
public record CloseSession(@NotNull SessionOutcome outcome) implements StudyActivity
{
}
