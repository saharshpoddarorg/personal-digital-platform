package io.github.saharshpoddarorg.personaldigitalplatform.cli.input;

import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.AnswerCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.CloseSessionCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.DoneCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.EditEnhancementCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.EnhanceCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.ExplorationAction;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.LookupCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.NumberedChoices;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.PauseCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.RecapCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.RecapCommandSyntax;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.RestoreStudyCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.ResumeRevisionCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.ReviewEnhancementCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.RevisionAction;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.SetObjectiveCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.StartDraftCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.SwitchSessionCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.NoteReference;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteMatch;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.request.RecapRequest;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.request.SearchNotes;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.request.SelectNote;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.ReviewDecision;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.ReviewEnhancement;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.SessionOutcome;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

/** Parses one line against the choices displayed for this prompt. */
public final class RecapCommandParser
{

    private static final Pattern COMMAND_SEPARATOR = Pattern.compile("\\p{javaWhitespace}+");

    private RecapCommandParser()
    {
    }

    @NotNull
    public static RecapCommand parse(@NotNull String line, @NotNull List<@NotNull NoteMatch> matches, boolean explore)
            throws InvalidInput
    {
        if (!explore) {
            return new LookupCommand(parseRequest(line, matches));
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
                return new CheckpointCommandParser(COMMAND_SEPARATOR.split(line.strip())).parse();
            }
            case RecapCommandSyntax.PAUSE,
                 RecapCommandSyntax.RESTORE,
                 RecapCommandSyntax.DONE,
                 RecapCommandSyntax.SWITCH -> {
                return parseLifecycleCommand(parts);
            }
        }

        return parseActionOrLookup(line, matches, parts);
    }

    @NotNull
    private static RecapCommand parseLifecycleCommand(@NotNull String @NotNull [] parts) throws InvalidInput
    {
        return switch (parts[0]) {
            case RecapCommandSyntax.PAUSE -> new PauseCommand(optionalTextArgument(parts).orElse(""));
            case RecapCommandSyntax.RESTORE -> new RestoreStudyCommand(optionalTextArgument(parts).orElse(""));
            case RecapCommandSyntax.DONE -> {
                requireNoArguments(parts);
                yield new DoneCommand();
            }
            case RecapCommandSyntax.SWITCH -> new SwitchSessionCommand(sessionNumber(parts));
            default -> throw new InvalidInput(InputProblem.UNEXPECTED_ARGUMENT);
        };
    }

    @NotNull
    private static RecapCommand parseActionOrLookup(
            @NotNull String line,
            @NotNull List<@NotNull NoteMatch> matches,
            @NotNull String @NotNull [] parts) throws InvalidInput
    {
        if (RecapCommandSyntax.RESUME.equals(parts[0]) && parts.length == 2) {
            return new ResumeRevisionCommand(sessionNumber(parts));
        }
        switch (parts[0]) {
            case RecapCommandSyntax.ENHANCE -> {
                return new EnhanceCommand(optionalTextArgument(parts));
            }
            case RecapCommandSyntax.EDIT -> {
                return new EditEnhancementCommand(requiredArgument(parts, InputProblem.MISSING_EDIT));
            }
            case RecapCommandSyntax.ANSWER -> {
                return new AnswerCommand(requiredArgument(parts, InputProblem.MISSING_ANSWER));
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
        return new LookupCommand(parseRequest(line, matches));
    }

    @NotNull
    private static RecapCommand parseCloseSession(@NotNull String @NotNull [] parts) throws InvalidInput
    {
        if (parts.length == 2 && !RecapCommandSyntax.CONFIRM.equals(parts[1])) {
            throw new InvalidInput(InputProblem.UNEXPECTED_ARGUMENT);
        }
        var outcome =
                RecapCommandSyntax.COMPLETE.equals(parts[0]) ?
                        SessionOutcome.COMPLETED : SessionOutcome.ABANDONED;
        return new CloseSessionCommand(outcome, parts.length == 2);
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
            case RecapCommandSyntax.REVIEW -> ReviewDecision.REVIEW;
            case RecapCommandSyntax.APPROVE -> ReviewDecision.APPROVE;
            case RecapCommandSyntax.REJECT -> ReviewDecision.REJECT;
            case RecapCommandSyntax.APPLY -> ReviewDecision.APPLY;
            default -> throw new InvalidInput(InputProblem.INVALID_REVIEW);
        };

        if (decision == ReviewDecision.REVIEW) {
            if (parts.length == 1) {
                return new ReviewEnhancementCommand(
                        new ReviewEnhancement(decision, ""));
            }
        }
        else if (parts.length == 2) {
            return new ReviewEnhancementCommand(
                    new ReviewEnhancement(decision, parts[1]));
        }
        throw new InvalidInput(InputProblem.INVALID_REVIEW);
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
            case SHOW_DRAFT -> new StartDraftCommand(argument);
            case SHOW_OBJECTIVE -> new SetObjectiveCommand(argument);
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
        if (parts.length != 2 || !CommandNumber.SESSION.matches(parts[1])) {
            throw new InvalidInput(InputProblem.INVALID_SESSION);
        }
        return CommandNumber.SESSION.parse(parts[1]);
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
        if (!displayedMatches.isEmpty() && CommandNumber.SELECTION.matches(token)) {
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
        int number = CommandNumber.SELECTION.parse(line);
        if (!NumberedChoices.contains(number, displayedMatches.size())) {
            throw new InvalidInput(InputProblem.INVALID_NUMBER);
        }
        return new SelectNote(
                displayedMatches.get(number - 1)
                        .reference());
    }
}
