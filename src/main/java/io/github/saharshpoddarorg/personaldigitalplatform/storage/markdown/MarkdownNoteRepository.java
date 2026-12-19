package io.github.saharshpoddarorg.personaldigitalplatform.storage.markdown;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteReference;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteSearch;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.StudyReader;
import org.jetbrains.annotations.NotNull;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AccessDeniedException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/** Read-only search and recap lookup within one directory of Markdown notes. */
public final class MarkdownNoteRepository implements NoteSearch, StudyReader
{

    private static final String MARKDOWN_FILE_EXTENSION = ".md";

    private final Path directory;

    public MarkdownNoteRepository(@NotNull Path directory)
    {
        this.directory = directory;
    }

    @Override
    @NotNull
    public List<@NotNull NoteMatch> find(@NotNull String topic) throws NoteAccessFailure
    {
        NoteSearch.validateTopic(topic);
        String query = topic.strip()
                .toLowerCase(Locale.ROOT);
        var matches = new ArrayList<NoteMatch>();
        for (Path file : listMarkdownEntries()) {
            if (!isRegularNote(file)) {
                continue;
            }
            String title = readMarkdownNote(file)
                    .title();
            if (title.toLowerCase(Locale.ROOT)
                    .contains(query)) {
                matches.add(new NoteMatch(referenceFor(file), title, file.toString()));
            }
        }
        return List.copyOf(matches);
    }

    @Override
    @NotNull
    public Optional<StudyNote> readForStudy(@NotNull NoteReference reference) throws NoteAccessFailure
    {
        var resolved = resolveReference(reference);
        if (resolved.isEmpty()) {
            return Optional.empty();
        }
        Path file = resolved.get();
        MarkdownNote note = readMarkdownNote(file);
        var recap = new RecapNote(note.title(), file.toString(), note.authoredRecap());
        return Optional.of(new StudyNote(recap, note.revisionQuestions()));
    }

    @NotNull
    private Optional<Path> resolveReference(@NotNull NoteReference reference) throws NoteAccessFailure
    {
        // Compare against current entries. Never resolve user text as a path.
        for (Path file : listMarkdownEntries()) {
            if (referenceFor(file)
                    .equals(reference) && isRegularNote(file)) {
                return Optional.of(file);
            }
        }
        return Optional.empty();
    }

    // Files.isRegularFile also returns false when attributes cannot be read.
    private static boolean isRegularNote(@NotNull Path file) throws NoteAccessFailure
    {
        try {
            return Files.readAttributes(file, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS)
                    .isRegularFile();
        }
        catch (NoSuchFileException removedSinceListing) {
            return false;
        }
        catch (IOException | SecurityException e) {
            throw accessFailure(NoteAccessFailure.Operation.READ_NOTE, file, e);
        }
    }

    @NotNull
    private List<@NotNull Path> listMarkdownEntries() throws NoteAccessFailure
    {
        try (var entries = Files.list(directory)) {
            return entries
                    .filter(file -> file.getFileName()
                            .toString()
                            .endsWith(MARKDOWN_FILE_EXTENSION))
                    .sorted()
                    .toList();
        }
        catch (IOException | UncheckedIOException | SecurityException e) {
            throw accessFailure(NoteAccessFailure.Operation.LIST_NOTES, directory, e);
        }
    }

    @NotNull
    private static MarkdownNote readMarkdownNote(@NotNull Path file) throws NoteAccessFailure
    {
        try (var input = Files.newInputStream(file, LinkOption.NOFOLLOW_LINKS);
             var reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8.newDecoder()))) {
            String filename = file.getFileName()
                    .toString();
            var lines = reader.lines()
                    .toList();
            return new MarkdownNote(filename, lines);
        }
        catch (IOException | UncheckedIOException | SecurityException e) {
            throw accessFailure(NoteAccessFailure.Operation.READ_NOTE, file, e);
        }
    }

    @NotNull
    private static NoteAccessFailure accessFailure(
        @NotNull NoteAccessFailure.Operation operation,
        @NotNull Path path,
        @NotNull Exception failure)
    {
        // Directory and line streams can wrap the filesystem exception during iteration.
        var cause = failure instanceof UncheckedIOException wrapped ? wrapped.getCause() : failure;
        var reason = cause instanceof AccessDeniedException || cause instanceof SecurityException
                ? NoteAccessFailure.Reason.ACCESS_DENIED
                : NoteAccessFailure.Reason.OTHER;
        return new NoteAccessFailure(operation, path.toString(), reason, failure);
    }

    @NotNull
    private static NoteReference referenceFor(@NotNull Path file)
    {
        return new NoteReference(file.getFileName()
                .toString());
    }
}
