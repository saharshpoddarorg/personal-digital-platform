package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.RecapRequest;
import org.jetbrains.annotations.NotNull;

/** Typed input for the conversation, independent of command spellings. */
sealed interface RecapCommand
{
    record Lookup(@NotNull RecapRequest request) implements RecapCommand
    {
    }

    record Done() implements RecapCommand
    {
    }

    sealed interface Exploration extends RecapCommand
    {
    }

    record SwitchSession(int number) implements Exploration
    {
    }

    record StartDraft(@NotNull String text) implements Exploration
    {
    }

    record SetObjective(@NotNull String label) implements Exploration
    {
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
