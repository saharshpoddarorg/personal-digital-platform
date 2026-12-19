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
            case StudyFrame.Revision(var origin, _) -> new Visit(Kind.REVISION, origin.title(), origin.request());
            case RecapView.Search(var request, _) -> new Visit(Kind.SEARCH, request.topic(), request);
            case RecapView.Note note -> new Visit(Kind.NOTE, note.title(), note.request());
        };
    }
}
