package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.cli.RecapCommand.ExplorationAction;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.RecapCommand.Lookup;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.RecapCommand.RevisionAction;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.RecapCommand.StartDraft;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.RecapCommand.SwitchSession;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteReference;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteSearch.NoteMatch;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.RecapRequest;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.SearchNotes;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.SelectNote;
import io.github.saharshpoddarorg.personaldigitalplatform.study.ExplorationSessions;
import io.github.saharshpoddarorg.personaldigitalplatform.study.StudyActivity;
import io.github.saharshpoddarorg.personaldigitalplatform.study.StudyCheckpoints;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

/** Parses one line against the choices displayed for this prompt. */
final class RecapCommandParser
{

    private static final Pattern COMMAND_SEPARATOR = Pattern.compile("\\p{javaWhitespace}+");
    private static final Pattern SESSION_NUMBER = Pattern.compile("[0-9]+");
    private static final Pattern SELECTION_NUMBER = Pattern.compile("[+-]?[0-9]+");

    private RecapCommandParser()
    {
    }

    @NotNull
    public static RecapCommand parse(@NotNull String line, @NotNull List<@NotNull NoteMatch> matches, boolean explore)
            throws InvalidInput
    {
        if (!explore) {
            return new Lookup(parseRequest(line, matches));
        }
        return parseExplorationCommand(line, matches);
    }

    @NotNull
    private static RecapCommand parseExplorationCommand(@NotNull String line, @NotNull List<@NotNull NoteMatch> matches)
            throws InvalidInput
    {
        String[] parts = COMMAND_SEPARATOR.split(line.strip(), 2);

        switch (parts[0]) {
            case RecapCommandSyntax.REVIEW,
                 RecapCommandSyntax.APPROVE,
                 RecapCommandSyntax.REJECT,
                 RecapCommandSyntax.APPLY -> {
                return parseReviewCommand(parts);
            }
            case RecapCommandSyntax.COMPLETE,
                 RecapCommandSyntax.ABANDON -> {
                return parseCloseSession(parts);
            }
            case RecapCommandSyntax.OUTER,
                 RecapCommandSyntax.SAVES,
                 RecapCommandSyntax.INSPECT,
                 RecapCommandSyntax.DELETE,
                 RecapCommandSyntax.RECOVER,
                 RecapCommandSyntax.REOPEN -> {
                return parseCheckpointCommand(COMMAND_SEPARATOR.split(line.strip()));
            }
        }

        switch (parts[0]) {
            case RecapCommandSyntax.PAUSE,
                 RecapCommandSyntax.RESTORE,
                 RecapCommandSyntax.DONE,
                 RecapCommandSyntax.SWITCH -> {
                return parseLifecycleCommand(parts);
            }
        }

        return parseRevisionCommand(line, matches, parts);
    }

    @NotNull
    private static RecapCommand parseLifecycleCommand(@NotNull String @NotNull [] parts) throws InvalidInput
    {
        return switch (parts[0]) {
            case RecapCommandSyntax.PAUSE -> new RecapCommand.Pause(optionalTextArgument(parts).orElse(""));
            case RecapCommandSyntax.RESTORE -> new RecapCommand.Restore(optionalTextArgument(parts).orElse(""));
            case RecapCommandSyntax.DONE -> {
                requireNoArguments(parts);
                yield new RecapCommand.Done();
            }
            case RecapCommandSyntax.SWITCH -> new SwitchSession(sessionNumber(parts));
            default -> throw new InvalidInput(InputProblem.UNEXPECTED_ARGUMENT);
        };
    }

    @NotNull
    private static RecapCommand parseRevisionCommand(
            @NotNull String line,
            @NotNull List<@NotNull NoteMatch> matches,
            @NotNull String @NotNull [] parts) throws InvalidInput
    {
        if (RecapCommandSyntax.RESUME.equals(parts[0])) {
            if (parts.length == 2) {
                return new RecapCommand.ResumeRevision(sessionNumber(parts));
            }
            requireNoArguments(parts);
            return RevisionAction.RESUME;
        }
        switch (parts[0]) {
            case RecapCommandSyntax.ENHANCE -> {
                return new RecapCommand.Enhance(optionalTextArgument(parts));
            }
            case RecapCommandSyntax.EDIT -> {
                return new RecapCommand.EditEnhancement(requiredArgument(parts, InputProblem.MISSING_EDIT));
            }
            case RecapCommandSyntax.ANSWER -> {
                return new RecapCommand.Answer(requiredArgument(parts, InputProblem.MISSING_ANSWER));
            }
        }

        var revision = RevisionAction.fromCommandToken(parts[0]);
        if (revision != null) {
            requireNoArguments(parts);
            return revision;
        }

        var action = ExplorationAction.fromCommandToken(parts[0]);
        if (action != null) {
            if (parts.length == 1) {
                return action;
            }
            return parseActionWithArgument(action, parts[1]);
        }
        // Unknown slash topics and opaque references retain the original input.
        return new Lookup(parseRequest(line, matches));
    }

