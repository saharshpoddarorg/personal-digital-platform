package io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.codec;

import io.github.saharshpoddarorg.personaldigitalplatform.revision.RevisionPosition;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public record SavedFrame(@NotNull SavedView view, @NotNull Optional<RevisionPosition> position, boolean enhancement)
{

    public SavedFrame(@NotNull SavedView view, @NotNull Optional<RevisionPosition> position)
    {
        this(view, position, false);
    }
}
