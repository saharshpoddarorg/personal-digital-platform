package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.cli.RecapCommand.ExplorationAction;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.RecapCommand.Lookup;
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
    static RecapCommand parse(@NotNull String line, @NotNull List<@NotNull NoteMatch> matches, boolean explore)
            throws InvalidInput
    {
        if (explore) {
            String[] parts = COMMAND_SEPARATOR.split(line.strip(), 2);
            switch (parts[0]) {
                case RecapCommandSyntax.REVIEW, RecapCommandSyntax.APPROVE,
                     RecapCommandSyntax.REJECT, RecapCommandSyntax.APPLY -> {
                    var decision = switch (parts[0]) {
                        case RecapCommandSyntax.REVIEW -> StudyActivity.Decision.REVIEW;
                        case RecapCommandSyntax.APPROVE -> StudyActivity.Decision.APPROVE;
                        case RecapCommandSyntax.REJECT -> StudyActivity.Decision.REJECT;
                        case RecapCommandSyntax.APPLY -> StudyActivity.Decision.APPLY;
                        default -> throw new InvalidInput(InputProblem.INVALID_REVIEW);
                    };
                    if (decision == StudyActivity.Decision.REVIEW ? parts.length != 1 : parts.length != 2) {
                        throw new InvalidInput(InputProblem.INVALID_REVIEW);
                    }
                    return new RecapCommand.Review(new StudyActivity.ReviewEnhancement(
                            decision, parts.length == 2 ? parts[1] : ""));
                }
                case RecapCommandSyntax.COMPLETE, RecapCommandSyntax.ABANDON -> {
                    if (parts.length == 2 && !parts[1].equals(RecapCommandSyntax.CONFIRM)) {
                        throw new InvalidInput(InputProblem.UNEXPECTED_ARGUMENT);
                    }
                    var outcome =
                            parts[0].equals(RecapCommandSyntax.COMPLETE) ?
                                    ExplorationSessions.Outcome.COMPLETED : ExplorationSessions.Outcome.ABANDONED;
                    return new RecapCommand.CloseSession(outcome, parts.length == 2);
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
            if (RecapCommandSyntax.PAUSE.equals(parts[0])) {
                return new RecapCommand.Pause(parts.length == 2 ? parts[1] : "");
            }
            if (RecapCommandSyntax.RESTORE.equals(parts[0])) {
                return new RecapCommand.Restore(parts.length == 2 ? parts[1] : "");
            }
            if (RecapCommandSyntax.DONE.equals(parts[0])) {
                if (parts.length != 1) {
                    throw new InvalidInput(InputProblem.UNEXPECTED_ARGUMENT);
                }
                return new RecapCommand.Done();
            }
            if (RecapCommandSyntax.SWITCH.equals(parts[0])) {
                return new SwitchSession(sessionNumber(parts));
            }
            if (RecapCommandSyntax.RESUME.equals(parts[0]) && parts.length == 2) {
                return new RecapCommand.ResumeRevision(sessionNumber(parts));
            }
            if (RecapCommandSyntax.ENHANCE.equals(parts[0])) {
                return new RecapCommand.Enhance(parts.length == 1 ? Optional.empty() : Optional.of(parts[1]));
            }
            if (RecapCommandSyntax.EDIT.equals(parts[0])) {
                if (parts.length == 1) {
                    throw new InvalidInput(InputProblem.MISSING_EDIT);
                }
                return new RecapCommand.EditEnhancement(parts[1]);
            }
            if (RecapCommandSyntax.ANSWER.equals(parts[0])) {
                if (parts.length == 1) {
                    throw new InvalidInput(InputProblem.MISSING_ANSWER);
                }
                return new RecapCommand.Answer(parts[1]);
            }
            var revision = RecapCommandSyntax.revisionAction(parts[0]);
            if (revision != null) {
                if (parts.length != 1) {
                    throw new InvalidInput(InputProblem.UNEXPECTED_ARGUMENT);
                }
                return revision;
            }
            var action = RecapCommandSyntax.explorationAction(parts[0]);
            if (action != null) {
                if (parts.length == 1) {
                    return action;
                }
                return parseActionWithArgument(action, parts[1]);
            }
        }
        // Unknown slash topics and opaque references retain the original input.
        return new Lookup(parseRequest(line, matches));
    }

    @NotNull
    private static RecapCommand parseCheckpointCommand(@NotNull String @NotNull [] parts) throws InvalidInput
    {
        if (parts.length == 1 && parts[0].equals(RecapCommandSyntax.SAVES)) {
            return new RecapCommand.ListSaves();
        }
        if (parts.length == 2 && parts[0].equals(RecapCommandSyntax.INSPECT)) {
            return new RecapCommand.Inspect(parts[1]);
        }
        if (parts[0].equals(RecapCommandSyntax.DELETE) &&
                (parts.length == 2 ||
                        (parts.length == 3 && parts[2].equals(RecapCommandSyntax.CONFIRM)))) {
            return new RecapCommand.Delete(parts[1], parts.length == 3);
        }
        if (parts.length == 4 && RecapCommandSyntax.OUTER.equals(parts[0])
                && RecapCommandSyntax.WITHOUT_DRAFT.equals(parts[3]) && SESSION_NUMBER.matcher(parts[2]).matches()) {
            return new RecapCommand.Recover(parts[1], parseNumber(parts[2], InputProblem.INVALID_SESSION),
                    StudyCheckpoints.RecoveryMode.OUTER_WITHOUT_DRAFT);
        }
        if (parts.length == 3 && SESSION_NUMBER.matcher(parts[2]).matches()) {
            var kind = switch (parts[0]) {
                case RecapCommandSyntax.REOPEN -> StudyCheckpoints.RecoveryMode.FRESH;
                case RecapCommandSyntax.RECOVER -> StudyCheckpoints.RecoveryMode.EXACT;
                case RecapCommandSyntax.OUTER -> StudyCheckpoints.RecoveryMode.OUTER;
                default -> throw new InvalidInput(InputProblem.INVALID_CHECKPOINT);
            };
            return new RecapCommand.Recover(parts[1], parseNumber(parts[2], InputProblem.INVALID_SESSION), kind);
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
        if (parts.length != 2 || !SESSION_NUMBER.matcher(parts[1]).matches()) {
            throw new InvalidInput(InputProblem.INVALID_SESSION);
        }
        return parseNumber(parts[1], InputProblem.INVALID_SESSION);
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

    enum InputProblem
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
