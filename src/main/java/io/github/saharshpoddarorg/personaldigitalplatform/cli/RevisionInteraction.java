package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.cli.RecapCommand.RevisionAction;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.ExecutionMode;
import io.github.saharshpoddarorg.personaldigitalplatform.revision.GuidedRevision;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;
import java.util.function.Function;

/** Applies revision commands to the active return path and returns the frame to display, if any. */
final class RevisionInteraction
{

    private final ExecutionMode mode;
    private final RecapOutput output;

    RevisionInteraction(@NotNull ExecutionMode mode, @NotNull RecapOutput output)
    {
        this.mode = mode;
        this.output = output;
    }

    enum RevisionNotice
    {
        NOTE_REQUIRED,
        NO_QUESTIONS,
        NO_REVISION,
        NOT_IN_REVISION,
        PINNED_QUESTION,
        MODE_UNAVAILABLE,
        ALREADY_REVEALED,
        ANSWER_OR_SKIP_FIRST,
        FINISHED
    }

    @NotNull
    Optional<StudyFrame> handle(@NotNull RecapCommand.Revision command, @NotNull RecapNavigation navigation)
    {
        return switch (command) {
            case RevisionAction.RESUME -> navigation.resumeRevision().or(() -> notice(RevisionNotice.NO_REVISION));
            case RevisionAction.REVISE -> start(navigation);
            case RevisionAction.RECAP -> {
                if (!(navigation.current().orElse(null) instanceof StudyFrame.Revision revision)) {
                    yield notice(RevisionNotice.NOT_IN_REVISION);
                }
                navigation.visit(revision.origin());
                yield navigation.current();
            }
            case RecapCommand.Answer(var text) -> advance(navigation, exercise -> exercise.answer(text));
            case RevisionAction.NEXT -> advance(navigation, GuidedRevision::next);
            case RevisionAction.SKIP -> advance(navigation, GuidedRevision::skip);
            case RevisionAction.REVEAL -> advance(navigation, GuidedRevision::reveal);
        };
    }

    @NotNull
    private Optional<StudyFrame> start(@NotNull RecapNavigation navigation)
    {
        if (!(navigation.current().orElse(null) instanceof RecapView.Note note)) {
            return notice(RevisionNotice.NOTE_REQUIRED);
        }
        if (!GuidedRevision.supports(mode)) {
            return notice(RevisionNotice.MODE_UNAVAILABLE);
        }
        var questions = note.result().note().revisionQuestions();
        if (questions.isEmpty()) {
            return notice(RevisionNotice.NO_QUESTIONS);
        }
        navigation.visit(new StudyFrame.Revision(note, new GuidedRevision(mode, questions)));
        return navigation.current();
    }

    @NotNull
    private Optional<StudyFrame> advance(
        @NotNull RecapNavigation navigation,
        @NotNull Function<GuidedRevision, GuidedRevision.Step> action)
    {
        if (!(navigation.current().orElse(null) instanceof StudyFrame.Revision revision)) {
            return notice(RevisionNotice.NOT_IN_REVISION);
        }
        return switch (action.apply(revision.exercise())) {
            case SHOW_QUESTION, SHOW_COMPARISON -> navigation.current();
            case ALREADY_REVEALED -> notice(RevisionNotice.ALREADY_REVEALED);
            case ANSWER_OR_SKIP_FIRST -> notice(RevisionNotice.ANSWER_OR_SKIP_FIRST);
            case FINISHED -> {
                output.showRevisionNotice(RevisionNotice.FINISHED);
                yield navigation.back();
            }
        };
    }

    @NotNull
    private Optional<StudyFrame> notice(@NotNull RevisionNotice notice)
    {
        output.showRevisionNotice(notice);
        return Optional.empty();
    }
}
