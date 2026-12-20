package io.github.saharshpoddarorg.personaldigitalplatform.cli.command;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

public enum ExplorationAction implements ExplorationCommand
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

    @Nullable
    public static ExplorationAction fromCommandToken(@NotNull String token)
    {
        return BY_COMMAND_TOKEN.get(token);
    }
}
