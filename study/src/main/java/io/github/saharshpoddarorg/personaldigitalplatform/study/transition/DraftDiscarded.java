package io.github.saharshpoddarorg.personaldigitalplatform.study.transition;

import io.github.saharshpoddarorg.personaldigitalplatform.study.model.StudyView;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/** A return view is present only when leaving a visible enhancement preview for another frame. */
public record DraftDiscarded(@NotNull Optional<StudyView> returningView) implements StudyTransition
{
}
