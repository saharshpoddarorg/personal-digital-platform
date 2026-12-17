package io.github.saharshpoddarorg.personaldigitalplatform.recap;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteReference;
import io.github.saharshpoddarorg.personaldigitalplatform.revision.RevisionQuestion;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;

@FunctionalInterface
public interface RecapReader
{

    /** Empty means the reference does not identify a note in this source. */
    @NotNull
    Optional<RecapNote> read(@NotNull NoteReference reference) throws NoteAccessFailure;

    /** A note can exist without an authored recap. */
    record RecapNote(
        @NotNull String title,
        @NotNull String source,
        @NotNull Optional<String> authoredRecap,
        @NotNull List<@NotNull RevisionQuestion> revisionQuestions)
    {

        public RecapNote
        {
            revisionQuestions = List.copyOf(revisionQuestions);
        }

        public RecapNote(@NotNull String title, @NotNull String source, @NotNull Optional<String> authoredRecap)
        {
            this(title, source, authoredRecap, List.of());
        }
    }
}
