package io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search;

import org.jetbrains.annotations.NotNull;

import java.util.List;

/** Finds notes without requiring callers to understand their storage format. */
@FunctionalInterface
public interface NoteSearch {
    /**
     * Returns a non-null list of non-null matches in display order.
     * An empty list means the search succeeded with no matches.
     * Each reference can be passed back to the configured source for lookup.
     * @throws IllegalArgumentException if the topic is null or blank
     * @throws NoteAccessFailure if the source could not be searched
     */
    @NotNull List<@NotNull NoteMatch> find(@NotNull String topic) throws NoteAccessFailure;

    // sourceDescription is for display, not a value to parse into a file path.
    record NoteMatch(@NotNull NoteReference reference, @NotNull String title, @NotNull String sourceDescription) {}
}
