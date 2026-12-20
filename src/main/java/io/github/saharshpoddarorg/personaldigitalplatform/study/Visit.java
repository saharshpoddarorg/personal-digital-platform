package io.github.saharshpoddarorg.personaldigitalplatform.study;

import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.RecapRequest;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.SearchNotes;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.SelectNote;
import org.jetbrains.annotations.NotNull;

/** Retain the subject of each visit without holding the full snapshot after Back. */
public record Visit(@NotNull Kind kind, @NotNull String subject, @NotNull RecapRequest request)
{

    public enum Kind
    {

        SEARCH,
        NOTE,
        REVISION,
        ENHANCEMENT
    }

    public Visit
    {
        boolean valid = switch (kind) {
            case SEARCH -> request instanceof SearchNotes(String topic) && subject.equals(topic);
            case NOTE,
                 REVISION,
                 ENHANCEMENT -> request instanceof SelectNote;
        };
        if (!valid) {
            throw new IllegalArgumentException("Visit does not match its request");
        }
    }

    @NotNull
    public static Visit from(@NotNull StudyFrame frame)
    {
        return switch (frame) {
            case StudyFrame.Enhancement(var origin) -> new Visit(Kind.ENHANCEMENT, origin.title(), origin.request());
            case StudyFrame.Revision(var origin, _) -> new Visit(Kind.REVISION, origin.title(), origin.request());
            case RecapView.Search(var request, _) -> new Visit(Kind.SEARCH, request.topic(), request);
            case RecapView.Note note -> new Visit(Kind.NOTE, note.title(), note.request());
        };
    }
}
