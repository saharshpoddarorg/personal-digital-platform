package io.github.saharshpoddarorg.personaldigitalplatform.study;

import io.github.saharshpoddarorg.personaldigitalplatform.revision.GuidedRevision;
import org.jetbrains.annotations.NotNull;

/** A position on the current return path. Only recap views can be refreshed. */
sealed interface StudyFrame permits RecapView, StudyFrame.Revision
{

    @NotNull
    default StudyView snapshot()
    {
        return switch (this) {
            case RecapView view -> view;
            case Revision(var note, var exercise) ->
                    new StudyView.Question(
                            note.title(),
                            exercise.number(),
                            exercise.count(),
                            exercise.prompt(),
                            exercise.response(),
                            exercise.visibleGuidance());
        };
    }

    record Revision(@NotNull RecapView.Note origin, @NotNull GuidedRevision exercise) implements StudyFrame
    {
    }
}
