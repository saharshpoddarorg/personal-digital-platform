package io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.codec;

import io.github.saharshpoddarorg.personaldigitalplatform.study.model.NoteView;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.RecapView;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.SearchView;
import org.jetbrains.annotations.NotNull;

import java.io.DataOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.security.DigestOutputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/** Both checkpoint versions hash the encoded payload and each retained view separately. */
public final class CheckpointDigests
{

    // Both persisted layouts use this algorithm for file and view digests.
    private static final String DIGEST_ALGORITHM = "SHA-256";
    public static final int VIEW_VERSION_BYTES = 32;

    private CheckpointDigests()
    {
    }

    @NotNull
    public static MessageDigest digest()
    {
        try {
            return MessageDigest.getInstance(DIGEST_ALGORITHM);
        }
        catch (NoSuchAlgorithmException unavailable) {
            throw new IllegalStateException(unavailable);
        }
    }

    /** Hash length-delimited visible fields, including unrevealed guidance and result ordering. */
    public static byte[] version(@NotNull RecapView view) throws IOException
    {
        var digest = digest();
        var out = new DataOutputStream(new DigestOutputStream(OutputStream.nullOutputStream(), digest));
        switch (view) {
            case SearchView search -> {
                for (var match : search.result().matches()) {
                    out.writeUTF(match.reference().value());
                    out.writeUTF(match.title());
                    out.writeUTF(match.sourceDescription());
                }
            }
            case NoteView selected -> {
                var note = selected.result().note();
                out.writeUTF(note.title());
                out.writeUTF(note.source());
                out.writeBoolean(note.authoredRecap().isPresent());
                out.writeUTF(note.authoredRecap().orElse(""));
                for (var question : selected.questions()) {
                    out.writeUTF(question.prompt());
                    out.writeUTF(question.guidance());
                }
            }
        }
        return digest.digest();
    }
}
