package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.RecapRequest;
import io.github.saharshpoddarorg.personaldigitalplatform.study.ExplorationSessions;
import io.github.saharshpoddarorg.personaldigitalplatform.study.StudyActivity;
import io.github.saharshpoddarorg.personaldigitalplatform.study.StudyCheckpoints;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/** Typed input for the conversation, independent of command spellings. */
sealed interface RecapCommand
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
        RESUME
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
        SESSIONS
    }
}
