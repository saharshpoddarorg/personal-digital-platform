package io.github.saharshpoddarorg.personaldigitalplatform.storage.markdown;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.storage.study.StudyFileStore;
import io.github.saharshpoddarorg.personaldigitalplatform.study.EnhancementReview;
import io.github.saharshpoddarorg.personaldigitalplatform.study.EnhancementTarget;
import io.github.saharshpoddarorg.personaldigitalplatform.study.ExplorationSession.Draft;
import io.github.saharshpoddarorg.personaldigitalplatform.study.StudySource;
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
    private static final int LIMIT = 1024 * 1024;
    private final MarkdownNoteRepository notes;
    private final StudyFileStore copies;

    public MarkdownEnhancements(@NotNull Path root, @NotNull Path destination)
    {
        notes = new MarkdownNoteRepository(root);
        copies = new StudyFileStore(destination, LIMIT);
    }

    private record Copy(String version, byte[] contents)
    {
    }

    @Override
    @NotNull
    public String version(@NotNull Draft draft) throws IOException, NoteAccessFailure
    {
        return prepare(draft).version();
    }

    @Override
    @NotNull
    public Result publish(@NotNull Draft draft, @NotNull StudySource source) throws IOException, NoteAccessFailure
    {
        source.requireAccess();
        var review = draft.review().orElseThrow();
        if (review.status() != EnhancementReview.Status.APPROVED) {
            throw new IOException("Approval required");
        }
        var copy = prepare(draft);
        if (!copy.version().equals(review.version())) {
            return Result.CONFLICT;
        }
        try {
            var result = copies.saveMarkdown(review.id(), copy.contents(), () -> {
                source.requireAccess();
                if (!version(draft).equals(review.version())) {
                    throw new ChangedSource();
                }
                source.requireAccess();
            });
            return result == StudyFileStore.SaveResult.PUBLISHED ? Result.PUBLISHED : Result.CLEANUP_WARNING;
        }
        catch (ChangedSource changed) {
            return Result.CONFLICT;
        }
    }

    private static final class ChangedSource extends IOException
    {
        private static final long serialVersionUID = 1L;
    }

    private Copy prepare(Draft draft) throws IOException, NoteAccessFailure
    {
        var reference = draft.original().request().reference();
        Path file = notes.resolveReference(reference).orElseThrow(() -> new IOException("Missing note"));
        byte[] bytes;
        try (var input = Files.newInputStream(file, LinkOption.NOFOLLOW_LINKS)) {
            bytes = input.readNBytes(LIMIT + 1);
        }
        if (bytes.length > LIMIT) {
            throw new IOException("Note too large");
        }
        String original = StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString();
        var note = new MarkdownNote(reference.value(), original.lines().toList());
        var captured = draft.original().result().note();
        if (!note.title().equals(captured.title()) || !note.authoredRecap().equals(captured.authoredRecap())
                || !note.revisionQuestions().equals(draft.original().questions())
                || !file.toString().equals(captured.source())) {
            throw new ChangedSource();
        }
        String enhanced;
        try {
            enhanced = note.withAddition(original, draft.text());
        }
        catch (IllegalArgumentException invalid) {
            throw new IOException("Invalid addition", invalid);
        }
        var parsed = new MarkdownNote(reference.value(), enhanced.lines().toList());
        String expected = note.authoredRecap().map(text -> LineEndings.LF.join(text, draft.text())).orElse(draft.text());
        byte[] contents = enhanced.getBytes(StandardCharsets.UTF_8);
        if (contents.length > LIMIT || !parsed.authoredRecap().equals(Optional.of(expected))
                || !parsed.revisionQuestions().equals(note.revisionQuestions())) {
            throw new IOException("Unexpected change");
        }
        return new Copy(version(file.toString().getBytes(StandardCharsets.UTF_8), bytes, contents), contents);
    }

    private static String version(byte[]... fields)
    {
        try {
            var digest = MessageDigest.getInstance("SHA-256");
            for (var field : fields) {
                digest.update(ByteBuffer.allocate(Integer.BYTES).putInt(field.length).array());
                digest.update(field);
            }
            return HexFormat.of().formatHex(digest.digest());
        }
        catch (NoSuchAlgorithmException unavailable) {
            throw new IllegalStateException(unavailable);
        }
    }
}
