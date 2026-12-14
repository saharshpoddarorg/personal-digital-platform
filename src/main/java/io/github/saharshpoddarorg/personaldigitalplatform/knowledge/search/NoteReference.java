package io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search;

/**
 * An opaque reference within the configured note source. Callers preserve the
 * value rather than interpreting it as a path. This experiment does not promise
 * stable identity across moves, renames, or different sources.
 */
public record NoteReference(String value) {
    public NoteReference {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("A note reference must not be blank.");
        }
    }
}
