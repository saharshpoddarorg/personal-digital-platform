package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteReference;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteSearch.NoteMatch;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.RecapRequest;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.SearchNotes;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.SelectNote;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.regex.Pattern;

/** The command language shared by terminal input, prompts and displayed references. */
final class RecapCommandSyntax
{

    static final String REFERENCE_PREFIX = "ref:";
    static final String SWITCH = "/switch";

    private static final String OTHER_COMMAND = "Other";

    private static final Pattern COMMAND_SEPARATOR = Pattern.compile("\\s+");
    private static final Pattern SESSION_NUMBER = Pattern.compile("[0-9]+");
    private static final Pattern SELECTION_NUMBER = Pattern.compile("[+-]?[0-9]+");

    private RecapCommandSyntax()
    {
    }

    static boolean requestsAnotherTopic(@NotNull String line)
    {
        return line.strip().equalsIgnoreCase(OTHER_COMMAND);
    }

    sealed interface Command permits Submit, ExplorationAction, SwitchSession, StartDraft
    {
    }

    record Submit(@NotNull RecapRequest request) implements Command
    {
    }

    record SwitchSession(int number) implements Command
    {
    }

    record StartDraft(@NotNull String text) implements Command
    {
    }

    enum ExplorationAction implements Command
    {

        SHOW_DRAFT("/draft"),
        DISCARD_DRAFT("/discard-draft"),
        REFRESH("/refresh"),
        BACK("/back"),
        HISTORY("/history"),
        NEW("/new"),
        SESSIONS("/sessions"),
        DONE("/done");

        private final String token;

        ExplorationAction(@NotNull String token)
        {
            this.token = token;
        }

        @NotNull
        String token()
        {
            return token;
        }
    }

    @NotNull
    static Command parseCommand(@NotNull String line, @NotNull List<@NotNull NoteMatch> matches, boolean explore)
            throws InvalidInput
    {
        if (!explore) {
            return new Submit(parseRequest(line, matches));
        }

        String command = line.strip();
        String[] parts = COMMAND_SEPARATOR.split(command, 2);
        if (SWITCH.equals(parts[0])) {
            return parseSwitchSession(parts);
        }
        if (ExplorationAction.SHOW_DRAFT.token().equals(parts[0]) && parts.length == 2) {
            return new StartDraft(parts[1]);
        }
        for (ExplorationAction action : ExplorationAction.values()) {
            if (action.token().equals(command)) {
                return action;
            }
        }

        // Pass the original line so a reference keeps its trailing whitespace.
        return new Submit(parseRequest(line, matches));
    }

    @NotNull
    private static SwitchSession parseSwitchSession(@NotNull String @NotNull [] parts) throws InvalidInput
    {
        if (parts.length != 2 || !SESSION_NUMBER.matcher(parts[1]).matches()) {
            throw new InvalidInput(InputProblem.INVALID_SESSION);
        }
        try {
            return new SwitchSession(Integer.parseInt(parts[1]));
        }
        catch (NumberFormatException overflow) {
            throw new InvalidInput(InputProblem.INVALID_SESSION);
        }
    }

    enum InputProblem
    {
        BLANK_TOPIC,
        BLANK_REFERENCE,
        INVALID_SESSION,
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
    private static RecapRequest parseRequest(
        @NotNull String line,
        @NotNull List<@NotNull NoteMatch> displayedMatches) throws InvalidInput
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
