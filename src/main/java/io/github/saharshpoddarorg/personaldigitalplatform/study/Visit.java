package io.github.saharshpoddarorg.personaldigitalplatform.study;

import io.github.saharshpoddarorg.personaldigitalplatform.recap.request.RecapRequest;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.request.SearchNotes;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.request.SelectNote;
import io.github.saharshpoddarorg.personaldigitalplatform.study.view.EnhancementFrame;
import io.github.saharshpoddarorg.personaldigitalplatform.study.view.NoteView;
import io.github.saharshpoddarorg.personaldigitalplatform.study.view.RevisionFrame;
import io.github.saharshpoddarorg.personaldigitalplatform.study.view.SearchView;
import io.github.saharshpoddarorg.personaldigitalplatform.study.view.StudyFrame;
import org.jetbrains.annotations.NotNull;

/** Retain the subject of each visit without holding the full snapshot after Back. */
public record Visit(@NotNull VisitKind kind, @NotNull String subject, @NotNull RecapRequest request)
{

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
            case EnhancementFrame(var origin) -> new Visit(VisitKind.ENHANCEMENT, origin.title(), origin.request());
            case RevisionFrame(var origin, _) -> new Visit(VisitKind.REVISION, origin.title(), origin.request());
            case SearchView(var request, _) -> new Visit(VisitKind.SEARCH, request.topic(), request);
            case NoteView note -> new Visit(VisitKind.NOTE, note.title(), note.request());
        };
    }
}