    @NotNull
    private static RecapCommand parseCloseSession(@NotNull String @NotNull [] parts) throws InvalidInput
    {
        if (parts.length > 2 ||
                (parts.length == 2 && !RecapCommandSyntax.CONFIRM.equals(parts[1]))) {
            throw new InvalidInput(InputProblem.UNEXPECTED_ARGUMENT);
        }
        var outcome =
                RecapCommandSyntax.COMPLETE.equals(parts[0]) ?
                        ExplorationSessions.Outcome.COMPLETED : ExplorationSessions.Outcome.ABANDONED;
        return new RecapCommand.CloseSession(outcome, parts.length == 2);
    }

    @NotNull
    private static Optional<String> optionalTextArgument(@NotNull String @NotNull [] parts)
    {
        if (parts.length == 2) {
            return Optional.of(parts[1]);
        }
        return Optional.empty();
    }

    @NotNull
    private static String requiredArgument(@NotNull String @NotNull [] parts, @NotNull InputProblem problem)
            throws InvalidInput
    {
        if (parts.length == 2) {
            return parts[1];
        }
        throw new InvalidInput(problem);
    }

    private static void requireNoArguments(@NotNull String @NotNull [] parts) throws InvalidInput
    {
        if (parts.length != 1) {
            throw new InvalidInput(InputProblem.UNEXPECTED_ARGUMENT);
        }
    }

    @NotNull
    private static RecapCommand parseReviewCommand(String @NotNull [] parts) throws InvalidInput
    {
        var decision = switch (parts[0]) {
            case RecapCommandSyntax.REVIEW -> StudyActivity.Decision.REVIEW;
            case RecapCommandSyntax.APPROVE -> StudyActivity.Decision.APPROVE;
            case RecapCommandSyntax.REJECT -> StudyActivity.Decision.REJECT;
            case RecapCommandSyntax.APPLY -> StudyActivity.Decision.APPLY;
            default -> throw new InvalidInput(InputProblem.INVALID_REVIEW);
        };

        if (decision == StudyActivity.Decision.REVIEW) {
            if (parts.length == 1) {
                return new RecapCommand.Review(
                        new StudyActivity.ReviewEnhancement(decision, ""));
            }
        }
        else if (parts.length == 2) {
            return new RecapCommand.Review(
                    new StudyActivity.ReviewEnhancement(decision, parts[1]));
        }
        throw new InvalidInput(InputProblem.INVALID_REVIEW);
    }

    @NotNull
    private static RecapCommand parseCheckpointCommand(@NotNull String @NotNull [] parts) throws InvalidInput
    {
        if (RecapCommandSyntax.SAVES.equals(parts[0]) ||
                RecapCommandSyntax.INSPECT.equals(parts[0]) ||
                RecapCommandSyntax.DELETE.equals(parts[0])) {
            return parseCheckpointManagement(parts);
        }
        return parseCheckpointRecovery(parts);
    }

    @NotNull
    private static RecapCommand parseCheckpointManagement(@NotNull String @NotNull [] parts) throws InvalidInput
    {
        if (RecapCommandSyntax.SAVES.equals(parts[0]) && parts.length == 1) {
            return new RecapCommand.ListSaves();
        }
        if (RecapCommandSyntax.INSPECT.equals(parts[0]) && parts.length == 2) {
            return new RecapCommand.Inspect(parts[1]);
        }
        if (RecapCommandSyntax.DELETE.equals(parts[0]) &&
                (parts.length == 2 ||
                        (parts.length == 3 && RecapCommandSyntax.CONFIRM.equals(parts[2])))) {
            return new RecapCommand.Delete(parts[1], parts.length == 3);
        }
        throw new InvalidInput(InputProblem.INVALID_CHECKPOINT);
    }

