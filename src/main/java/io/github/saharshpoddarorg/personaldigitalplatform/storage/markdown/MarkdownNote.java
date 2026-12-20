package io.github.saharshpoddarorg.personaldigitalplatform.storage.markdown;

import io.github.saharshpoddarorg.personaldigitalplatform.recap.RevisionQuestion;
import io.github.saharshpoddarorg.personaldigitalplatform.text.LineEndings;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Reads the simple heading conventions used by the sample notes. */
record MarkdownNote(@NotNull String filename, @NotNull List<@NotNull String> lines)
{

    private static final int LAST_QUESTION_HEADING_NUMBER = 3;
    private static final String TITLE_PREFIX = "# ";
    private static final String SECTION_PREFIX = "## ";
    private static final String RECAP_HEADING = SECTION_PREFIX + "Recap";
    private static final String QUESTION_HEADING_PREFIX = SECTION_PREFIX + "Question ";
    private static final String ANSWER_HEADING_PREFIX = SECTION_PREFIX + "Answer ";

    MarkdownNote
    {
        lines = List.copyOf(lines);
    }

    @NotNull
    String title()
    {
        return lines.stream()
                .filter(line -> line.startsWith(TITLE_PREFIX))
                .map(line -> line.substring(TITLE_PREFIX.length())
                        .strip())
                .findFirst()
                .orElse(filename);
    }

    @NotNull
    Optional<String> authoredRecap()
    {
        return sectionText(RECAP_HEADING);
    }

    @NotNull
    List<@NotNull RevisionQuestion> revisionQuestions()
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
    String withAddition(String original, String addition)
    {
        if (addition.isBlank() || addition.codePoints().anyMatch(Character::isISOControl) ||
                !java.nio.charset.StandardCharsets.UTF_8.newEncoder().canEncode(addition) ||
                addition.startsWith(TITLE_PREFIX) || addition.startsWith(SECTION_PREFIX)) {
            throw new IllegalArgumentException("Expected a single recap line");
        }
        var breaks = java.util.regex.Pattern.compile("\\r\\n|[\\r\\n]").matcher(original);
        String newline = breaks.find() ? breaks.group() : "\n";
        int heading = lines.indexOf(RECAP_HEADING);
        if (heading < 0) {
            return original + newline + RECAP_HEADING + newline + addition + newline;
        }
        int end = nextSectionStart(heading + 1);
        while (end > heading + 1 && lines.get(end - 1).isBlank()) {
            end--;
        }
        breaks.reset();
        int offset = 0;
        for (int line = 0; line < end; line++) {
            offset = breaks.find() ? breaks.start() : original.length();
        }
        return original.substring(0, offset) + newline + addition + original.substring(offset);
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
    private static Optional<String> joinSectionWithoutOuterBlankLines(@NotNull List<@NotNull String> lines)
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
