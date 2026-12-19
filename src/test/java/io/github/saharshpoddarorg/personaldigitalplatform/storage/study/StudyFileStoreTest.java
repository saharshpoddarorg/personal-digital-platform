package io.github.saharshpoddarorg.personaldigitalplatform.storage.study;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteAccessFailure;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StudyFileStoreTest
{

    @Test
    void acceptsUpToFortyEightAsciiCharacters() throws IOException
    {
        StudyFileStore.validateName("a".repeat(48));
        assertThrows(IOException.class, () -> StudyFileStore.validateName("a".repeat(49)));
        assertThrows(IOException.class, () -> StudyFileStore.validateName("café"));
    }

    @TempDir
    private Path directory;

    @Test
    void bareRelativeDirectoryHasAParentAndFilesystemRootIsRejected() throws IOException, NoteAccessFailure
    {
        var path = Path.of("test-saves-" + java.util.UUID.randomUUID());
        var store = new StudyFileStore(path, 4);
        try {
            store.save("relative", new byte[]{1}, () -> {});
            assertArrayEquals(new byte[]{1}, store.read("relative"));
        }
        finally {
            Files.deleteIfExists(path.resolve("relative.study"));
            Files.deleteIfExists(path);
        }
        assertThrows(IllegalArgumentException.class, () -> new StudyFileStore(directory.getRoot(), 4));
    }

    @Test
    void cleanupFailureCannotTurnPublicationIntoFailureOrHideTheOriginalError()
            throws IOException, NoteAccessFailure
    {
        var cleanupError = new IOException("cleanup");
        var store = new StudyFileStore(directory.resolve("saves"), 4, file -> {
            throw cleanupError;
        });
        var result = store.save("one", new byte[]{1}, () -> {});
        assertEquals(StudyFileStore.SaveResult.PUBLISHED_WITH_CLEANUP_WARNING, result);
        assertArrayEquals(new byte[]{1}, store.read("one"));

        var original = new IOException("changed");
        var failure = assertThrows(IOException.class, () -> store.save("two", new byte[]{2}, () -> {
            throw original;
        }));
        assertSame(original, failure);
        assertSame(cleanupError, failure.getSuppressed()[0]);
    }

    @Test
    void denialJustBeforePublicationLeavesNoFile() throws IOException
    {
        Path saves = directory.resolve("saves");
        var store = new StudyFileStore(saves, 4);
        var denial = new NoteAccessFailure(NoteAccessFailure.Operation.CHECK_ACCESS, "test",
                NoteAccessFailure.Reason.ACCESS_DENIED, new SecurityException());

        var failure = assertThrows(NoteAccessFailure.class, () -> store.save("one", new byte[4], () -> {
            throw denial;
        }));

        assertSame(denial, failure);
        try (var files = Files.list(saves)) {
            assertEquals(0, files.count());
        }
    }

    @Test
    void deleteRechecksTheContentsBeforeRequestingPermission() throws IOException, NoteAccessFailure
    {
        var store = new StudyFileStore(directory.resolve("saves"), 4);
        byte[] current = {1};
        store.save("one", current, () -> {});

        assertThrows(IOException.class, () -> store.delete("one", new byte[]{2}, () -> {
            throw new AssertionError("A changed file must fail before the callback");
        }));
        assertArrayEquals(current, store.read("one"));
    }

    @Test
    void denialJustBeforeDeletionLeavesTheSaveIntact() throws IOException, NoteAccessFailure
    {
        var store = new StudyFileStore(directory.resolve("saves"), 4);
        byte[] contents = {1};
        store.save("one", contents, () -> {});
        var denial = new NoteAccessFailure(NoteAccessFailure.Operation.CHECK_ACCESS, "test",
                NoteAccessFailure.Reason.ACCESS_DENIED, new SecurityException());

        var failure = assertThrows(NoteAccessFailure.class, () -> store.delete("one", contents, () -> {
            throw denial;
        }));

        assertSame(denial, failure);
        assertArrayEquals(contents, store.read("one"));
    }

    @Test
    void sizeLimitAppliesToBothWritesAndReads() throws IOException, NoteAccessFailure
    {
        Path saves = directory.resolve("saves");
        var store = new StudyFileStore(saves, 4);
        byte[] data = {1, 2, 3, 4};
        store.save("one", data, () -> {});
        assertArrayEquals(data, store.read("one"));
        assertThrows(IOException.class, () -> store.save("two", new byte[5], () -> {}));

        Files.write(saves.resolve("one.study"), new byte[5]);
        assertThrows(IOException.class, () -> store.read("one"));
    }
}
