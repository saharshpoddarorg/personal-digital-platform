package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.storage.study.StudyFileStore;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.Arrays;

/** Verify complete sessions before publishing a save or replacing the live run. */
final class StudyCheckpoints
{

    private static final int CHECKSUM_BYTES = 32;
    private final StudyFileStore files;
    private final Path sampleRoot;

    StudyCheckpoints(@NotNull Path directory, @NotNull Path sampleRoot)
    {
        files = new StudyFileStore(directory, CHECKSUM_BYTES + StudyCheckpointCodec.MAX_BYTES);
        this.sampleRoot = sampleRoot;
    }

    @NotNull
    StudyFileStore.SaveResult pause(@NotNull String name, @NotNull RecapCliSource source, @NotNull ExplorationSessions sessions)
            throws IOException, NoteAccessFailure
    {
        source.requireAccess();
        StudyFileStore.validateName(name);
        var codec = codec();
        var verifier = new CheckpointSource(source);
        var bytes = codec.encode(sessions);
        // A pinned exercise or detached draft may already be stale.
        verifier.restore(codec.decode(bytes));
        source.requireAccess();
        var contents = ByteBuffer.allocate(CHECKSUM_BYTES + bytes.length);
        contents.put(CheckpointDigests.digest().digest(bytes)).put(bytes);
        return files.save(name, contents.array(), verifier::recheckRetained);
    }

    @NotNull
    ExplorationSessions restore(@NotNull String name, @NotNull RecapCliSource source)
            throws IOException, NoteAccessFailure
    {
        source.requireAccess();
        var contents = files.read(name);
        if (contents.length < CHECKSUM_BYTES) {
            throw new IOException("Incomplete checkpoint");
        }
        var checksum = Arrays.copyOf(contents, CHECKSUM_BYTES);
        var bytes = Arrays.copyOfRange(contents, CHECKSUM_BYTES, contents.length);
        if (!MessageDigest.isEqual(checksum, CheckpointDigests.digest().digest(bytes))) {
            throw new IOException("Invalid save");
        }
        var codec = codec();
        var verifier = new CheckpointSource(source);
        var restored = verifier.restore(codec.decode(bytes));
        verifier.recheckRetained();
        return restored;
    }

    @NotNull
    private StudyCheckpointCodec codec() throws IOException
    {
        return new StudyCheckpointCodec(sampleRoot.toRealPath().toString());
    }
}
