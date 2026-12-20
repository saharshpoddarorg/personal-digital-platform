package io.github.saharshpoddarorg.personaldigitalplatform.storage.markdown;

import io.github.saharshpoddarorg.personaldigitalplatform.recap.RevisionQuestion;
import io.github.saharshpoddarorg.personaldigitalplatform.text.LineEndings;
import org.jetbrains.annotations.NotNull;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

/** Reads the simple heading conventions used by the sample notes. */
public record MarkdownNote(@NotNull String filename, @NotNull List<@NotNull String> lines)
{

    private static final int LAST_QUESTION_HEADING_NUMBER = 3;
    private static final String TITLE_PREFIX = "# ";
    private static final String SECTION_PREFIX = "## ";
    private static final String RECAP_HEADING = SECTION_PREFIX + "Recap";
    private static final String QUESTION_HEADING_PREFIX = SECTION_PREFIX + "Question ";
    private static final String ANSWER_HEADING_PREFIX = SECTION_PREFIX + "Answer ";
    private static final Pattern LINE_BREAK_PATTERN = Pattern.compile("\\r\\n|[\\r\\n]");

    public MarkdownNote
    {
        lines = List.copyOf(lines);
    }

    @NotNull
    public String title()
    {
        return lines.stream()
                .filter(line -> line.startsWith(TITLE_PREFIX))
                .map(line -> line.substring(TITLE_PREFIX.length()).strip())
                .findFirst()
                .orElse(filename);
    }

    @NotNull
    public Optional<String> authoredRecap()
    {
        return sectionText(RECAP_HEADING);
    }

    @NotNull
    public List<@NotNull RevisionQuestion> revisionQuestions()
    {
        var questions = new ArrayList<RevisionQuestion>();
        for (int number = 1; number <= LAST_QUESTION_HEADING_NUMBER; number++) {
            var prompt = sectionText(QUESTION_HEADING_PREFIX + number);
            var guidance = sectionText(ANSWER_HEADING_PREFIX + number);
            if (prompt.isPresent() && guidance.isPresent()) {
                questions.add(new RevisionQuestion(prompt.get(), guidance.get()));
            }
        }
        return List.copyOf(questions);
    }

    @NotNull
    private Optional<String> sectionText(@NotNull String headingText)
    {
        int heading = lines.indexOf(headingText);
        if (heading < 0) {
            return Optional.empty();
        }
        int start = heading + 1;
        int end = nextSectionStart(start);
        return joinSectionWithoutOuterBlankLines(lines.subList(start, end));
    }

    /** Insert only the new text. Leave every existing byte and line ending in place. */
    @NotNull
    public String withAddition(@NotNull String original, @NotNull String addition)
    {
        validateAddition(addition);
        String newline = firstLineSeparator(original);
        int heading = lines.indexOf(RECAP_HEADING);
        if (heading < 0) {
            return original + newline + RECAP_HEADING + newline + addition + newline;
        }
        int offset = recapInsertionOffset(heading, original);
        return original.substring(0, offset) + newline + addition + original.substring(offset);
    }

    private void validateAddition(@NotNull String addition)
    {
        if (addition.isBlank() ||
                addition.codePoints()
                        .anyMatch(Character::isISOControl) ||
                !StandardCharsets.UTF_8.newEncoder()
                        .canEncode(addition) ||
                addition.startsWith(TITLE_PREFIX) ||
                addition.startsWith(SECTION_PREFIX)) {
            throw new IllegalArgumentException("Expected a single recap line");
        }
    }

    @NotNull
    private String firstLineSeparator(@NotNull String original)
    {
        var lineBreaks = LINE_BREAK_PATTERN.matcher(original);
        return lineBreaks.find() ? lineBreaks.group() : LineEndings.LF.separator();
    }

    private int recapInsertionOffset(int heading, @NotNull String original)
    {
        int end = nextSectionStart(heading + 1);
        while (end > heading + 1 && lines.get(end - 1).isBlank()) {
            end--;
        }
        var lineBreaks = LINE_BREAK_PATTERN.matcher(original);
        int offset = original.length();
        for (int line = 0; line < end; line++) {
            offset = lineBreaks.find() ? lineBreaks.start() : original.length();
        }
        return offset;
    }

    private int nextSectionStart(int start)
    {
        for (int end = start; end < lines.size(); end++) {
            String line = lines.get(end);
            if (line.startsWith(TITLE_PREFIX) || line.startsWith(SECTION_PREFIX)) {
                return end;
            }
        }
        return lines.size();
    }

    @NotNull
    private Optional<String> joinSectionWithoutOuterBlankLines(@NotNull List<@NotNull String> lines)
    {
        int start = 0;
        int end = lines.size();
        while (start < end && lines.get(start).isBlank()) {
            start++;
        }
        while (end > start && lines.get(end - 1).isBlank()) {
            end--;
        }

        if (start == end) {
            return Optional.empty();
        }
        return Optional.of(LineEndings.LF.join(lines.subList(start, end)));
    }
}
