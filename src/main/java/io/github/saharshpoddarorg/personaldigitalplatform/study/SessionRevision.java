package io.github.saharshpoddarorg.personaldigitalplatform.study;

import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.ExecutionMode;
import io.github.saharshpoddarorg.personaldigitalplatform.revision.GuidedRevision;
import org.jetbrains.annotations.NotNull;

import java.util.function.Function;

/** Applies exercise transitions to one session's return path. */
public final class SessionRevision
{

    public enum Result
    {

        UPDATED,
        FINISHED,
        NOTE_REQUIRED,
        MODE_UNAVAILABLE,
        NO_QUESTIONS,
        NO_REVISION,
        NOT_IN_REVISION,
        ALREADY_REVEALED,
        ANSWER_OR_SKIP_FIRST
    }

    @NotNull private final RecapNavigation navigation;

    public SessionRevision(@NotNull RecapNavigation navigation)
    {
        this.navigation = navigation;
    }

    @NotNull
    public Result start(@NotNull ExecutionMode mode)
    {
        if (!(navigation.current().orElse(null) instanceof RecapView.Note note)) {
            return Result.NOTE_REQUIRED;
        }
        if (!GuidedRevision.supports(mode)) {
            return Result.MODE_UNAVAILABLE;
        }
        var questions = note.exerciseQuestions();
        if (questions.isEmpty()) {
            return Result.NO_QUESTIONS;
        }
        navigation.visit(new StudyFrame.Revision(note, new GuidedRevision(mode, questions)));
        return Result.UPDATED;
    }

    @NotNull
    public Result resume()
    {
        if (navigation.resumeRevision().isPresent()) {
            return Result.UPDATED;
        }
        return Result.NO_REVISION;
    }

    @NotNull
    public Result revisitNote()
    {
        if (!(navigation.current().orElse(null) instanceof StudyFrame.Revision revision)) {
            return Result.NOT_IN_REVISION;
        }
        navigation.visit(revision.origin());
        return Result.UPDATED;
    }

    @NotNull
    public Result answer(@NotNull String text)
    {
        return advance(exercise -> exercise.answer(text));
    }

    @NotNull
    public Result next()
    {
        return advance(GuidedRevision::next);
    }

    @NotNull
    public Result skip()
    {
        return advance(GuidedRevision::skip);
    }

    @NotNull
    public Result reveal()
    {
        return advance(GuidedRevision::reveal);
    }

    @NotNull
    private Result advance(@NotNull Function<GuidedRevision, GuidedRevision.Step> action)
    {
        if (!(navigation.current().orElse(null) instanceof StudyFrame.Revision revision)) {
            return Result.NOT_IN_REVISION;
        }
        return switch (action.apply(revision.exercise())) {
            case SHOW_QUESTION, SHOW_COMPARISON -> Result.UPDATED;
            case ALREADY_REVEALED -> Result.ALREADY_REVEALED;
            case ANSWER_OR_SKIP_FIRST -> Result.ANSWER_OR_SKIP_FIRST;
            case FINISHED -> {
                navigation.back();
                yield Result.FINISHED;
            }
        };
    }
}
