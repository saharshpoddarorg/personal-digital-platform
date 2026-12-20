package io.github.saharshpoddarorg.personaldigitalplatform.study.session;

import io.github.saharshpoddarorg.personaldigitalplatform.revision.GuidedRevision;
import io.github.saharshpoddarorg.personaldigitalplatform.revision.RevisionStep;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.NoteView;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.RevisionFrame;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.RevisionResult;
import io.github.saharshpoddarorg.personaldigitalplatform.workflow.ExecutionMode;
import org.jetbrains.annotations.NotNull;

import java.util.function.Function;

/** Applies exercise transitions to one session's return path. */
public final class SessionRevision
{

    @NotNull private final RecapNavigation navigation;

    public SessionRevision(@NotNull RecapNavigation navigation)
    {
        this.navigation = navigation;
    }

    @NotNull
    public RevisionResult start(@NotNull ExecutionMode mode)
    {
        if (!(navigation.current().orElse(null) instanceof NoteView note)) {
            return RevisionResult.NOTE_REQUIRED;
        }
        if (!GuidedRevision.supports(mode)) {
            return RevisionResult.MODE_UNAVAILABLE;
        }
        var questions = note.exerciseQuestions();
        if (questions.isEmpty()) {
            return RevisionResult.NO_QUESTIONS;
        }
        navigation.visit(new RevisionFrame(note, new GuidedRevision(mode, questions)));
        return RevisionResult.UPDATED;
    }

    @NotNull
    public RevisionResult resume()
    {
        if (navigation.resumeRevision().isPresent()) {
            return RevisionResult.UPDATED;
        }
        return RevisionResult.NO_REVISION;
    }

    @NotNull
    public RevisionResult revisitNote()
    {
        if (!(navigation.current().orElse(null) instanceof RevisionFrame revision)) {
            return RevisionResult.NOT_IN_REVISION;
        }
        navigation.visit(revision.origin());
        return RevisionResult.UPDATED;
    }

    @NotNull
    public RevisionResult answer(@NotNull String text)
    {
        return advance(exercise -> exercise.answer(text));
    }

    @NotNull
    public RevisionResult next()
    {
        return advance(GuidedRevision::next);
    }

    @NotNull
    public RevisionResult skip()
    {
        return advance(GuidedRevision::skip);
    }

    @NotNull
    public RevisionResult reveal()
    {
        return advance(GuidedRevision::reveal);
    }

    @NotNull
    private RevisionResult advance(@NotNull Function<GuidedRevision, RevisionStep> action)
    {
        if (!(navigation.current().orElse(null) instanceof RevisionFrame revision)) {
            return RevisionResult.NOT_IN_REVISION;
        }
        return switch (action.apply(revision.exercise())) {
            case SHOW_QUESTION, SHOW_COMPARISON -> RevisionResult.UPDATED;
            case ALREADY_REVEALED -> RevisionResult.ALREADY_REVEALED;
            case ANSWER_OR_SKIP_FIRST -> RevisionResult.ANSWER_OR_SKIP_FIRST;
            case FINISHED -> {
                navigation.back();
                yield RevisionResult.FINISHED;
            }
        };
    }
}
