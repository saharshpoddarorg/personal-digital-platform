package io.github.saharshpoddarorg.personaldigitalplatform.storage.markdown;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MarkdownNoteTest
{

    @Test
    void missingTopLevelHeadingFallsBackToFilename()
    {
        var note = new MarkdownNote("fallback.md", List.of("## Details", "Body"));
        assertEquals("fallback.md", note.title());
    }

    @ParameterizedTest
    @ValueSource(strings = {"# Title", "## Recap", "## Recap\n \n\t", "## Recap\n## Next\nExcluded"})
    void absentOrEmptySectionsHaveNoAuthoredRecap(String content)
    {
        var note = new MarkdownNote("example.md", content.lines()
                .toList());
        assertTrue(note.authoredRecap()
                .isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"# New title", "## Related", "## Recap"})
    void firstRecapPreservesNestedHeadingsAndInternalSpacing(String nextHeading)
    {
        var note = new MarkdownNote("example.md", List.of(
                "## Recap", "", "  First", "", "### Detail", "Last  ", " ", nextHeading, "Excluded"));
        assertEquals(Optional.of("  First\n\n### Detail\nLast  "), note.authoredRecap());
    }

    @Test
    void authoredChecksPairByNumberAndIgnoreIncompleteAndOutOfRangeSections()
    {
        var note = new MarkdownNote("example.md", List.of(
                "## Recap", "Summary", "## Question 1", "Missing key",
                "## Question 2", "Prompt", "## Answer 2", "One", "", "Two",
                "## Question 3", " ", "## Answer 3", "Missing prompt",
                "## Question 4", "Extra", "## Answer 4", "Extra key"));
        assertEquals(Optional.of("Summary"), note.authoredRecap());
        var questions = note.revisionQuestions();
        assertEquals(1, questions.size());
        assertEquals("Prompt", questions.getFirst()
                .prompt());
        assertEquals("One\n\nTwo", questions.getFirst()
                .guidance());
    }

    @Test
    void recapCanEndAtEndOfFile()
    {
        var note = new MarkdownNote("example.md", List.of("## Recap", "Last line"));
        assertEquals(Optional.of("Last line"), note.authoredRecap());
    }

    @Test
    void recapAdditionPreservesCrLfAndExistingContent()
    {
        String original = "# Title\r\n## Recap\r\nExisting\r\n \r\n## Next\r\nBody\r\n";
        var note = new MarkdownNote("example.md", original.lines()
                .toList());

        assertEquals(
                "# Title\r\n## Recap\r\nExisting\r\nAddition\r\n \r\n## Next\r\nBody\r\n",
                note.withAddition(original, "Addition"));
    }

    @Test
    void recapAdditionUsesExistingSeparatorWhenAddingSection()
    {
        String original = "# Title\r\nBody";
        var note = new MarkdownNote("example.md", original.lines()
                .toList());

        assertEquals(
                "# Title\r\nBody\r\n## Recap\r\nAddition\r\n",
                note.withAddition(original, "Addition"));
    }

    @Test
    void recapAdditionDefaultsToLfWhenOriginalHasNoLineBreak()
    {
        String original = "# Title";
        var note = new MarkdownNote("example.md", List.of(original));

        assertEquals(
                "# Title\n## Recap\nAddition\n",
                note.withAddition(original, "Addition"));
    }
}
