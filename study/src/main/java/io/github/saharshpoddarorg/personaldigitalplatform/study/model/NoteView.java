package io.github.saharshpoddarorg.personaldigitalplatform.study.model;

import io.github.saharshpoddarorg.personaldigitalplatform.recap.note.RevisionQuestion;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.request.SelectNote;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.result.NoteFound;
import io.github.saharshpoddarorg.personaldigitalplatform.revision.GuidedRevision;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Unmodifiable;

import java.util.List;

public record NoteView(
        @NotNull SelectNote request, @NotNull NoteFound result, @NotNull List<@NotNull RevisionQuestion> questions)
        implements RecapView
{

    public NoteView
    {
        questions = List.copyOf(questions);
    }

    @NotNull
    public String title()
    {
        return result.note().title();
    }

    @NotNull
    @Unmodifiable
    public List<@NotNull RevisionQuestion> exerciseQuestions()
    {
        return GuidedRevision.selectQuestions(questions);
    }
}