    @NotNull
    private static RecapCommand parseCheckpointRecovery(@NotNull String @NotNull [] parts) throws InvalidInput
    {
        if (parts.length == 4 &&
                RecapCommandSyntax.OUTER.equals(parts[0]) &&
                RecapCommandSyntax.WITHOUT_DRAFT.equals(parts[3]) &&
                isSessionNumber(parts[2])) {
            return new RecapCommand.Recover(
                    parts[1],
                    parseSessionNumber(parts[2]),
                    StudyCheckpoints.RecoveryMode.OUTER_WITHOUT_DRAFT);
        }
        if (parts.length == 3 && isSessionNumber(parts[2])) {
            var kind = switch (parts[0]) {
                case RecapCommandSyntax.REOPEN -> StudyCheckpoints.RecoveryMode.FRESH;
                case RecapCommandSyntax.RECOVER -> StudyCheckpoints.RecoveryMode.EXACT;
                case RecapCommandSyntax.OUTER -> StudyCheckpoints.RecoveryMode.OUTER;
                default -> throw new InvalidInput(InputProblem.INVALID_CHECKPOINT);
            };
            return new RecapCommand.Recover(
                    parts[1],
                    parseSessionNumber(parts[2]),
                    kind);
        }
        throw new InvalidInput(InputProblem.INVALID_CHECKPOINT);
    }

    @NotNull
    private static RecapCommand parseActionWithArgument(@NotNull ExplorationAction action, @NotNull String argument)
            throws InvalidInput
    {
        return switch (action) {
            case SHOW_SUGGESTIONS_SETTING -> switch (argument) {
                case RecapCommandSyntax.ON -> ExplorationAction.ENABLE_SUGGESTIONS;
                case RecapCommandSyntax.OFF -> ExplorationAction.DISABLE_SUGGESTIONS;
                default -> throw new InvalidInput(InputProblem.INVALID_SUGGESTIONS_SETTING);
            };
            case SHOW_DRAFT -> new StartDraft(argument);
            case SHOW_OBJECTIVE -> new RecapCommand.SetObjective(argument);
            case PREVIEW_RESTART -> {
                if (!RecapCommandSyntax.CONFIRM.equals(argument)) {
                    throw new InvalidInput(InputProblem.INVALID_RESTART);
                }
                yield ExplorationAction.CONFIRM_RESTART;
            }
            default -> throw new InvalidInput(InputProblem.UNEXPECTED_ARGUMENT);
        };
    }

    private static int sessionNumber(@NotNull String @NotNull [] parts) throws InvalidInput
    {
        if (parts.length != 2 || !isSessionNumber(parts[1])) {
            throw new InvalidInput(InputProblem.INVALID_SESSION);
        }
        return parseSessionNumber(parts[1]);
    }

    private static boolean isSessionNumber(@NotNull String token)
    {
        return SESSION_NUMBER.matcher(token)
                .matches();
    }

    private static int parseSessionNumber(@NotNull String token) throws InvalidInput
    {
        return parseNumber(token, InputProblem.INVALID_SESSION);
    }

    private static int parseNumber(@NotNull String token, @NotNull InputProblem problem) throws InvalidInput
    {
        try {
            return Integer.parseInt(token);
        }
        catch (NumberFormatException overflow) {
            throw new InvalidInput(problem);
        }
    }

    public enum InputProblem
    {

        BLANK_TOPIC,
        BLANK_REFERENCE,
        INVALID_SESSION,
        INVALID_CHECKPOINT,
        INVALID_RESTART,
        INVALID_REVIEW,
        MISSING_EDIT,
        MISSING_ANSWER,
        INVALID_SUGGESTIONS_SETTING,
        UNEXPECTED_ARGUMENT,
        INVALID_NUMBER
    }

    public static final class InvalidInput extends Exception
    {

        private static final long serialVersionUID = 1L;
        private final InputProblem problem;

        private InvalidInput(@NotNull InputProblem problem)
        {
            super(problem.name());
            this.problem = problem;
        }

        @NotNull
        public InputProblem problem()
        {
            return problem;
        }
    }

    /** Parse a raw input line. Only numbered selections depend on the current choices. */
    @NotNull
    private static RecapRequest parseRequest(
        @NotNull String line,
        @NotNull List<@NotNull NoteMatch> displayedMatches) throws InvalidInput
    {
        String command = line.stripLeading();
        if (command.startsWith(RecapCommandSyntax.REFERENCE_PREFIX)) {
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
        String value = line.substring(RecapCommandSyntax.REFERENCE_PREFIX.length());
        if (value.isBlank()) {
            throw new InvalidInput(InputProblem.BLANK_REFERENCE);
        }
        return new SelectNote(new NoteReference(value));
    }

    @NotNull
    private static SelectNote selectionByNumber(@NotNull String line, @NotNull List<@NotNull NoteMatch> displayedMatches)
            throws InvalidInput
    {
        int number = parseNumber(line, InputProblem.INVALID_NUMBER);
        if (!NumberedChoices.contains(number, displayedMatches.size())) {
            throw new InvalidInput(InputProblem.INVALID_NUMBER);
        }
        return new SelectNote(
                displayedMatches.get(number - 1)
                        .reference());
    }
}
