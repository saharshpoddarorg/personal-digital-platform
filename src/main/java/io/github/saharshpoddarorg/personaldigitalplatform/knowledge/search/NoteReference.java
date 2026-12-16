package io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search;

import org.jetbrains.annotations.NotNull;

import java.util.Objects;

/**
 * An opaque reference within the configured note source. Callers preserve the
 * value rather than interpreting it as a path. This experiment does not promise
 * stable identity across moves, renames, or different sources.
 */
public record NoteReference(@NotNull String value)
{

    /**
     * @throws NullPointerException if the value is null
     * @throws IllegalArgumentException if the value is empty or contains only whitespace
     */
    public NoteReference
    {
        Objects.requireNonNull(value, "value");
        if (value.isBlank()) {
            throw new IllegalArgumentException("NoteReference requires a non-blank value.");
        }
    }
}
