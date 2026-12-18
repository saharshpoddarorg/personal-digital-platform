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

    @TempDir
    private Path directory;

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
