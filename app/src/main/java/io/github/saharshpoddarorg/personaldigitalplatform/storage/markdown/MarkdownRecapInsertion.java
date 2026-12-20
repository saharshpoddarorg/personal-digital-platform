package io.github.saharshpoddarorg.personaldigitalplatform.storage.markdown;

import io.github.saharshpoddarorg.personaldigitalplatform.text.LineEndings;
import org.jetbrains.annotations.NotNull;

import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

/** Locate a recap in parsed lines, then splice the original text without normalizing it. */
public final class MarkdownRecapInsertion
{

    private static final Pattern LINE_BREAK_PATTERN = Pattern.compile("\\r\\n|[\\r\\n]");

    @NotNull private final MarkdownNote note;
    @NotNull private final String original;

    public MarkdownRecapInsertion(@NotNull MarkdownNote note, @NotNull String original)
    {
        this.note = note;
        this.original = original;
    }

    @NotNull
    public String insert(@NotNull String addition)
    {
        validateAddition(addition);
        String newline = firstLineSeparator();
        var end = note.recapEndLine();
        if (end.isEmpty()) {
            return original + newline + MarkdownNote.RECAP_HEADING + newline + addition + newline;
        }
        int offset = recapInsertionOffset(end.getAsInt());
        return original.substring(0, offset) + newline + addition + original.substring(offset);
    }

    private void validateAddition(@NotNull String addition)
    {
        if (addition.isBlank() ||
                addition.codePoints()
                        .anyMatch(Character::isISOControl) ||
                !StandardCharsets.UTF_8.newEncoder()
                        .canEncode(addition) ||
                note.isSectionHeading(addition)) {
            throw new IllegalArgumentException("Expected a single recap line");
        }
    }

    @NotNull
    private String firstLineSeparator()
    {
        var lineBreaks = LINE_BREAK_PATTERN.matcher(original);
        if (lineBreaks.find()) {
            return lineBreaks.group();
        }
        return LineEndings.LF.separator();
    }

    private int recapInsertionOffset(int end)
    {
        var lineBreaks = LINE_BREAK_PATTERN.matcher(original);
        int offset = original.length();
        for (int line = 0; line < end; line++) {
            offset = lineBreaks.find() ? lineBreaks.start() : original.length();
        }
        return offset;
    }
}
