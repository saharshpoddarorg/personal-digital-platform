package io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search;

import org.jetbrains.annotations.NotNull;

import java.util.List;

/** Finds notes without requiring callers to understand their storage format. */
@FunctionalInterface
public interface NoteSearch
{

    /**
     * Returns a non-null list of non-null matches in display order.
     * An empty list means the search succeeded with no matches.
     * Each reference can be passed back to the configured source for lookup.
     * @throws IllegalArgumentException if the topic is null or blank
     * @throws NoteAccessFailure if the source could not be searched
     */
    @NotNull
    public List<@NotNull NoteMatch> find(@NotNull String topic) throws NoteAccessFailure;

    /** Shared precondition for typed requests and standalone searches. */
    public static void validateTopic(@NotNull String topic)
    {
        if (topic == null || topic.isBlank()) {
            throw new IllegalArgumentException("Search topic must not be blank.");
        }
    }

    // sourceDescription is for display, not a value to parse into a file path.
    public record NoteMatch(@NotNull NoteReference reference, @NotNull String title, @NotNull String sourceDescription)
    {
    }
}
