package io.github.saharshpoddarorg.personaldigitalplatform.recap.note;

import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/** A note can exist without an authored recap. */
public record RecapNote(@NotNull String title, @NotNull String source, @NotNull Optional<String> authoredRecap)
{
}
