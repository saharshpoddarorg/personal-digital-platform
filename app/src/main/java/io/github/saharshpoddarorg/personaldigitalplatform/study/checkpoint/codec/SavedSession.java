package io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.codec;

import io.github.saharshpoddarorg.personaldigitalplatform.study.model.Visit;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;

public record SavedSession(
        @NotNull Optional<String> objective,
        @NotNull Optional<SavedDraft> draft,
        @NotNull List<@NotNull SavedFrame> frames,
        @NotNull List<@NotNull Visit> history)
{

    public SavedSession
    {
        frames = List.copyOf(frames);
        history = List.copyOf(history);
    }

    @NotNull
    public SavedSession withoutDraft()
    {
        return new SavedSession(objective, Optional.empty(), frames, history);
    }
}
