package io.github.saharshpoddarorg.personaldigitalplatform.storage.markdown;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.storage.FileType;
import io.github.saharshpoddarorg.personaldigitalplatform.storage.study.PublicationCheck;
import io.github.saharshpoddarorg.personaldigitalplatform.storage.study.SaveResult;
import io.github.saharshpoddarorg.personaldigitalplatform.storage.study.StudyFileStore;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.ReviewStatus;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.SessionDraft;
import io.github.saharshpoddarorg.personaldigitalplatform.study.source.EnhancementPublicationResult;
import io.github.saharshpoddarorg.personaldigitalplatform.study.source.EnhancementTarget;
import io.github.saharshpoddarorg.personaldigitalplatform.study.source.StudySource;
import io.github.saharshpoddarorg.personaldigitalplatform.text.LineEndings;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Optional;

/** Publish only a new private copy of a reviewed sample. */
public final class MarkdownEnhancements implements EnhancementTarget
{

    @NotNull private final MarkdownNoteRepository notes;
    @NotNull private final StudyFileStore copies;

    private static final int LIMIT = 1024 * 1024;

    public MarkdownEnhancements(@NotNull Path root, @NotNull Path destination)
    {
        notes = new MarkdownNoteRepository(root);
        copies = new StudyFileStore(destination, LIMIT);
    }

    @Override
    @NotNull
    public Optional<String> copyDestination(@NotNull String reviewId)
    {
        return Optional.of(copies.directoryLabel() + "/" + FileType.MARKDOWN.filename(reviewId));
    }

    @Override
    @NotNull
    public String version(@NotNull SessionDraft draft) throws IOException, NoteAccessFailure
    {
        return prepare(draft)
                .version();
    }

    @Override
    @NotNull
    public EnhancementPublicationResult publish(@NotNull SessionDraft draft, @NotNull StudySource source)
            throws IOException, NoteAccessFailure
    {
        source.requireAccess();
        var review = draft.review().orElseThrow();
        if (review.status() != ReviewStatus.APPROVED) {
            throw new IOException("Approval required");
        }
        var copy = prepare(draft);
        if (!copy.version().equals(review.version())) {
            return EnhancementPublicationResult.CONFLICT;
        }
        try {
            PublicationCheck publicationCheck = () -> {
                source.requireAccess();
                if (!version(draft).equals(review.version())) {
                    throw new MarkdownSourceChangedException();
                }
                source.requireAccess();
            };
            var result = copies.saveMarkdown(review.id(), copy.contents(), publicationCheck);
            return result == SaveResult.PUBLISHED ?
                    EnhancementPublicationResult.PUBLISHED : EnhancementPublicationResult.CLEANUP_WARNING;
        }
        catch (MarkdownSourceChangedException changed) {
            return EnhancementPublicationResult.CONFLICT;
        }
    }

    private MarkdownCopy prepare(SessionDraft draft) throws IOException, NoteAccessFailure
    {
        var reference =
                draft.original()
                        .request()
                        .reference();
        Path file =
                notes.resolveReference(reference)
                        .orElseThrow(() -> new IOException("Missing note"));
        byte[] bytes = readNote(file);
        String original = decode(bytes);
        var note = new MarkdownNote(reference.value(), original.lines().toList());
        validateCaptured(draft, file, note);
        byte[] contents = prepareContents(draft, note, original);
        return new MarkdownCopy(version(file.toString().getBytes(StandardCharsets.UTF_8), bytes, contents), contents);
    }

    private byte @NotNull [] readNote(@NotNull Path file) throws IOException
    {
        byte[] bytes;
        try (var input = Files.newInputStream(file, LinkOption.NOFOLLOW_LINKS)) {
            bytes = input.readNBytes(LIMIT + 1);
        }
        if (bytes.length > LIMIT) {
            throw new IOException("Note too large");
        }
        return bytes;
    }

    @NotNull
    private String decode(byte [] bytes) throws IOException
    {
        return StandardCharsets.UTF_8.newDecoder()
                .decode(ByteBuffer.wrap(bytes))
                .toString();
    }

    private void validateCaptured(@NotNull SessionDraft draft, @NotNull Path file, @NotNull MarkdownNote note)
            throws MarkdownSourceChangedException
    {
        var captured =
                draft.original()
                        .result()
                        .note();
        if (!note.title().equals(captured.title()) ||
                !note.authoredRecap().equals(captured.authoredRecap()) ||
                !note.revisionQuestions().equals(draft.original().questions()) ||
                !file.toString().equals(captured.source())) {
            throw new MarkdownSourceChangedException();
        }
    }

    private byte @NotNull [] prepareContents(
            @NotNull SessionDraft draft, @NotNull MarkdownNote note, @NotNull String original)
            throws IOException
    {
        String enhanced = getEnhanced(draft, note, original);
        var parsed = new MarkdownNote(note.filename(), enhanced.lines().toList());
        String expected =
                note.authoredRecap()
                        .map(text -> LineEndings.LF.join(text, draft.text()))
                        .orElse(draft.text());
        byte[] contents = enhanced.getBytes(StandardCharsets.UTF_8);
        if (contents.length > LIMIT ||
                !parsed.authoredRecap().equals(Optional.of(expected)) ||
                !parsed.revisionQuestions().equals(note.revisionQuestions())) {
            throw new IOException("Unexpected change");
        }
        return contents;
    }

    @NotNull
    private String getEnhanced(@NotNull SessionDraft draft, @NotNull MarkdownNote note, @NotNull String original)
            throws IOException
    {
        String enhanced;
        try {
            enhanced = note.withAddition(original, draft.text());
        }
        catch (IllegalArgumentException invalid) {
            throw new IOException("Invalid addition", invalid);
        }
        return enhanced;
    }

    private static String version(byte @NotNull []... fields)
    {
        try {
            var digest = MessageDigest.getInstance("SHA-256");
            for (var field : fields) {
                digest.update(
                        ByteBuffer.allocate(Integer.BYTES)
                                .putInt(field.length)
                                .array());
                digest.update(field);
            }
            return HexFormat.of()
                    .formatHex(digest.digest());
        }
        catch (NoSuchAlgorithmException unavailable) {
            throw new IllegalStateException(unavailable);
        }
    }
}
