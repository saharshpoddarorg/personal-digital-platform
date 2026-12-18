package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.NoteFound;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.RecapRequest;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.RecapResult;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.SearchNotes;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.SearchResults;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.SelectNote;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RevisionQuestion;
import io.github.saharshpoddarorg.personaldigitalplatform.revision.GuidedRevision;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/** A displayable snapshot retains the precise request needed to refresh it. */
sealed interface RecapView extends StudyFrame
{

    @NotNull
    RecapRequest request();

    @NotNull
    RecapResult result();

    record Search(@NotNull SearchNotes request, @NotNull SearchResults result) implements RecapView
    {
    }

    record Note(@NotNull SelectNote request, @NotNull NoteFound result) implements RecapView
    {
        @NotNull
        List<@NotNull RevisionQuestion> exerciseQuestions()
        {
            return result.note().revisionQuestions().stream().limit(GuidedRevision.MAX_QUESTIONS).toList();
        }
    }

    @NotNull
    static RecapView of(@NotNull RecapRequest request, @NotNull RecapResult result)
    {
        return switch (request) {
            case SearchNotes query when result instanceof SearchResults matches -> new Search(query, matches);
            case SelectNote selection when result instanceof NoteFound found -> new Note(selection, found);
            default -> throw new IllegalArgumentException("Expected a matching search or note snapshot");
        };
    }
}
