package io.github.saharshpoddarorg.personaldigitalplatform.recap;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteReference;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

@FunctionalInterface
public interface RecapReader
{

    /** Empty means the reference does not identify a note in this source. */
    @NotNull
    public Optional<RecapNote> read(@NotNull NoteReference reference) throws NoteAccessFailure;

    /** A note can exist without an authored recap. */
    public record RecapNote(@NotNull String title, @NotNull String source, @NotNull Optional<String> authoredRecap)
    {
    }
}
