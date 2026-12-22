package io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint;

import io.github.saharshpoddarorg.personaldigitalplatform.study.model.RecapView;
import org.jetbrains.annotations.NotNull;

/** The first session requiring the strongest check for a shared request. */
public record ObservedView(@NotNull RecapView view, int sessionNumber, boolean fullView)
{
}
