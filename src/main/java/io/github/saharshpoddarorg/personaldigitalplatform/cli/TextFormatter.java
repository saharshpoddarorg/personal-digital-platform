package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import org.jetbrains.annotations.NotNull;

/** Formats one value as text. The output destination supplies the final line break. */
@FunctionalInterface
interface TextFormatter<T> {
    @NotNull String format(@NotNull T value);
}
