package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.RecapRequest;
import org.jetbrains.annotations.NotNull;

/** Typed input for the conversation, independent of command spellings. */
sealed interface RecapCommand
{
    record Checkpoint(boolean pause, @NotNull String name) implements RecapCommand
    {
    }

    record Submit(@NotNull RecapRequest request) implements RecapCommand
    {
    }

    record SwitchSession(int number) implements RecapCommand
    {
    }

    record StartDraft(@NotNull String text) implements RecapCommand
    {
    }

    record SetObjective(@NotNull String label) implements RecapCommand
    {
    }

    sealed interface Revision extends RecapCommand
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

    enum ExplorationAction implements RecapCommand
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
        SESSIONS,
        DONE
    }
}
