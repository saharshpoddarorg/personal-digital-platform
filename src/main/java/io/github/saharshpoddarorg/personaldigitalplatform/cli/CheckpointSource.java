package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.ExecutionMode;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.RecapRequest;
import org.jetbrains.annotations.NotNull;

import java.io.DataOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.security.DigestOutputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/** Recheck retained views and history against the current source before exposing any session. */
record CheckpointSource(@NotNull RecapCliSource source)
{

    @NotNull
    RecapView verifiedView(RecapRequest request, byte[] expectedVersion) throws IOException, NoteAccessFailure
    {
        var view = resolve(request);
        if (!MessageDigest.isEqual(expectedVersion, version(view))) {
            throw new IOException("Changed source");
        }
        return view;
    }

    @NotNull
    RecapNavigation.Visit verifiedVisit(RecapNavigation.Visit.Kind kind, RecapRequest request, String subject)
            throws IOException, NoteAccessFailure
    {
        // Popped visits retain just a topic or title. Revalidate even inactive sessions.
        boolean valid = switch (resolve(request)) {
            case RecapView.Search search -> kind == RecapNavigation.Visit.Kind.SEARCH
                    && subject.equals(search.request().topic());
            case RecapView.Note note -> kind != RecapNavigation.Visit.Kind.SEARCH
                    && subject.equals(note.result().note().title());
        };
        if (!valid) {
            throw new IOException("Changed visit");
        }
        return new RecapNavigation.Visit(kind, subject, request);
    }

    @NotNull
    private RecapView resolve(RecapRequest request) throws NoteAccessFailure
    {
        source.requireAccess();
        return RecapView.of(request, source.prepare(request, ExecutionMode.NON_AI));
    }

    @NotNull
    static MessageDigest digest()
    {
        try {
            return MessageDigest.getInstance("SHA-256");
        }
        catch (NoSuchAlgorithmException unavailable) {
            throw new IllegalStateException(unavailable);
        }
    }

    /** Hash length-delimited visible fields, including unrevealed guidance and result ordering. */
    static byte[] version(RecapView view) throws IOException
    {
        var digest = digest();
        var out = new DataOutputStream(new DigestOutputStream(OutputStream.nullOutputStream(), digest));
        switch (view) {
            case RecapView.Search search -> {
                for (var match : search.result().matches()) {
                    out.writeUTF(match.reference().value());
                    out.writeUTF(match.title());
                    out.writeUTF(match.sourceDescription());
                }
            }
            case RecapView.Note selected -> {
                var note = selected.result().note();
                out.writeUTF(note.title());
                out.writeUTF(note.source());
                out.writeBoolean(note.authoredRecap().isPresent());
                out.writeUTF(note.authoredRecap().orElse(""));
                for (var question : note.revisionQuestions()) {
                    out.writeUTF(question.prompt());
                    out.writeUTF(question.guidance());
                }
            }
        }
        return digest.digest();
    }
}
