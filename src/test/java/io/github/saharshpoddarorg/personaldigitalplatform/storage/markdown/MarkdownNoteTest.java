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
        var note = new MarkdownNote("example.md", content.lines().toList());
        assertTrue(note.authoredRecap().isEmpty());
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
    void recapCanEndAtEndOfFile()
    {
        var note = new MarkdownNote("example.md", List.of("## Recap", "Last line"));
        assertEquals(Optional.of("Last line"), note.authoredRecap());
    }
}
