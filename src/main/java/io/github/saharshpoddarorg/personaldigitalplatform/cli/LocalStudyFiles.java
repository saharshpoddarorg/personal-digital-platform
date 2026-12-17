package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteAccessFailure;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.PosixFilePermissions;
import java.security.MessageDigest;

/** Explicit, immutable local saves. Require owner-only POSIX storage and atomic no-clobber links. */
record LocalStudyFiles(@NotNull Path directory, @NotNull Path sampleRoot)
{
    private static final int MAX_BYTES = 1024 * 1024;
    private static final int CHECKSUM_BYTES = 32;

    @NotNull
    private Path target(String name, boolean create) throws IOException
    {
        if (!name.matches("[a-zA-Z0-9_-]{1,48}")) {
            throw new IOException("Invalid save name");
        }
        var permissions = PosixFilePermissions.fromString("rwx------");
        if (create && Files.notExists(directory, LinkOption.NOFOLLOW_LINKS)) {
            Files.createDirectory(directory, PosixFilePermissions.asFileAttribute(permissions));
        }
        if (!Files.isDirectory(directory, LinkOption.NOFOLLOW_LINKS)
                || !Files.getPosixFilePermissions(directory).equals(permissions)
                || !Files.getOwner(directory).equals(Files.getOwner(directory.getParent()))) {
            throw new IOException("Private directory required");
        }
        return directory.resolve(name + ".study");
    }

    void pause(String name, RecapCliSource source, RecapSessionSwitcher sessions)
            throws IOException, NoteAccessFailure
    {
        source.requireAccess();
        var file = target(name, true);
        var codec = new StudyCheckpoint(source, sampleRoot.toRealPath().toString());
        var bytes = codec.encode(sessions);
        if (bytes.length > MAX_BYTES) {
            throw new IOException("Save too large");
        }
        // A pinned exercise or detached draft may already be stale. Keep the live run in that case.
        codec.decode(bytes);
        var temp = Files.createTempFile(directory, ".saving-", ".tmp",
                PosixFilePermissions.asFileAttribute(PosixFilePermissions.fromString("rw-------")));
        try {
            try (var channel = FileChannel.open(temp, StandardOpenOption.WRITE)) {
                var data = ByteBuffer.allocate(bytes.length + CHECKSUM_BYTES);
                data.put(StudyCheckpoint.digest().digest(bytes)).put(bytes).flip();
                while (data.hasRemaining()) {
                    channel.write(data);
                }
                channel.force(true);
            }
            source.requireAccess();
            Files.createLink(file, temp);
        }
        finally {
            Files.deleteIfExists(temp);
        }
    }

    @NotNull
    RecapSessionSwitcher restore(String name, RecapCliSource source) throws IOException, NoteAccessFailure
    {
        source.requireAccess();
        var file = target(name, false);
        if (!Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS)
                || !Files.getOwner(file).equals(Files.getOwner(directory))
                || !Files.getPosixFilePermissions(file).equals(PosixFilePermissions.fromString("rw-------"))) {
            throw new IOException("Private save required");
        }
        try (var input = Files.newInputStream(file, LinkOption.NOFOLLOW_LINKS)) {
            var checksum = input.readNBytes(CHECKSUM_BYTES);
            var bytes = input.readNBytes(MAX_BYTES + 1);
            if (bytes.length > MAX_BYTES || !MessageDigest.isEqual(checksum, StudyCheckpoint.digest().digest(bytes))) {
                throw new IOException("Invalid save");
            }
            return new StudyCheckpoint(source, sampleRoot.toRealPath().toString()).decode(bytes);
        }
    }
}
