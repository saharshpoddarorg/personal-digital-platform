package io.github.saharshpoddarorg.personaldigitalplatform.revision;

import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.ExecutionMode;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RevisionQuestion;
import io.github.saharshpoddarorg.personaldigitalplatform.text.TextChecks;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;

/** One in-memory exercise. Only the current response is retained. */
public final class GuidedRevision
{

    public static final int MAX_QUESTIONS = 3;

    public enum Step
    {

        SHOW_QUESTION,
        SHOW_COMPARISON,
        ALREADY_REVEALED,
        ANSWER_OR_SKIP_FIRST,
        FINISHED
    }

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

    /** Only an open question can be suspended. The caller must verify its source version. */
    public record Position(int number, boolean revealed, @NotNull Optional<String> response)
    {
        public Position
        {
            response.ifPresent(GuidedRevision::validateResponse);
            if (number < 1 || number > MAX_QUESTIONS || (!revealed && response.isPresent())) {
                throw new IllegalArgumentException("Invalid revision position");
            }
        }
    }

    @NotNull
    public Position position()
    {
        if (finished) {
            throw new IllegalStateException("Revision is complete");
        }
        return new Position(number(), revealed, response);
    }

    @NotNull
    public static GuidedRevision restore(
        @NotNull ExecutionMode mode,
        @NotNull List<@NotNull RevisionQuestion> questions,
        @NotNull Position position)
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

    private static void validateResponse(@NotNull String text)
    {
        TextChecks.requireNonBlank(text, "A response cannot be blank");
    }

    @NotNull
    public Step answer(@NotNull String text)
    {
        if (finished) {
            return Step.FINISHED;
        }
        validateResponse(text);
        if (revealed) {
            return Step.ALREADY_REVEALED;
        }
        response = Optional.of(text);
        return reveal();
    }

    @NotNull
    public Step reveal()
    {
        if (finished) {
            return Step.FINISHED;
        }
        revealed = true;
        return Step.SHOW_COMPARISON;
    }

    @NotNull
    public Step next()
    {
        if (finished) {
            return Step.FINISHED;
        }
        if (revealed) {
            return advance();
        }
        return Step.ANSWER_OR_SKIP_FIRST;
    }

    @NotNull
    public Step skip()
    {
        if (finished) {
            return Step.FINISHED;
        }
        return advance();
    }

    @NotNull
    private Step advance()
    {
        response = Optional.empty();
        revealed = false;
        if (number() == count()) {
            finished = true;
            return Step.FINISHED;
        }
        index++;
        return Step.SHOW_QUESTION;
    }
}
