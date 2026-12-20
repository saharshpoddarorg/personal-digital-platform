package io.github.saharshpoddarorg.personaldigitalplatform.storage.study;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.storage.markdown.MarkdownNoteRepository;
import org.jetbrains.annotations.NotNull;

import java.io.Closeable;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.PosixFilePermission;
import java.nio.file.attribute.PosixFilePermissions;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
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
    public interface TemporaryFileCleanup
    {

        void delete(Path file) throws IOException;
    }

    private final TemporaryFileCleanup cleanup;
    private final Path directory;
    private final int maxFileBytes;

    private static final Set<PosixFilePermission> DIRECTORY_PERMISSIONS =
            Set.copyOf(PosixFilePermissions.fromString("rwx------"));
    private static final Set<PosixFilePermission> FILE_PERMISSIONS =
            Set.copyOf(PosixFilePermissions.fromString("rw-------"));
    private static final int MAX_SAVE_NAME_LENGTH = 48;
    private static final Pattern SAVE_NAME_PATTERN =
            Pattern.compile("[a-zA-Z0-9_-]{1," + MAX_SAVE_NAME_LENGTH + "}");
    private static final String SAVE_FILE_EXTENSION = ".study";
    private static final String TEMP_FILE_PREFIX = ".saving-";
    private static final String TEMP_FILE_EXTENSION = ".tmp";

    public StudyFileStore(@NotNull Path directory, int maxFileBytes)
    {
        this(directory, maxFileBytes, Files::deleteIfExists);
    }

    public StudyFileStore(@NotNull Path directory, int maxFileBytes, @NotNull TemporaryFileCleanup cleanup)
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

    public static int maximumNameLength()
    {
        return MAX_SAVE_NAME_LENGTH;
    }

    public static void validateName(@NotNull String name) throws IOException
    {
        if (!SAVE_NAME_PATTERN.matcher(name).matches()) {
            throw new IOException("Invalid save name");
        }
    }

    @NotNull
    private Path resolveSavePath(@NotNull String name, boolean createDirectoryIfMissing) throws IOException
    {
        validateName(name);
        requirePrivateDirectory(createDirectoryIfMissing);
        return directory.resolve(name + SAVE_FILE_EXTENSION);
    }

    private void requirePrivateDirectory(boolean createDirectoryIfMissing) throws IOException
    {
        if (createDirectoryIfMissing && Files.notExists(directory, LinkOption.NOFOLLOW_LINKS)) {
            Files.createDirectory(directory, PosixFilePermissions.asFileAttribute(DIRECTORY_PERMISSIONS));
        }
        if (!Files.isDirectory(directory, LinkOption.NOFOLLOW_LINKS) ||
                !DIRECTORY_PERMISSIONS.equals(Files.getPosixFilePermissions(directory)) ||
                !Files.getOwner(directory).equals(Files.getOwner(directory.getParent()))) {
            throw new IOException("Private directory required");
        }
    }

    @NotNull
    public List<String> candidates() throws IOException
    {
        if (Files.notExists(directory, LinkOption.NOFOLLOW_LINKS)) {
            return List.of();
        }
        requirePrivateDirectory(false);
        try (var entries = Files.list(directory)) {
            return entries.map(path -> path.getFileName().toString())
                    .filter(file -> file.endsWith(SAVE_FILE_EXTENSION))
                    .map(file -> file.substring(0, file.length() - SAVE_FILE_EXTENSION.length()))
                    .filter(SAVE_NAME_PATTERN.asMatchPredicate())
                    .filter(name -> isPrivateSaveFile(directory.resolve(name + SAVE_FILE_EXTENSION)))
                    .sorted()
                    .toList();
        }
    }

    @NotNull
    public Instant modified(@NotNull String name) throws IOException
    {
        return Files.getLastModifiedTime(resolveSavePath(name, false), LinkOption.NOFOLLOW_LINKS)
                .toInstant();
    }

    /** Recheck the selected file after scope validation. Never follow a replacement symlink. */
    public void delete(@NotNull String name, byte @NotNull [] expectedContents, @NotNull PublicationCheck beforeDelete)
            throws IOException, NoteAccessFailure
    {
        var file = resolveSavePath(name, false);
        if (!Arrays.equals(expectedContents, readPrivateFile(file))) {
            throw new IOException("Save changed");
        }
        beforeDelete.verify();
        Files.delete(file);
    }

    @NotNull
    public SaveResult save(@NotNull String name, byte @NotNull [] contents, @NotNull PublicationCheck beforePublish)
            throws IOException, NoteAccessFailure
    {
        checkSize(contents);
        return publish(resolveSavePath(name, true), contents, beforePublish);
    }

    @NotNull
    public SaveResult saveMarkdown(
            @NotNull String name, byte @NotNull [] contents, @NotNull PublicationCheck beforePublish)
            throws IOException, NoteAccessFailure
    {
        checkSize(contents);
        validateName(name);
        requirePrivateDirectory(true);
        return publish(
                directory.resolve(name + MarkdownNoteRepository.MARKDOWN_FILE_EXTENSION),
                contents,
                beforePublish);
    }

    @NotNull
    private SaveResult publish(@NotNull Path file, byte[] contents, @NotNull PublicationCheck beforePublish)
            throws IOException, NoteAccessFailure
    {
        var temporaryFile =
                Files.createTempFile(
                        directory,
                        TEMP_FILE_PREFIX,
                        TEMP_FILE_EXTENSION,
                        PosixFilePermissions.asFileAttribute(FILE_PERMISSIONS));
        Closeable removeTemporaryFile = () -> cleanup.delete(temporaryFile);
        boolean published = false;
        try (removeTemporaryFile) {
            writeContents(temporaryFile, contents);
            beforePublish.verify();
            Files.createLink(file, temporaryFile);
            published = true;
        }
        catch (IOException | RuntimeException failure) {
            if (!published) {
                throw failure;
            }
            // The named link already exists. Only temporary file cleanup failed.
            return SaveResult.PUBLISHED_WITH_CLEANUP_WARNING;
        }
        return SaveResult.PUBLISHED;
    }

    private static void writeContents(Path file, byte[] contents) throws IOException
    {
        try (var channel = FileChannel.open(file, StandardOpenOption.WRITE)) {
            var data = ByteBuffer.wrap(contents);
            while (data.hasRemaining()) {
                channel.write(data);
            }
            channel.force(true);
        }
    }

    private void checkSize(byte @NotNull [] contents) throws IOException
    {
        if (contents.length > maxFileBytes) {
            throw new IOException("Save too large");
        }
    }

    public byte @NotNull [] read(@NotNull String name) throws IOException
    {
        return readPrivateFile(resolveSavePath(name, false));
    }

    private byte @NotNull [] readPrivateFile(Path file) throws IOException
    {
        if (!isPrivateSaveFile(file)) {
            throw new IOException("Private save required");
        }
        try (var input = Files.newInputStream(file, LinkOption.NOFOLLOW_LINKS)) {
            var contents = input.readNBytes(maxFileBytes + 1);
            checkSize(contents);
            return contents;
        }
    }

    private boolean isPrivateSaveFile(@NotNull Path file)
    {
        try {
            return Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS) &&
                    Files.getOwner(file).equals(Files.getOwner(directory)) &&
                    Files.getPosixFilePermissions(file).equals(FILE_PERMISSIONS);
        }
        catch (IOException | SecurityException failure) {
            return false;
        }
    }
}
