package io.github.saharshpoddarorg.personaldigitalplatform.study.view;

import io.github.saharshpoddarorg.personaldigitalplatform.study.SessionDraft;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/** A position on the current return path. Only recap views can be refreshed. */
public sealed interface StudyFrame permits RecapView, EnhancementFrame, RevisionFrame
{

    @NotNull
    public default StudyView snapshot(@NotNull Optional<SessionDraft> draft)
    {
        return switch (this) {
            case RecapView view -> view;
            case EnhancementFrame(var origin) ->
                    new EnhancementView(
                            origin.request(),
                            origin.title(),
                            origin.result().note().authoredRecap(),
                            draft.orElseThrow().text(),
                            draft.orElseThrow().review());
            case RevisionFrame(var note, var exercise) ->
                    new QuestionView(
                            note.title(),
                            exercise.number(),
                            exercise.count(),
                            exercise.prompt(),
                            exercise.response(),
                            exercise.visibleGuidance());
        };
    }
}
