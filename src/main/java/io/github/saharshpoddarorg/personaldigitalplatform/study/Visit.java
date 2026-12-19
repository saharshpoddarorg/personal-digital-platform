package io.github.saharshpoddarorg.personaldigitalplatform.study;

import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.RecapRequest;
import org.jetbrains.annotations.NotNull;

/** Retain the subject of each visit without holding the full snapshot after Back. */
public record Visit(@NotNull Kind kind, @NotNull String subject, @NotNull RecapRequest request)
{
    public enum Kind
    {
        SEARCH,
        NOTE,
        REVISION
    }

    @NotNull
    static Visit from(@NotNull StudyFrame frame)
    {
        return switch (frame) {
            case StudyFrame.Revision revision ->
                    new Visit(Kind.REVISION, revision.origin()
                            .result()
                            .note()
                            .title(), revision.origin()
                            .request());
            case RecapView.Search search -> new Visit(Kind.SEARCH, search.request()
                    .topic(), search.request());
            case RecapView.Note note -> new Visit(Kind.NOTE, note.result()
                    .note()
                    .title(), note.request());
        };
    }
}
