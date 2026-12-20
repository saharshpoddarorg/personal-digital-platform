package io.github.saharshpoddarorg.personaldigitalplatform.study;

import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.NoteFound;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.RecapRequest;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.RecapResult;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.SearchNotes;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.SearchResults;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.SelectNote;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.StudyResult;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RevisionQuestion;
import io.github.saharshpoddarorg.personaldigitalplatform.revision.GuidedRevision;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Unmodifiable;

import java.util.List;

/** A displayable snapshot retains the precise request needed to refresh it. */
public sealed interface RecapView extends StudyFrame, StudyView
{

    @NotNull
    RecapRequest request();

    @NotNull
    RecapResult result();

    record Search(@NotNull SearchNotes request, @NotNull SearchResults result) implements RecapView
    {
    }

    record Note(
            @NotNull SelectNote request, @NotNull NoteFound result, @NotNull List<@NotNull RevisionQuestion> questions)
            implements RecapView
    {
        public Note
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

    @NotNull
    static RecapView of(@NotNull RecapRequest request, @NotNull StudyResult study)
    {
        var result = study.result();
        return switch (request) {
            case SearchNotes query when result instanceof SearchResults matches -> new Search(query, matches);
            case SelectNote selection when result instanceof NoteFound found ->
                    new Note(selection, found, study.questions());
            default -> throw new IllegalArgumentException("Expected a matching search or note snapshot");
        };
    }
}
