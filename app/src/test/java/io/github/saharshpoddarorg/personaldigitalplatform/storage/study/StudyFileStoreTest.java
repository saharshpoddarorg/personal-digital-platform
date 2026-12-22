package io.github.saharshpoddarorg.personaldigitalplatform.storage.study;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.NoteAccessOperation;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.NoteAccessReason;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StudyFileStoreTest
{

    private final NoteAccessFailure denial = new NoteAccessFailure(
            NoteAccessOperation.CHECK_ACCESS, "test",
            NoteAccessReason.ACCESS_DENIED, new SecurityException());
    private final PublicationCheck denyAccess = () -> {
        throw denial;
    };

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
        assertEquals(SaveResult.PUBLISHED_WITH_CLEANUP_WARNING, result);
        assertArrayEquals(new byte[]{1}, store.read("one"));

        var original = new IOException("changed");
        var failure = assertThrows(IOException.class, () -> store.save("two", new byte[]{2}, () -> {
            throw original;
        }));
        assertSame(original, failure);
        assertSame(cleanupError, failure.getSuppressed()[0]);
    }

    @Test
    void competingSaveDuringFinalCheckWinsWithoutBeingOverwritten() throws Exception
    {
        var saves = directory.resolve("saves");
        var store = new StudyFileStore(saves, 4);
        var winner = new byte[]{2};
        PublicationCheck competingSave = () -> store.save("one", winner, () -> {});
        var failure = assertThrows(SaveAlreadyExists.class, () -> store.save("one", new byte[]{1}, competingSave));
        assertInstanceOf(FileAlreadyExistsException.class, failure.getCause());
        assertArrayEquals(winner, store.read("one"));
        try (var files = Files.list(saves)) {
            assertEquals(1, files.count());
        }
    }

    @Test
    void denialJustBeforePublicationLeavesNoFile() throws IOException
    {
        Path saves = directory.resolve("saves");
        var store = new StudyFileStore(saves, 4);

        var failure = assertThrows(NoteAccessFailure.class, () -> store.save("one", new byte[4], denyAccess));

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

        var failure = assertThrows(NoteAccessFailure.class, () -> store.delete("one", contents, denyAccess));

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

    @Test
    void candidateNamesDoNotGuaranteePrivateReadableSaves() throws IOException, NoteAccessFailure
    {
        Path saves = directory.resolve("saves");
        var store = new StudyFileStore(saves, 4);
        store.save("one", new byte[]{1}, () -> {});

        Files.setPosixFilePermissions(saves.resolve("one.study"),
                PosixFilePermissions.fromString("rwx------"));
        assertEquals(List.of("one"), store.candidates());
        assertThrows(IOException.class, () -> store.read("one"));

        Files.setPosixFilePermissions(saves.resolve("one.study"),
                PosixFilePermissions.fromString("rw-------"));
        Files.createSymbolicLink(saves.resolve("linked.study"), saves.resolve("one.study"));

        assertEquals(List.of("linked", "one"), store.candidates());
        assertThrows(IOException.class, () -> store.read("linked"));
    }
}
