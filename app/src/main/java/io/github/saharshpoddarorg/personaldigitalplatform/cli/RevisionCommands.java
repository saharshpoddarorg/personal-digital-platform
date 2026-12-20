package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.AnswerCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.RevisionAction;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.RevisionCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.output.RecapOutput;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.output.RevisionNotice;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.AnswerQuestion;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.RevisionActivity;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.StudyActivity;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.StudyView;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.RevisionTransition;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/** Translates CLI input and renders revision notices. */
public final class RevisionCommands
{

    private final RecapOutput output;

    public RevisionCommands(@NotNull RecapOutput output)
    {
        this.output = output;
    }

    @NotNull
    public StudyActivity interpret(@NotNull RevisionCommand command)
    {
        return switch (command) {
            case RevisionAction.RESUME -> RevisionActivity.RESUME;
            case RevisionAction.REVISE -> RevisionActivity.START;
            case RevisionAction.RECAP -> RevisionActivity.REVISIT_NOTE;
            case AnswerCommand(var text) -> new AnswerQuestion(text);
            case RevisionAction.NEXT -> RevisionActivity.NEXT;
            case RevisionAction.SKIP -> RevisionActivity.SKIP;
            case RevisionAction.REVEAL -> RevisionActivity.REVEAL;
        };
    }

    @NotNull
    public Optional<StudyView> present(@NotNull RevisionTransition transition)
    {
        return switch (transition.result()) {
            case UPDATED -> transition.view();
            case FINISHED -> {
                output.showRevisionNotice(RevisionNotice.FINISHED);
                yield transition.view();
            }
            case NOTE_REQUIRED -> notice(RevisionNotice.NOTE_REQUIRED);
            case MODE_UNAVAILABLE -> notice(RevisionNotice.MODE_UNAVAILABLE);
            case NO_QUESTIONS -> notice(RevisionNotice.NO_QUESTIONS);
            case NO_REVISION -> notice(RevisionNotice.NO_REVISION);
            case NOT_IN_REVISION -> notice(RevisionNotice.NOT_IN_REVISION);
            case ALREADY_REVEALED -> notice(RevisionNotice.ALREADY_REVEALED);
            case ANSWER_OR_SKIP_FIRST -> notice(RevisionNotice.ANSWER_OR_SKIP_FIRST);
        };
    }

    @NotNull
    private Optional<StudyView> notice(RevisionNotice notice)
    {
        output.showRevisionNotice(notice);
        return Optional.empty();
    }
}
