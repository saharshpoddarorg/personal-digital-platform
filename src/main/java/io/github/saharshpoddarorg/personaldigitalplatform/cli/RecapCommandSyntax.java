package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteReference;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteSearch.NoteMatch;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.ExecutionMode;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.RecapRequest;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.SearchNotes;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.SelectNote;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

/** The command language shared by terminal input, prompts and displayed references. */
final class RecapCommandSyntax
{

    static final String MODE_PREFIX = "--mode=";
    static final String REFERENCE_PREFIX = "ref:";

    private static final String OTHER_COMMAND = "Other";
    private static final Pattern SELECTION_NUMBER = Pattern.compile("[+-]?[0-9]+");

    private RecapCommandSyntax()
    {
    }

    static boolean requestsAnotherTopic(@NotNull String line)
    {
        return line.strip().equalsIgnoreCase(OTHER_COMMAND);
    }

    @NotNull
    static Optional<ExecutionMode> parseMode(@NotNull String @NotNull [] args)
    {
        if (args.length == 0) {
            return Optional.of(ExecutionMode.NON_AI);
        }
        if (args.length != 1) {
            return Optional.empty();
        }
        for (ExecutionMode mode : ExecutionMode.values()) {
            if (args[0].equals(MODE_PREFIX + mode.name())) {
                return Optional.of(mode);
            }
        }
        return Optional.empty();
    }

    enum InputProblem
    {
        BLANK_TOPIC,
        BLANK_REFERENCE,
        INVALID_NUMBER
    }

    static final class InvalidInput extends Exception
    {

        private static final long serialVersionUID = 1L;
        private final InputProblem problem;

        private InvalidInput(@NotNull InputProblem problem)
        {
            super(problem.name());
            this.problem = problem;
        }

        @NotNull
        InputProblem problem()
        {
            return problem;
        }
    }

    @NotNull
    static String formatReference(@NotNull NoteReference reference)
    {
        return REFERENCE_PREFIX + reference.value();
    }

    /** Parse a raw input line. Only numbered selections depend on the current choices. */
    @NotNull
    static RecapRequest parseRequest(@NotNull String line, @NotNull List<@NotNull NoteMatch> displayedMatches)
            throws InvalidInput
    {
        String command = line.stripLeading();
        if (command.startsWith(REFERENCE_PREFIX)) {
            return selectionByReference(command);
        }

        String token = command.stripTrailing();
        if (token.isEmpty()) {
            throw new InvalidInput(InputProblem.BLANK_TOPIC);
        }
        if (!displayedMatches.isEmpty() && SELECTION_NUMBER.matcher(token).matches()) {
            return selectionByNumber(token, displayedMatches);
        }
        return new SearchNotes(token);
    }

    @NotNull
    private static SelectNote selectionByReference(@NotNull String line) throws InvalidInput
    {
        // Whitespace after the prefix belongs to the opaque reference.
        String value = line.substring(REFERENCE_PREFIX.length());
        if (value.isBlank()) {
            throw new InvalidInput(InputProblem.BLANK_REFERENCE);
        }
        return new SelectNote(new NoteReference(value));
    }

    @NotNull
    private static SelectNote selectionByNumber(@NotNull String line, @NotNull List<@NotNull NoteMatch> displayedMatches)
            throws InvalidInput
    {
        try {
            int number = Integer.parseInt(line);
            if (number >= 1 && number <= displayedMatches.size()) {
                return new SelectNote(displayedMatches.get(number - 1).reference());
            }
        }
        catch (NumberFormatException ignored) {
            // An oversized integer is also outside the displayed choices.
        }
        throw new InvalidInput(InputProblem.INVALID_NUMBER);
    }
}
