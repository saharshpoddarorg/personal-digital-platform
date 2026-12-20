package io.github.saharshpoddarorg.personaldigitalplatform.study.transition;

import io.github.saharshpoddarorg.personaldigitalplatform.study.model.StudyView;
import io.github.saharshpoddarorg.personaldigitalplatform.study.session.RefreshResult;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/** Only an updated lookup supplies a view for redisplay. */
public record RefreshTransition(@NotNull RefreshResult result, @NotNull Optional<StudyView> updatedView)
        implements StudyTransition
{
}
