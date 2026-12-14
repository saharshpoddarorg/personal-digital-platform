package io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search;

import java.util.List;

/** Finds notes without requiring callers to understand their storage format. */
public interface NoteSearch {
    /**
     * Returns an empty list for no matches, never for a failed search.
     * @throws IllegalArgumentException if the topic is null or blank
     * @throws SearchFailure if the source could not be searched
     */
    List<Match> find(String topic) throws SearchFailure;

    // sourceDescription is for display, not a value to parse into a file path.
    record Match(NoteReference reference, String title, String sourceDescription) {}

    /** A technical failure, distinct from a successful search with no matches. */
    final class SearchFailure extends Exception {
        private static final long serialVersionUID = 1L;

        public SearchFailure(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
