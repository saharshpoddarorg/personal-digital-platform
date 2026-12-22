package io.github.saharshpoddarorg.personaldigitalplatform.cli.output;

import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.RecapCommandSyntax;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.input.InputProblem;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.input.RecapOptions;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.recommendation.RecapSuggestion;
import io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.PauseFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.StudyCheckpoints;
import io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.codec.CheckpointBuffer;
import io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.codec.CheckpointFormat;
import io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.codec.CheckpointLimitExceeded;
import io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.codec.SessionUsage;
import io.github.saharshpoddarorg.personaldigitalplatform.study.session.DraftStartResult;
import io.github.saharshpoddarorg.personaldigitalplatform.text.LineEndings;
import io.github.saharshpoddarorg.personaldigitalplatform.workflow.ExecutionMode;
import org.jetbrains.annotations.NotNull;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/** Wording for command syntax, prompts and diagnostics. */
public final class RecapCliMessages
{

    private static final String PAUSE_CONFIRMATION = "Paused. Saved all sessions.";
    private static final String TECHNICAL_FAILURE = "Technical failure: ";
    private static final String REFERENCE_OPTION = " or " + RecapCommandSyntax.REFERENCE_PREFIX + "<id>: ";

    @NotNull
    public String usage()
    {
        return "Usage: [" + RecapOptions.EXPLORE + "] [" + RecapOptions.MODE_PREFIX
                + formatModes(EnumSet.allOf(ExecutionMode.class), "|") + "]";
    }

    @NotNull
    private String formatModes(@NotNull Set<@NotNull ExecutionMode> modes, @NotNull String separator)
    {
        return modes.stream()
                .sorted()
                .map(ExecutionMode::name)
                .collect(Collectors.joining(separator));
    }

    @NotNull
    public String executionMode(@NotNull ExecutionMode mode)
    {
        return "Execution: " + mode + " | Sample fixtures only";
    }

    @NotNull
    public String unsupportedMode(@NotNull ExecutionMode mode, @NotNull Set<@NotNull ExecutionMode> available)
    {
        String names = formatModes(available, ", ");
        String details =
                available.size() == 1 ?
                        "Only " + names + " is available." :
                        "Available modes: " + names + ".";
        return "Unsupported mode: " + mode + ". " + details;
    }

    @NotNull
    private String checkpointCommands()
    {
        return RecapCommandSyntax.SAVES + " lists saves. " + RecapCommandSyntax.INSPECT + " NAME checks sessions. "
                + RecapCommandSyntax.RECOVER + " NAME N restores one verified session. "
                + RecapCommandSyntax.OUTER + " NAME N branches at the enclosing revision. Append "
                + RecapCommandSyntax.WITHOUT_DRAFT + " to omit the draft from this branch. "
                + RecapCommandSyntax.REOPEN + " NAME N starts fresh at the current source without saved answers or drafts. "
                + RecapCommandSyntax.DELETE + " NAME explains removal.";
    }

    @NotNull
    public String pauseFailure(@NotNull PauseFailure failure)
    {
        String session = failure.sessionNumber() == 0 ? "Study " : "Session " + failure.sessionNumber() + " ";
        String reason = switch (failure.problem()) {
            case INVALID_NAME -> "Invalid name. Use 1-" + StudyCheckpoints.maximumNameLength()
                    + " ASCII letters, digits, _ or -.";
            case NAME_IN_USE -> "Name already in use. Choose a new name.";
            case SOURCE_CHANGED -> session + "source changed or missing. Restore the original material and retry.";
            case SOURCE_UNAVAILABLE -> session + "source unavailable. Check read access and retry.";
            case STORAGE -> "Check save storage, permissions and free space.";
        };
        return "Pause failed. " + reason + " Live work kept.";
    }

