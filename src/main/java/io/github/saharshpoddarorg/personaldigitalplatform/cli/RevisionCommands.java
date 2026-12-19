package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.cli.RecapCommand.RevisionAction;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.ExecutionMode;
import io.github.saharshpoddarorg.personaldigitalplatform.study.ExplorationSession;
import io.github.saharshpoddarorg.personaldigitalplatform.study.StudyView;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/** Applies revision commands to the active return path and returns the frame to display, if any. */
final class RevisionCommands
{

    private final ExecutionMode mode;
    private final RecapOutput output;

    RevisionCommands(@NotNull ExecutionMode mode, @NotNull RecapOutput output)
    {
        this.mode = mode;
        this.output = output;
    }

    @NotNull
    Optional<StudyView> handle(@NotNull RecapCommand.Revision command, @NotNull ExplorationSession session)
    {
        var revision = session.revision();
        var result = switch (command) {
            case RevisionAction.RESUME -> revision.resume();
            case RevisionAction.REVISE -> revision.start(mode);
            case RevisionAction.RECAP -> revision.revisitNote();
            case RecapCommand.Answer(var text) -> revision.answer(text);
            case RevisionAction.NEXT -> revision.next();
            case RevisionAction.SKIP -> revision.skip();
            case RevisionAction.REVEAL -> revision.reveal();
        };
        return switch (result) {
            case UPDATED -> session.currentView();
            case FINISHED -> {
                output.showRevisionNotice(RevisionNotice.FINISHED);
                yield session.currentView();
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
