package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.ExecutionMode;
import io.github.saharshpoddarorg.personaldigitalplatform.revision.GuidedRevision;
import org.jetbrains.annotations.NotNull;

import java.util.function.Function;

/** Applies exercise transitions to one session's return path. */
final class SessionRevision
{
    enum Result
    {
        UPDATED, FINISHED, NOTE_REQUIRED, MODE_UNAVAILABLE, NO_QUESTIONS,
        NO_REVISION, NOT_IN_REVISION, ALREADY_REVEALED, ANSWER_OR_SKIP_FIRST
    }

    private final RecapNavigation navigation;

    SessionRevision(@NotNull RecapNavigation navigation)
    {
        this.navigation = navigation;
    }

    @NotNull
    Result start(@NotNull ExecutionMode mode)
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
    Result resume()
    {
        return navigation.resumeRevision().isPresent() ? Result.UPDATED : Result.NO_REVISION;
    }

    @NotNull
    Result revisitNote()
    {
        if (!(navigation.current().orElse(null) instanceof StudyFrame.Revision revision)) {
            return Result.NOT_IN_REVISION;
        }
        navigation.visit(revision.origin());
        return Result.UPDATED;
    }

    @NotNull
    Result answer(@NotNull String text)
    {
        return advance(exercise -> exercise.answer(text));
    }

    @NotNull
    Result next()
    {
        return advance(GuidedRevision::next);
    }

    @NotNull
    Result skip()
    {
        return advance(GuidedRevision::skip);
    }

    @NotNull
    Result reveal()
    {
        return advance(GuidedRevision::reveal);
    }

    @NotNull
    private Result advance(Function<GuidedRevision, GuidedRevision.Step> action)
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
