package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.RecapRequest;
import io.github.saharshpoddarorg.personaldigitalplatform.study.ExplorationSessions;
import io.github.saharshpoddarorg.personaldigitalplatform.study.StudyActivity;
import io.github.saharshpoddarorg.personaldigitalplatform.study.StudyCheckpoints;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.Optional;

/** Typed commands produced from interactive input. */
public sealed interface RecapCommand
{

    record Pause(@NotNull String name) implements RecapCommand
    {
    }

    sealed interface Recovery extends RecapCommand
    {
    }

    record Recover(@NotNull String name, int number, @NotNull StudyCheckpoints.RecoveryMode kind) implements Recovery
    {
    }

    sealed interface CheckpointManagement extends RecapCommand
    {
    }

    record ListSaves() implements CheckpointManagement
    {
    }

    record Inspect(@NotNull String name) implements CheckpointManagement
    {
    }

    record Delete(@NotNull String name, boolean confirmed) implements CheckpointManagement
    {
    }

    record Restore(@NotNull String name) implements Recovery
    {
    }

    record Lookup(@NotNull RecapRequest request) implements RecapCommand
    {
    }

    record Done() implements RecapCommand
    {
    }

    sealed interface Exploration extends RecapCommand
    {
    }

    record CloseSession(@NotNull ExplorationSessions.Outcome outcome, boolean confirmed) implements Exploration
    {
    }

    record ResumeRevision(int number) implements Exploration
    {
    }

    record SwitchSession(int number) implements Exploration
    {
    }

    record Review(@NotNull StudyActivity.ReviewEnhancement request) implements Exploration
    {
    }

    record Enhance(@NotNull Optional<String> addition) implements Exploration
    {
    }

    record EditEnhancement(@NotNull String addition) implements Exploration
    {
    }

    record StartDraft(@NotNull String text) implements Exploration
    {
    }

    record SetObjective(@NotNull String label) implements Exploration
    {
    }

    sealed interface Revision extends Exploration
    {
    }

    record Answer(@NotNull String text) implements Revision
    {
    }

    enum RevisionAction implements Revision
    {

        REVISE,
        REVEAL,
        NEXT,
        SKIP,
        RECAP,
        RESUME;

        private static final Map<String, RevisionAction> BY_COMMAND_TOKEN = Map.of(
                RecapCommandSyntax.REVISE, REVISE,
                RecapCommandSyntax.REVEAL, REVEAL,
                RecapCommandSyntax.NEXT, NEXT,
                RecapCommandSyntax.SKIP, SKIP,
                RecapCommandSyntax.RECAP, RECAP,
                RecapCommandSyntax.RESUME, RESUME);

        @Nullable static RevisionAction fromCommandToken(String token)
        {
            return BY_COMMAND_TOKEN.get(token);
        }
    }

    enum ExplorationAction implements Exploration
    {

        SHOW_SUGGESTIONS_SETTING,
        ENABLE_SUGGESTIONS,
        DISABLE_SUGGESTIONS,
        SHOW_OBJECTIVE,
        PREVIEW_RESTART,
        CONFIRM_RESTART,
        SHOW_DRAFT,
        DISCARD_DRAFT,
        REFRESH,
        BACK,
        HISTORY,
        NEW,
        SESSIONS;

        private static final Map<String, ExplorationAction> BY_COMMAND_TOKEN = Map.ofEntries(
                Map.entry(RecapCommandSyntax.SUGGESTIONS, SHOW_SUGGESTIONS_SETTING),
                Map.entry(RecapCommandSyntax.OBJECTIVE, SHOW_OBJECTIVE),
                Map.entry(RecapCommandSyntax.RESTART, PREVIEW_RESTART),
                Map.entry(RecapCommandSyntax.SHOW_DRAFT, SHOW_DRAFT),
                Map.entry(RecapCommandSyntax.DISCARD_DRAFT, DISCARD_DRAFT),
                Map.entry(RecapCommandSyntax.REFRESH, REFRESH),
                Map.entry(RecapCommandSyntax.BACK, BACK),
                Map.entry(RecapCommandSyntax.HISTORY, HISTORY),
                Map.entry(RecapCommandSyntax.NEW, NEW),
                Map.entry(RecapCommandSyntax.SESSIONS, SESSIONS));

        static ExplorationAction fromCommandToken(String token)
        {
            return BY_COMMAND_TOKEN.get(token);
        }
    }
}
