package io.github.saharshpoddarorg.personaldigitalplatform.study.model;

import io.github.saharshpoddarorg.personaldigitalplatform.recap.request.RecapRequest;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.request.SearchNotes;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.request.SelectNote;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.result.NoteFound;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.result.RecapResult;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.result.SearchResults;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.result.StudyResult;
import org.jetbrains.annotations.NotNull;

/** A displayable snapshot retains the precise request needed to refresh it. */
public sealed interface RecapView extends StudyFrame, StudyView
        permits SearchView, NoteView
{

    @NotNull RecapRequest request();

    @NotNull RecapResult result();

    @NotNull
    static RecapView of(@NotNull RecapRequest request, @NotNull StudyResult study)
    {
        var result = study.result();
        return switch (request) {
            case SearchNotes query when result instanceof SearchResults matches -> new SearchView(query, matches);
            case SelectNote selection when result instanceof NoteFound found ->
                    new NoteView(selection, found, study.questions());
            default -> throw new IllegalArgumentException("Expected a matching search or note snapshot");
        };
    }
}
