package io.github.saharshpoddarorg.personaldigitalplatform.recap.note;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.NoteReference;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

@FunctionalInterface
public interface RecapReader
{

    /** Empty means the reference does not identify a note in this source. */
    @NotNull
    Optional<RecapNote> read(@NotNull NoteReference reference) throws NoteAccessFailure;
}
