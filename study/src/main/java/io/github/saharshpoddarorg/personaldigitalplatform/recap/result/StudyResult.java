package io.github.saharshpoddarorg.personaldigitalplatform.recap.result;

import io.github.saharshpoddarorg.personaldigitalplatform.recap.note.RevisionQuestion;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/** Keep the original result hierarchy and record patterns stable for recap-only clients. */
public record StudyResult(@NotNull RecapResult result, @NotNull List<@NotNull RevisionQuestion> questions)
{

    public StudyResult
    {
        questions = List.copyOf(questions);
        if (!(result instanceof NoteFound) && !questions.isEmpty()) {
            throw new IllegalArgumentException("Questions require a note");
        }
    }

    public StudyResult(@NotNull RecapResult result)
    {
        this(result, List.of());
    }
}
