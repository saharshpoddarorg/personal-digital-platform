package io.github.saharshpoddarorg.personaldigitalplatform.revision;

import io.github.saharshpoddarorg.personaldigitalplatform.recap.note.RevisionQuestion;
import io.github.saharshpoddarorg.personaldigitalplatform.text.TextChecks;
import io.github.saharshpoddarorg.personaldigitalplatform.workflow.ExecutionMode;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;

/** One in-memory exercise. Only the current response is retained. */
public final class GuidedRevision
{

    public static final int MAX_QUESTIONS = 3;

    private final List<RevisionQuestion> questions;
    private int index;
    private Optional<String> response = Optional.empty();
    private boolean revealed;
    private boolean finished;

    public GuidedRevision(@NotNull ExecutionMode mode, @NotNull List<@NotNull RevisionQuestion> questions)
    {
        if (!supports(mode) || questions.isEmpty() || questions.size() > MAX_QUESTIONS) {
            throw new IllegalArgumentException("Expected a supported mode and one to " + MAX_QUESTIONS + " authored questions");
        }
        this.questions = List.copyOf(questions);
    }

    /** Choose an exercise without truncating the note used for source verification. */
    @NotNull
    public static List<@NotNull RevisionQuestion> selectQuestions(
        @NotNull List<@NotNull RevisionQuestion> authored)
    {
        return authored.stream()
                .limit(MAX_QUESTIONS)
                .toList();
    }

    public static boolean supports(@NotNull ExecutionMode mode)
    {
        return switch (mode) {
            case NON_AI -> true;
            case BOUNDED_AI, AGENT_LED -> false;
        };
    }

    @NotNull
    public RevisionPosition position()
    {
        if (finished) {
            throw new IllegalStateException("Revision is complete");
        }
        return new RevisionPosition(number(), revealed, response);
    }

    @NotNull
    public static GuidedRevision restore(
        @NotNull ExecutionMode mode,
        @NotNull List<@NotNull RevisionQuestion> questions,
        @NotNull RevisionPosition position)
    {
        var exercise = new GuidedRevision(mode, questions);
        if (position.number() > exercise.count()) {
            throw new IllegalArgumentException("Missing revision question");
        }
        exercise.index = position.number() - 1;
        exercise.revealed = position.revealed();
        exercise.response = position.response();
        return exercise;
    }

    public int number()
    {
        return index + 1;
    }

    public int count()
    {
        return questions.size();
    }

    @NotNull
    public String prompt()
    {
        return questions.get(index)
                .prompt();
    }

    @NotNull
    public Optional<String> response()
    {
        return response;
    }

    @NotNull
    public Optional<String> visibleGuidance()
    {
        if (!revealed) {
            return Optional.empty();
        }
        return Optional.of(
                questions.get(index)
                        .guidance());
    }

    public static void validateResponse(@NotNull String text)
    {
        TextChecks.requireNonBlank(text, "A response cannot be blank");
    }

    @NotNull
    public RevisionStep answer(@NotNull String text)
    {
        if (finished) {
            return RevisionStep.FINISHED;
        }
        validateResponse(text);
        if (revealed) {
            return RevisionStep.ALREADY_REVEALED;
        }
        response = Optional.of(text);
        return reveal();
    }

    @NotNull
    public RevisionStep reveal()
    {
        if (finished) {
            return RevisionStep.FINISHED;
        }
        revealed = true;
        return RevisionStep.SHOW_COMPARISON;
    }

    @NotNull
    public RevisionStep next()
    {
        if (finished) {
            return RevisionStep.FINISHED;
        }
        if (revealed) {
            return advance();
        }
        return RevisionStep.ANSWER_OR_SKIP_FIRST;
    }

    @NotNull
    public RevisionStep skip()
    {
        if (finished) {
            return RevisionStep.FINISHED;
        }
        return advance();
    }

    @NotNull
    private RevisionStep advance()
    {
        response = Optional.empty();
        revealed = false;
        if (number() == count()) {
            finished = true;
            return RevisionStep.FINISHED;
        }
        index++;
        return RevisionStep.SHOW_QUESTION;
    }
}
