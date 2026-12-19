package io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search;

import io.github.saharshpoddarorg.personaldigitalplatform.text.TextChecks;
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
     * @throws IllegalArgumentException if the topic is blank
     * @throws NoteAccessFailure if the source could not be searched
     */
    @NotNull
    List<@NotNull NoteMatch> find(@NotNull String topic) throws NoteAccessFailure;

    /** Shared precondition for typed requests and standalone searches. */
    static void validateTopic(@NotNull String topic)
    {
        TextChecks.requireNonBlank(topic, "Search topic must not be blank.");
    }

    // sourceDescription is for display, not a value to parse into a file path.
    record NoteMatch(@NotNull NoteReference reference, @NotNull String title, @NotNull String sourceDescription)
    {
    }
}
