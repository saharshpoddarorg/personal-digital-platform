package io.github.saharshpoddarorg.personaldigitalplatform.study;

import io.github.saharshpoddarorg.personaldigitalplatform.revision.GuidedRevision;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/** A position on the current return path. Only recap views can be refreshed. */
public sealed interface StudyFrame permits RecapView, StudyFrame.Enhancement, StudyFrame.Revision
{

    @NotNull
    default StudyView snapshot(@NotNull Optional<ExplorationSession.Draft> draft)
    {
        return switch (this) {
            case RecapView view -> view;
            case Enhancement(var origin) ->
                    new StudyView.Enhancement(
                            origin.request(),
                            origin.title(),
                            origin.result().note().authoredRecap(),
                            draft.orElseThrow().text(),
                            draft.orElseThrow().review());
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

    record Enhancement(@NotNull RecapView.Note origin) implements StudyFrame
    {
    }

    record Revision(@NotNull RecapView.Note origin, @NotNull GuidedRevision exercise) implements StudyFrame
    {
    }
}
