package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import org.jetbrains.annotations.NotNull;

import java.util.StringJoiner;

/** Joins terminal lines without changing line breaks inside supplied content. */
final class TerminalText
{

    private static final String LINE_SEPARATOR = System.lineSeparator();

    private TerminalText()
    {
    }

    @NotNull
    static StringJoiner newLineJoiner()
    {
        return new StringJoiner(LINE_SEPARATOR);
    }

    @NotNull
    static String joinLines(@NotNull String @NotNull ... lines)
    {
        return String.join(LINE_SEPARATOR, lines);
    }
}
