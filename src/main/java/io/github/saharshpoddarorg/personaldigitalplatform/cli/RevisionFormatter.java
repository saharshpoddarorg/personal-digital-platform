package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.cli.RevisionInteraction.RevisionNotice;
import io.github.saharshpoddarorg.personaldigitalplatform.text.LineEndings;
import org.jetbrains.annotations.NotNull;

/** Render only the visible stage of an authored exercise. */
final class RevisionFormatter
{

    @NotNull
    String format(@NotNull StudyFrame.Revision frame)
    {
        var exercise = frame.exercise();
        var lines = LineEndings.SYSTEM.newJoiner();
        lines.add("Revision: " + frame.origin().result().note().title());
        lines.add("Question " + exercise.number() + " of " + exercise.count() + ": " +
                LineEndings.SYSTEM.normalize(exercise.prompt()));
        exercise.response().ifPresent(text -> lines.add("Your response: " + text));
        var guidance = exercise.visibleGuidance();
        if (guidance.isPresent()) {
            lines.add("Compare with the authored answer:");
            lines.add(LineEndings.SYSTEM.normalize(guidance.get()));
            lines.add("What would you change? Use " + RecapCommandSyntax.NEXT + " to continue.");
        }
        else {
            lines.add("Use " + RecapCommandSyntax.ANSWER + " <text>, " + RecapCommandSyntax.REVEAL +
                    " or " + RecapCommandSyntax.SKIP + ".");
        }
        lines.add("See the note with " + RecapCommandSyntax.RECAP + " and return with " +
                RecapCommandSyntax.RESUME + ". " + RecapCommandSyntax.BACK + " leaves this check.");
        return lines.toString();
    }

    @NotNull
    String notice(@NotNull RevisionNotice notice)
    {
        return switch (notice) {
            case NOTE_REQUIRED -> "Open a note before starting revision.";
            case NO_QUESTIONS -> "No authored questions for this note. You can keep exploring.";
            case NO_REVISION -> "No revision to resume in this session.";
            case NOT_IN_REVISION -> "No active question. Try " + RecapCommandSyntax.RESUME + " after a detour.";
            case PINNED_QUESTION -> "Revision keeps its original question. Use " +
                    RecapCommandSyntax.RECAP + " to refresh the note separately.";
            case MODE_UNAVAILABLE -> "Guided revision is unavailable in this mode.";
            case ALREADY_REVEALED -> "Answer already revealed. Use " + RecapCommandSyntax.NEXT + " to continue.";
            case ANSWER_OR_SKIP_FIRST -> "Answer, reveal or skip this question first.";
            case FINISHED -> "Revision ended. Returning to the note.";
        };
    }
}
