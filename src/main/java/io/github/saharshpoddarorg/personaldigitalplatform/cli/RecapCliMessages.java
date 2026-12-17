package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.ExecutionMode;
import io.github.saharshpoddarorg.personaldigitalplatform.text.LineEndings;
import org.jetbrains.annotations.NotNull;

import java.util.EnumSet;
import java.util.Set;
import java.util.stream.Collectors;

/** Wording for command syntax, prompts and diagnostics. */
final class RecapCliMessages
{

    private static final String TECHNICAL_FAILURE = "Technical failure: ";
    private static final String REFERENCE_OPTION = " or " + RecapCommandSyntax.REFERENCE_PREFIX + "<id>: ";

    @NotNull
    String usage()
    {
        return "Usage: [" + RecapOptions.EXPLORE + "] [" + RecapOptions.MODE_PREFIX
                + formatModes(EnumSet.allOf(ExecutionMode.class), "|") + "]";
    }

    @NotNull
    private static String formatModes(@NotNull Set<@NotNull ExecutionMode> modes, @NotNull String separator)
    {
        return modes.stream()
                .sorted()
                .map(ExecutionMode::name)
                .collect(Collectors.joining(separator));
    }

    @NotNull
    String executionMode(@NotNull ExecutionMode mode)
    {
        return "Execution: " + mode + " | Sample fixtures only";
    }

    @NotNull
    String unsupportedMode(@NotNull ExecutionMode mode, @NotNull Set<@NotNull ExecutionMode> available)
    {
        String names = formatModes(available, ", ");
        String details = available.size() == 1
                ? "Only " + names + " is available."
                : "Available modes: " + names + ".";
        return "Unsupported mode: " + mode + ". " + details;
    }

    @NotNull
    String explorationHelp()
    {
        String navigation = "Exploration (in memory only): " + RecapCommandSyntax.ExplorationAction.BACK.token() +
                " returns, " + RecapCommandSyntax.ExplorationAction.REFRESH.token() +
                " checks the current view, " + RecapCommandSyntax.ExplorationAction.HISTORY.token() +
                " lists visits, " + RecapCommandSyntax.ExplorationAction.NEW.token() +
                " starts fresh, " + RecapCommandSyntax.ExplorationAction.SESSIONS.token() +
                " lists sessions, " + RecapCommandSyntax.SWITCH + " N returns to session N, " +
                RecapCommandSyntax.ExplorationAction.DONE.token() + " exits.";
        String drafts = RecapCommandSyntax.ExplorationAction.SHOW_DRAFT.token() + " [text] shows or starts a draft, " +
                RecapCommandSyntax.ExplorationAction.DISCARD_DRAFT.token() + " removes it. Drafts expire on exit.";
        return String.join(LineEndings.SYSTEM, navigation, drafts);
    }

    @NotNull
    String draftStart(@NotNull RecapSession.DraftStart result)
    {
        return switch (result) {
            case STARTED -> "Draft kept in this session only.";
            case NOTE_REQUIRED -> "Open a note before starting a draft.";
            case ALREADY_EXISTS -> "Draft unchanged. Review it with " + RecapCommandSyntax.ExplorationAction.SHOW_DRAFT.token() +
                    " before using " + RecapCommandSyntax.ExplorationAction.DISCARD_DRAFT.token() + ".";
        };
    }

    @NotNull
    String draftWarning()
    {
        return "The displayed note differs from your draft's original snapshot. Draft kept unchanged.";
    }

    @NotNull
    String snapshotNotice()
    {
        return "Restored snapshot. Use " + RecapCommandSyntax.ExplorationAction.REFRESH.token()
                + " to check the source.";
    }

    @NotNull
    String nothingToRefresh()
    {
        return "Open a note or search first.";
    }

    @NotNull
    String unchanged()
    {
        return "No change to the displayed result.";
    }

    @NotNull
    String changed()
    {
        return "Result changed. Use " + RecapCommandSyntax.ExplorationAction.BACK.token()
                + " to compare with the previous view.";
    }

    @NotNull
    String refreshUnavailable()
    {
        return "Could not refresh. Keeping the previous snapshot.";
    }

    @NotNull
    String activeSession(int number, int count)
    {
        return "Active session " + number + " of " + count + ".";
    }

    @NotNull
    String topicPrompt()
    {
        return "Topic" + REFERENCE_OPTION;
    }

    @NotNull
    String selectionPrompt()
    {
        return "Number, other topic" + REFERENCE_OPTION;
    }

    @NotNull
    String otherTopicPrompt()
    {
        return "Other topic: ";
    }

    @NotNull
    String inputError(@NotNull RecapCommandSyntax.InputProblem problem)
    {
        return switch (problem) {
            case BLANK_TOPIC -> "Enter a non-blank topic.";
            case BLANK_REFERENCE -> "A note reference must not be blank.";
            case INVALID_SESSION -> "Use " + RecapCommandSyntax.SWITCH + " N with a number from "
                    + RecapCommandSyntax.ExplorationAction.SESSIONS.token() + ".";
            case INVALID_NUMBER -> "Choose a listed number or enter another topic.";
        };
    }

    @NotNull
    String unknownReference()
    {
        return "Unknown sample reference. Try again.";
    }

    @NotNull
    String inputReadError()
    {
        return TECHNICAL_FAILURE + "Could not read terminal input.";
    }

    @NotNull
    String accessError(@NotNull NoteAccessFailure failure)
    {
        String message = switch (failure.operation()) {
            case LIST_NOTES -> "Could not list sample notes in ";
            case READ_NOTE -> "Could not read ";
        };
        return TECHNICAL_FAILURE + message + failure.source();
    }
}
