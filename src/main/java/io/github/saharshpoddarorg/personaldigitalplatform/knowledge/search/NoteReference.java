package io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search;

import org.jetbrains.annotations.NotNull;

/**
 * An opaque reference within the configured note source. Callers preserve the
 * value rather than interpreting it as a path. This experiment does not promise
 * stable identity across moves, renames, or different sources.
 */
public record NoteReference(@NotNull String value)
{

    public NoteReference
    {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("NoteReference requires a non-blank value.");
        }
    }
}
