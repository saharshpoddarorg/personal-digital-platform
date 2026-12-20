package io.github.saharshpoddarorg.personaldigitalplatform.storage.markdown;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteAccessOperation;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteMatch;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteReference;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFileAttributeView;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class MarkdownNoteRepositoryTest
{

    @Test
    void blankTopicFailsBeforeReadingTheDirectory(@TempDir Path directory)
    {
        var repository = new MarkdownNoteRepository(directory.resolve("missing"));

        assertThrows(IllegalArgumentException.class, () -> repository.find("  "));
    }

    @Test
    void searchOrdersTopLevelFilesByPathAndLookupStaysWithinTheListing(@TempDir Path directory)
            throws IOException, NoteAccessFailure
    {
        Files.writeString(directory.resolve("b.md"), "# Topic A");
        Files.writeString(directory.resolve("a.md"), "# Topic B");
        var nested = Files.createDirectory(directory.resolve("folder.md"));
        Files.writeString(nested.resolve("nested.md"), "# Topic C");
        var repository = new MarkdownNoteRepository(directory);

        var titles = repository.find(" TOPIC ")
                .stream()
                .map(NoteMatch::title)
                .toList();
        assertEquals(List.of("Topic B", "Topic A"), titles);
        assertEquals(Optional.empty(), repository.read(new NoteReference("folder.md/nested.md")));
    }

    @Test
    void searchAndLookupRequireTheLowercaseMarkdownSuffix(@TempDir Path directory)
            throws IOException, NoteAccessFailure
    {
        var repository = new MarkdownNoteRepository(directory);
        var expected = new NoteReference("example.md");
        for (String name : List.of(expected.value(), "upper.MD", "backup.md.txt", "nomd")) {
            Files.writeString(directory.resolve(name), "# Strategy");
            var reference = new NoteReference(name);
            assertEquals(expected.equals(reference), repository.read(reference)
                    .isPresent(), name);
        }

        var matches = repository.find("strategy");
        assertEquals(1, matches.size());
        assertEquals(expected, matches.getFirst()
                .reference());
    }

    @Test
    void blockedFileInspectionDoesNotLookLikeAnEmptySource(@TempDir Path directory)
            throws IOException, NoteAccessFailure
    {
        assumeTrue(Files.getFileAttributeView(directory, PosixFileAttributeView.class) != null);
        Path file = Files.writeString(directory.resolve("example.md"), "# Strategy");
        var repository = new MarkdownNoteRepository(directory);
        var original = Files.getPosixFilePermissions(directory);
        try {
            Files.setPosixFilePermissions(directory, PosixFilePermissions.fromString("r--------"));
            assumeTrue(Files.isReadable(directory) && !Files.isExecutable(directory),
                    "This user must be able to list entries but not inspect them");
            assertEquals(Optional.empty(), repository.read(new NoteReference("missing.md")));
            var search = assertThrows(NoteAccessFailure.class, () -> repository.find("strategy"));
            var lookup = assertThrows(NoteAccessFailure.class,
                    () -> repository.read(new NoteReference("example.md")));
            for (var failure : List.of(search, lookup)) {
                assertEquals(NoteAccessOperation.READ_NOTE, failure.operation());
                assertEquals(file.toString(), failure.source());
                assertTrue(failure.isAccessDenied());
            }
        }
        finally {
            Files.setPosixFilePermissions(directory, original);
        }
    }
}
