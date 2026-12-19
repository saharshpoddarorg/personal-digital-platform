package io.github.saharshpoddarorg.personaldigitalplatform.storage.study;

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
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

/** Explicit, immutable local saves. Require owner-only POSIX storage and atomic no-clobber links. */
public final class StudyFileStore
{

    @FunctionalInterface
    public interface PublicationCheck
    {
        void verify() throws IOException, NoteAccessFailure;
    }

    public enum SaveResult
    {
        PUBLISHED,
        PUBLISHED_WITH_CLEANUP_WARNING
    }

    @FunctionalInterface
    interface TemporaryFileCleanup
    {
        void delete(Path file) throws IOException;
    }

    private static final Pattern NAME = Pattern.compile("[a-zA-Z0-9_-]{1,48}");
    private static final String SUFFIX = ".study";

    private final TemporaryFileCleanup cleanup;
    private final Path directory;
    private final int maxFileBytes;

    public StudyFileStore(@NotNull Path directory, int maxFileBytes)
    {
        this(directory, maxFileBytes, Files::deleteIfExists);
    }

    StudyFileStore(Path directory, int maxFileBytes, TemporaryFileCleanup cleanup)
    {
        this.directory = directory.toAbsolutePath();
        if (this.directory.getParent() == null) {
            throw new IllegalArgumentException("A save directory must have a parent");
        }
        if (maxFileBytes <= 0 || maxFileBytes == Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Invalid file size limit");
        }
        this.cleanup = cleanup;
        this.maxFileBytes = maxFileBytes;
    }

    public static void validateName(@NotNull String name) throws IOException
    {
        if (!NAME.matcher(name).matches()) {
            throw new IOException("Invalid save name");
        }
    }

    @NotNull
    private Path target(@NotNull String name, boolean create) throws IOException
    {
        validateName(name);
        requireDirectory(create);
        return directory.resolve(name + SUFFIX);
    }

    private void requireDirectory(boolean create) throws IOException
    {
        var permissions = PosixFilePermissions.fromString("rwx------");
        if (create && Files.notExists(directory, LinkOption.NOFOLLOW_LINKS)) {
            Files.createDirectory(directory, PosixFilePermissions.asFileAttribute(permissions));
        }
        if (!Files.isDirectory(directory, LinkOption.NOFOLLOW_LINKS)
                || !Files.getPosixFilePermissions(directory).equals(permissions)
                || !Files.getOwner(directory).equals(Files.getOwner(directory.getParent()))) {
            throw new IOException("Private directory required");
        }
    }

    @NotNull
    public List<String> candidates() throws IOException
    {
        if (Files.notExists(directory, LinkOption.NOFOLLOW_LINKS)) {
            return List.of();
        }
        requireDirectory(false);
        try (var entries = Files.list(directory)) {
            return entries.map(path -> path.getFileName().toString())
                    .filter(file -> file.endsWith(SUFFIX))
                    .map(file -> file.substring(0, file.length() - SUFFIX.length()))
                    .filter(NAME.asMatchPredicate()).sorted().toList();
        }
    }

    @NotNull
    public Instant modified(@NotNull String name) throws IOException
    {
        return Files.getLastModifiedTime(target(name, false), LinkOption.NOFOLLOW_LINKS).toInstant();
    }

    /** Recheck the selected file after scope validation. Never follow a replacement symlink. */
    public void delete(@NotNull String name, byte @NotNull [] expected, @NotNull PublicationCheck check)
            throws IOException, NoteAccessFailure
    {
        var file = target(name, false);
        if (!Arrays.equals(expected, read(name))) {
            throw new IOException("Save changed");
        }
        check.verify();
        Files.delete(file);
    }

    @NotNull
    public SaveResult save(@NotNull String name, byte @NotNull [] contents, @NotNull PublicationCheck beforePublish)
            throws IOException, NoteAccessFailure
    {
        if (contents.length > maxFileBytes) {
            throw new IOException("Save too large");
        }
        var file = target(name, true);
        var temp = Files.createTempFile(directory, ".saving-", ".tmp",
                PosixFilePermissions.asFileAttribute(PosixFilePermissions.fromString("rw-------")));
        try {
            try (var channel = FileChannel.open(temp, StandardOpenOption.WRITE)) {
                var data = ByteBuffer.wrap(contents);
                while (data.hasRemaining()) {
                    channel.write(data);
                }
                channel.force(true);
            }
            beforePublish.verify();
            Files.createLink(file, temp);
        }
        catch (IOException | NoteAccessFailure | RuntimeException | Error failure) {
            try {
                cleanup.delete(temp);
            }
            catch (IOException | RuntimeException cleanupFailure) {
                failure.addSuppressed(cleanupFailure);
            }
            throw failure;
        }

        // The named link already exists. A cleanup error cannot undo publication.
        try {
            cleanup.delete(temp);
            return SaveResult.PUBLISHED;
        }
        catch (IOException | RuntimeException cleanupFailure) {
            return SaveResult.PUBLISHED_WITH_CLEANUP_WARNING;
        }
    }

    public byte @NotNull [] read(@NotNull String name) throws IOException
    {
        var file = target(name, false);
        if (!Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS)
                || !Files.getOwner(file).equals(Files.getOwner(directory))
                || !Files.getPosixFilePermissions(file).equals(PosixFilePermissions.fromString("rw-------"))) {
            throw new IOException("Private save required");
        }
        try (var input = Files.newInputStream(file, LinkOption.NOFOLLOW_LINKS)) {
            var contents = input.readNBytes(maxFileBytes + 1);
            if (contents.length > maxFileBytes) {
                throw new IOException("Save too large");
            }
            return contents;
        }
    }
}
