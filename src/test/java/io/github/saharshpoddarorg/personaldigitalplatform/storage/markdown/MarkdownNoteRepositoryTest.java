package io.github.saharshpoddarorg.personaldigitalplatform.storage.markdown;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteReference;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFileAttributeView;
import java.nio.file.attribute.PosixFilePermissions;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class MarkdownNoteRepositoryTest {
    @Test
    void blockedFileInspectionDoesNotLookLikeAnEmptySource(@TempDir Path directory) throws IOException {
        assumeTrue(Files.getFileAttributeView(directory, PosixFileAttributeView.class) != null);
        Path file = Files.writeString(directory.resolve("example.md"), "# Strategy");
        var repository = new MarkdownNoteRepository(directory);
        var original = Files.getPosixFilePermissions(directory);
        try {
            Files.setPosixFilePermissions(directory, PosixFilePermissions.fromString("r--------"));
            assumeTrue(Files.isReadable(directory) && !Files.isExecutable(directory),
                    "This user must be able to list entries but not inspect them");
            var search = assertThrows(NoteAccessFailure.class, () -> repository.find("strategy"));
            var lookup = assertThrows(NoteAccessFailure.class,
                    () -> repository.read(new NoteReference("example.md")));
            for (var failure : java.util.List.of(search, lookup)) {
                assertEquals(NoteAccessFailure.Operation.READ_NOTE, failure.operation());
                assertEquals(file.toString(), failure.source());
            }
        } finally {
            Files.setPosixFilePermissions(directory, original);
        }
    }
}