    @NotNull
    public String checkpointLimit(@NotNull CheckpointLimitExceeded failure)
    {
        String session = "Session " + failure.sessionNumber() + " ";
        String count = " exceeds " + CheckpointFormat.MAX_ITEMS + " entries.";
        String bytes = " exceeds 65535 modified UTF-8 bytes.";
        String reason = switch (failure.limit()) {
            case PAYLOAD -> payloadLimit(failure);
            case SESSIONS -> "The session list" + count;
            case PATH -> session + "navigation path" + count;
            case HISTORY -> session + "visit history" + count + " Going back keeps the history.";
            case SAMPLE_ROOT -> "The sample directory path" + bytes;
            case SOURCE_FIELD -> session + "source field" + bytes;
            case OBJECTIVE -> session + "objective" + bytes + " Shorten it with " + RecapCommandSyntax.OBJECTIVE + ".";
            case DRAFT -> session + "draft" + bytes + " In the preview use " + RecapCommandSyntax.EDIT + ".";
            case RESPONSE -> session + "response" + bytes;
            case SUBJECT -> session + "visit label" + bytes;
            case TOPIC -> session + "search topic" + bytes;
            case REFERENCE -> session + "note reference" + bytes;
        };
        return "Pause failed. " + reason + " Live work kept.";
    }

    @NotNull
    private String payloadLimit(@NotNull CheckpointLimitExceeded failure)
    {
        String message = "The checkpoint exceeds 1 MiB.";
        var usage = failure.usage();
        if (usage.isEmpty()) {
            return message;
        }
        var largest = usage.stream().max(Comparator.comparingLong(SessionUsage::bytes)).orElseThrow();
        long excess = failure.payloadBytes() - CheckpointBuffer.MAX_PAYLOAD_BYTES;
        message += " Over by " + excess + (excess == 1 ? " byte." : " bytes.")
                + " Session " + largest.sessionNumber() + " uses " + largest.bytes()
                + " bytes including " + largest.historyBytes() + " history bytes and " + largest.editableBytes()
                + " editable text bytes.";
        long history = usage.stream().mapToLong(SessionUsage::historyBytes).sum();
        if (history > CheckpointBuffer.MAX_PAYLOAD_BYTES) {
            return message + " History alone exceeds 1 MiB. Back keeps history. Preserve work before restarting.";
        }
        long editable = usage.stream().mapToLong(SessionUsage::editableBytes).sum();
        if (editable < excess) {
            return message + " Text edits alone cannot close the gap. Back can reduce the path but keeps history.";
        }
        var target = usage.stream().max(Comparator.comparingLong(SessionUsage::editableBytes)).orElseThrow();
        return message + " Shorten drafts, responses or objectives starting in session " + target.sessionNumber() + ".";
    }

    @NotNull
    public String checkpointNotice(@NotNull CheckpointNotice notice, @NotNull String directory)
    {
        return switch (notice) {
            case HELP -> RecapCommandSyntax.PAUSE + " NAME saves all sessions including drafts, history and current responses"
                    + " unencrypted in " + directory + " until manually deleted, then exits."
                    + " Use a new name each time."
                    + " Start with " + RecapCommandSyntax.RESTORE + " NAME to reopen. " + checkpointCommands();
            case DELETE_PREVIEW -> "Remove one saved file permanently with " + RecapCommandSyntax.DELETE
                    + " NAME " + RecapCommandSyntax.CONFIRM + ". Live sessions and backups remain.";
            case DELETED -> "Deleted the named checkpoint. Live sessions are unchanged.";
            case MANAGEMENT_FAILED -> "Checkpoint operation failed. Check name, scope and permissions.";
            case REOPENED -> "Opened current material as a fresh lookup. No saved work was imported.";
            case OUTER_WITHOUT_DRAFT -> "Returned to the enclosing revision as session 1 without importing a draft. Original save unchanged.";
            case OUTER_RECOVERED -> "Returned to the enclosing revision as session 1. History rebuilt from the retained path.";
            case RECOVERED -> "Recovered the selected session as session 1. Original save unchanged.";
            case RESTORE_TOO_LATE -> "Restore only at the start of a new exploration.";
            case PAUSED -> PAUSE_CONFIRMATION;
            case PAUSED_WITH_CLEANUP_WARNING ->
                    PAUSE_CONFIRMATION + " A temporary copy may remain in " + directory + ".";
            case PAUSE_UNAVAILABLE -> "Pause unavailable for this source or mode. Live work kept.";
            case PAUSE_FAILED -> "Pause failed. Could not prepare the checkpoint. Live work kept.";
            case RESTORE_FAILED -> "Restore failed. Check name, permissions, format and unchanged sample sources. Try "
                    + RecapCommandSyntax.INSPECT + " NAME.";
            case RESTORE_UNAVAILABLE -> "Restore unavailable for this source or mode.";
        };
    }

