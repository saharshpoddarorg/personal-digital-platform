package io.github.saharshpoddarorg.personaldigitalplatform.text;

import org.jetbrains.annotations.NotNull;

import java.util.StringJoiner;
import java.util.regex.Pattern;

/** A line separator and operations that produce text in that format. */
public record LineEndings(@NotNull String separator)
{

    private static final Pattern LINE_BREAK_PATTERN = Pattern.compile("\r\n|[\r\n]");
    public static final LineEndings SYSTEM = new LineEndings(System.lineSeparator());
    public static final LineEndings LF = new LineEndings("\n");

    public LineEndings
    {
        if (!LINE_BREAK_PATTERN.matcher(separator)
                .matches()) {
            throw new IllegalArgumentException("Expected LF, CRLF or CR");
        }
    }

    /** Preserve indentation, empty lines and the presence of a final line break. */
    @NotNull
    public String normalize(@NotNull String text)
    {
        return LINE_BREAK_PATTERN.matcher(text)
                .replaceAll(separator);
    }

    @NotNull
    public String join(@NotNull String @NotNull ... lines)
    {
        return String.join(separator, lines);
    }

    @NotNull
    public String join(@NotNull Iterable<@NotNull String> lines)
    {
        return String.join(separator, lines);
    }

    @NotNull
    public StringJoiner newJoiner()
    {
        return new StringJoiner(separator);
    }
}
