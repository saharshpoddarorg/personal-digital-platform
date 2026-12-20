package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.ExecutionMode;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/** Startup flags for a single CLI invocation. */
public record RecapOptions(@NotNull ExecutionMode mode, boolean explore)
{

    public static final String EXPLORE = "--explore";
    public static final String MODE_PREFIX = "--mode=";

    @NotNull
    public static Optional<RecapOptions> parse(@NotNull String @NotNull [] args)
    {
        boolean explore = false;
        ExecutionMode selected = null;
        for (String arg : args) {
            if (arg.equals(EXPLORE) && !explore) {
                explore = true;
            }
            else if (arg.startsWith(MODE_PREFIX) && selected == null) {
                try {
                    selected = ExecutionMode.valueOf(arg.substring(MODE_PREFIX.length()));
                }
                catch (IllegalArgumentException invalidMode) {
                    return Optional.empty();
                }
            }
            else {
                return Optional.empty();
            }
        }
        return Optional.of(
                new RecapOptions(
                        selected == null ? ExecutionMode.NON_AI : selected,
                        explore));
    }
}