    @NotNull
    public String explorationHelp()
    {
        String navigation = "Exploration (in memory by default): " + RecapCommandSyntax.BACK +
                " returns, " + RecapCommandSyntax.REFRESH +
                " checks the current view, " + RecapCommandSyntax.HISTORY +
                " lists visits, " + RecapCommandSyntax.NEW +
                " starts fresh, " + RecapCommandSyntax.SESSIONS +
                " lists sessions, " + RecapCommandSyntax.SWITCH + " N returns to session N, " +
                RecapCommandSyntax.COMPLETE + " or " + RecapCommandSyntax.ABANDON
                + " previews closing this session, " + RecapCommandSyntax.DONE + " exits.";
        String drafts = RecapCommandSyntax.SHOW_DRAFT + " [text] shows or starts a draft, " +
                RecapCommandSyntax.DISCARD_DRAFT + " removes it. Unsaved drafts expire on exit." +
                " Access denial ends all sessions.";
        String objectives = RecapCommandSyntax.OBJECTIVE + " [text] shows or sets the objective. " +
                RecapCommandSyntax.RESTART + " previews a fresh start under that objective.";
        String revision = RecapCommandSyntax.REVISE + " starts a check on an open note. " +
                RecapCommandSyntax.RESUME + " returns to the nearest check after a detour. " +
                RecapCommandSyntax.RESUME + " N returns directly to the nearest check in session N.";
        String enhancement = RecapCommandSyntax.ENHANCE + " <text> previews an addition from a note or question. " +
                RecapCommandSyntax.ENHANCE + " opens your draft. " + RecapCommandSyntax.EDIT +
                " <text> replaces the addition. " + RecapCommandSyntax.REVIEW +
                " checks the source before approval. Application creates a separate Markdown copy.";
        return LineEndings.SYSTEM.join(navigation, drafts, objectives, revision, enhancement);
    }

    @NotNull
    public String draftStart(@NotNull DraftStartResult result, boolean canSave)
    {
        return switch (result) {
            case STARTED -> canSave ?
                    "Draft kept in this session. " + RecapCommandSyntax.PAUSE + " also saves it to disk." :
                    "Draft kept in this session only.";
            case NOTE_REQUIRED -> "Open a note before starting a draft.";
            case ALREADY_EXISTS -> "Draft unchanged. Review it with " + RecapCommandSyntax.SHOW_DRAFT +
                    " before using " + RecapCommandSyntax.DISCARD_DRAFT + ".";
        };
    }

    @NotNull
    public String suggestion(@NotNull RecapSuggestion suggestion)
    {
        String action = switch (suggestion.action()) {
            case EXPLAIN_IN_OWN_WORDS ->
                    "Explain this in your own words with " + RecapCommandSyntax.SHOW_DRAFT + " <text>.";
        };
        return "Suggestion: " + action + " " + suggestion.reason() + " Hide for this run with " +
                RecapCommandSyntax.SUGGESTIONS + " " + RecapCommandSyntax.OFF + ".";
    }

    @NotNull
    public String suggestionsSetting(boolean enabled)
    {
        String status = enabled ? RecapCommandSyntax.ON : RecapCommandSyntax.OFF;
        String toggle = enabled ? RecapCommandSyntax.OFF : RecapCommandSyntax.ON;
        return "Suggestions are " + status + " for this run. Use " + RecapCommandSyntax.SUGGESTIONS + " " + toggle +
                " to change this.";
    }

