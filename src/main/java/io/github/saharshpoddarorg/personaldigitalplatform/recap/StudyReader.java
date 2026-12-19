package io.github.saharshpoddarorg.personaldigitalplatform.recap;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteReference;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;

/** Read the recap and its authored questions from the same snapshot. */
@FunctionalInterface
public interface StudyReader extends RecapReader
{

    @NotNull
    Optional<StudyNote> readForStudy(@NotNull NoteReference reference) throws NoteAccessFailure;

    @Override
    @NotNull
    default Optional<RecapNote> read(@NotNull NoteReference reference) throws NoteAccessFailure
    {
        return readForStudy(reference)
                .map(StudyNote::note);
    }

    record StudyNote(@NotNull RecapNote note, @NotNull List<@NotNull RevisionQuestion> questions)
    {
        public StudyNote
        {
            questions = List.copyOf(questions);
        }
    }
}
