package io.github.saharshpoddarorg.personaldigitalplatform.storage.markdown;

import io.github.saharshpoddarorg.personaldigitalplatform.recap.note.RevisionQuestion;
import io.github.saharshpoddarorg.personaldigitalplatform.text.LineEndings;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;

/** Reads the simple heading conventions used by the sample notes. */
public record MarkdownNote(@NotNull String filename, @NotNull List<@NotNull String> lines)
{

    private static final int LAST_QUESTION_HEADING_NUMBER = 3;
    private static final String TITLE_PREFIX = "# ";
    private static final String SECTION_PREFIX = "## ";
    public static final String RECAP_HEADING = SECTION_PREFIX + "Recap";
    private static final String QUESTION_HEADING_PREFIX = SECTION_PREFIX + "Question ";
    private static final String ANSWER_HEADING_PREFIX = SECTION_PREFIX + "Answer ";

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
        return new MarkdownRecapInsertion(this, original).insert(addition);
    }

    public boolean isSectionHeading(@NotNull String line)
    {
        return line.startsWith(TITLE_PREFIX) || line.startsWith(SECTION_PREFIX);
    }

    @NotNull
    public OptionalInt recapEndLine()
    {
        int heading = lines.indexOf(RECAP_HEADING);
        if (heading < 0) {
            return OptionalInt.empty();
        }
        int end = nextSectionStart(heading + 1);
        while (end > heading + 1 && lines.get(end - 1).isBlank()) {
            end--;
        }
        return OptionalInt.of(end);
    }

    private int nextSectionStart(int start)
    {
        for (int end = start; end < lines.size(); end++) {
            String line = lines.get(end);
            if (isSectionHeading(line)) {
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
