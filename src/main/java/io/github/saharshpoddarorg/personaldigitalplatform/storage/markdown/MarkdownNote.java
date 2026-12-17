package io.github.saharshpoddarorg.personaldigitalplatform.storage.markdown;

import io.github.saharshpoddarorg.personaldigitalplatform.revision.GuidedRevision;
import io.github.saharshpoddarorg.personaldigitalplatform.revision.RevisionQuestion;
import io.github.saharshpoddarorg.personaldigitalplatform.text.LineEndings;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Reads the simple heading conventions used by the sample notes. */
record MarkdownNote(@NotNull String filename, @NotNull List<@NotNull String> lines)
{

    private static final String TITLE_PREFIX = "# ";
    private static final String SECTION_PREFIX = "## ";
    private static final String RECAP_HEADING = SECTION_PREFIX + "Recap";

    MarkdownNote
    {
        lines = List.copyOf(lines);
    }

    @NotNull
    String title()
    {
        return lines.stream()
                .filter(line -> line.startsWith(TITLE_PREFIX))
                .map(line -> line.substring(TITLE_PREFIX.length()).strip())
                .findFirst()
                .orElse(filename);
    }

    @NotNull
    Optional<String> authoredRecap()
    {
        return section(RECAP_HEADING);
    }

    @NotNull
    List<@NotNull RevisionQuestion> revisionQuestions()
    {
        var questions = new ArrayList<RevisionQuestion>();
        for (int number = 1; number <= GuidedRevision.MAX_QUESTIONS; number++) {
            var prompt = section(SECTION_PREFIX + "Question " + number);
            var guidance = section(SECTION_PREFIX + "Answer " + number);
            if (prompt.isPresent() && guidance.isPresent()) {
                questions.add(new RevisionQuestion(prompt.get(), guidance.get()));
            }
        }
        return List.copyOf(questions);
    }

    @NotNull
    private Optional<String> section(@NotNull String name)
    {
        int heading = lines.indexOf(name);
        if (heading < 0) {
            return Optional.empty();
        }
        int start = heading + 1;
        int end = nextSectionStart(start);
        return trimBlankLines(lines.subList(start, end));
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
    private static Optional<String> trimBlankLines(@NotNull List<@NotNull String> lines)
    {
        int start = 0;
        int end = lines.size();
        while (start < end && lines.get(start).isBlank()) {
            start++;
        }
        while (end > start && lines.get(end - 1).isBlank()) {
            end--;
        }
        return start == end ? Optional.empty() : Optional.of(LineEndings.LF.join(lines.subList(start, end)));
    }
}
