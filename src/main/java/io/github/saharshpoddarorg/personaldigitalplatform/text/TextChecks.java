package io.github.saharshpoddarorg.personaldigitalplatform.text;

import org.jetbrains.annotations.NotNull;

/** Preconditions that preserve the caller's text, including surrounding whitespace. */
public final class TextChecks
{

    private TextChecks()
    {
    }

    /**
     * @throws NullPointerException if the value is null
     * @throws IllegalArgumentException if the value is empty or all whitespace
     */
    @NotNull
    public static String requireNonBlank(@NotNull String value, @NotNull String message)
    {
        if (value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value;
    }
}
