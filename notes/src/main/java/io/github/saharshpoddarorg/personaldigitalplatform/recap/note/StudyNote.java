package io.github.saharshpoddarorg.personaldigitalplatform.recap.note;

import org.jetbrains.annotations.NotNull;

import java.util.List;

public record StudyNote(@NotNull RecapNote note, @NotNull List<@NotNull RevisionQuestion> questions)
{

    public StudyNote
    {
        questions = List.copyOf(questions);
    }
}