    @NotNull
    public String objective(@NotNull Optional<String> label)
    {
        return label.map(text -> "Objective: " + text)
                .orElse("No objective in this session.");
    }

    @NotNull
    public String restartPreview()
    {
        return "To clear this session's draft, choices, history and return path while keeping its objective, type " +
                RecapCommandSyntax.RESTART + " " + RecapCommandSyntax.CONFIRM + ".";
    }

    @NotNull
    public String restarted(int number)
    {
        return "Restarted session " + number + ".";
    }

    @NotNull
    public String noDraft()
    {
        return "No draft in this session.";
    }

    @NotNull
    public String draftDiscarded()
    {
        return "Draft discarded.";
    }

    @NotNull
    public String draftWarning()
    {
        return "The displayed note differs from your draft's original snapshot. Draft kept unchanged.";
    }

    @NotNull
    public String snapshotNotice()
    {
        return "Restored snapshot. Use " + RecapCommandSyntax.REFRESH + " to check the source.";
    }

    @NotNull
    public String nothingToRefresh()
    {
        return "Open a note or search first.";
    }

    @NotNull
    public String unchanged()
    {
        return "No change to the displayed result.";
    }

    @NotNull
    public String changed()
    {
        return "Result changed. Use " + RecapCommandSyntax.BACK + " to compare with the previous view.";
    }

    @NotNull
    public String refreshUnavailable()
    {
        return "Could not refresh. Keeping the previous snapshot.";
    }

    @NotNull
    public String activeSession(int number, int count)
    {
        return "Active session " + number + " of " + count + ".";
    }

    @NotNull
    public String topicPrompt()
    {
        return "Topic" + REFERENCE_OPTION;
    }

    @NotNull
    public String selectionPrompt()
    {
        return "Number, other topic" + REFERENCE_OPTION;
    }

    @NotNull
    public String otherTopicPrompt()
    {
        return "Other topic: ";
    }

    @NotNull
    public String inputError(@NotNull InputProblem problem)
    {
        return switch (problem) {
            case BLANK_TOPIC -> "Enter a non-blank topic.";
            case BLANK_REFERENCE -> "A note reference must not be blank.";
            case INVALID_SUGGESTIONS_SETTING -> "Use " + RecapCommandSyntax.SUGGESTIONS + " " +
                    RecapCommandSyntax.ON + " or " + RecapCommandSyntax.OFF + ".";
            case INVALID_REVIEW -> "Use " + RecapCommandSyntax.REVIEW + " then supply the displayed ID with a decision.";
            case MISSING_EDIT -> "Use " + RecapCommandSyntax.EDIT + " <replacement text>.";
            case MISSING_ANSWER -> "Use " + RecapCommandSyntax.ANSWER + " <text> or " + RecapCommandSyntax.REVEAL + ".";
            case INVALID_CHECKPOINT -> checkpointCommands();
            case INVALID_RESTART -> restartPreview();
            case INVALID_SESSION -> "Use " + RecapCommandSyntax.SWITCH + " N with a number from "
                    + RecapCommandSyntax.SESSIONS + ".";
            case UNEXPECTED_ARGUMENT -> "This command does not accept arguments.";
            case INVALID_NUMBER -> "Choose a listed number or enter another topic.";
        };
    }

    @NotNull
    public String unknownReference()
    {
        return "Unknown sample reference. Try again.";
    }

    @NotNull
    public String inputReadError()
    {
        return TECHNICAL_FAILURE + "Could not read terminal input.";
    }

    @NotNull
    public String accessError(@NotNull NoteAccessFailure failure)
    {
        if (failure.isAccessDenied()) {
            return "Access denied. This run has ended. Check permissions before restarting.";
        }
        String message = switch (failure.operation()) {
            case CHECK_ACCESS -> "Could not check access to ";
            case LIST_NOTES -> "Could not list sample notes in ";
            case READ_NOTE -> "Could not read ";
        };
        return TECHNICAL_FAILURE + message + failure.source();
    }
}
