package io.github.saharshpoddarorg.personaldigitalplatform.cli.command;

import org.jetbrains.annotations.NotNull;

/** One-based CLI numbering for note choices and sessions. */
public final class NumberedChoices
{

    private static final String SEPARATOR = ". ";

    private NumberedChoices()
    {
    }

    public static boolean contains(int number, int count)
    {
        return number >= 1 && number <= count;
    }

    @NotNull
    public static String label(int number, @NotNull String title)
    {
        // Decimal concatenation keeps the ASCII digits the parser accepts in every locale.
        return number + SEPARATOR + title;
    }
}
