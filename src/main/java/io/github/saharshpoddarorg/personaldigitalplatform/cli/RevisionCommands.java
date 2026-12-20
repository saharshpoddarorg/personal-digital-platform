package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.cli.RecapCommand.RevisionAction;
import io.github.saharshpoddarorg.personaldigitalplatform.study.StudyActivity;
import io.github.saharshpoddarorg.personaldigitalplatform.study.StudyTransition;
import io.github.saharshpoddarorg.personaldigitalplatform.study.StudyView;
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
    public StudyActivity interpret(@NotNull RecapCommand.Revision command)
    {
        return switch (command) {
            case RevisionAction.RESUME -> StudyActivity.Revision.RESUME;
            case RevisionAction.REVISE -> StudyActivity.Revision.START;
            case RevisionAction.RECAP -> StudyActivity.Revision.REVISIT_NOTE;
            case RecapCommand.Answer(var text) -> new StudyActivity.Answer(text);
            case RevisionAction.NEXT -> StudyActivity.Revision.NEXT;
            case RevisionAction.SKIP -> StudyActivity.Revision.SKIP;
            case RevisionAction.REVEAL -> StudyActivity.Revision.REVEAL;
        };
    }

    @NotNull
    public Optional<StudyView> present(@NotNull StudyTransition.Revision transition)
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
