package io.github.saharshpoddarorg.personaldigitalplatform.cli.command;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

public enum RevisionAction implements RevisionCommand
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

    @Nullable
    public static RevisionAction fromCommandToken(@NotNull String token)
    {
        return BY_COMMAND_TOKEN.get(token);
    }
}
