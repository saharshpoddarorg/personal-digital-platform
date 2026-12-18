package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.ExecutionMode;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.RecapRequest;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.NoteNotFound;
import org.jetbrains.annotations.NotNull;

import java.io.DataOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.security.DigestOutputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/** Recheck retained views and history against the current source before exposing any session. */
final class CheckpointSource
{

    private final RecapCliSource source;
    private final Map<RecapRequest, RecapView> observed = new LinkedHashMap<>();
    private final Set<RecapRequest> retained = new LinkedHashSet<>();

    CheckpointSource(@NotNull RecapCliSource source)
    {
        this.source = source;
    }

    void recheckRetained() throws IOException, NoteAccessFailure
    {
        for (var request : retained) {
            if (!observed.get(request).equals(read(request))) {
                throw new IOException("Source changed during verification");
            }
        }
        source.requireAccess();
    }

    @NotNull
    RecapView verifiedView(RecapRequest request, byte[] expectedVersion) throws IOException, NoteAccessFailure
    {
        var view = resolve(request);
        if (!MessageDigest.isEqual(expectedVersion, version(view))) {
            throw new IOException("Changed source");
        }
        retained.add(request);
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
    private RecapView resolve(RecapRequest request) throws IOException, NoteAccessFailure
    {
        var view = observed.get(request);
        if (view == null) {
            view = read(request);
            observed.put(request, view);
        }
        return view;
    }

    @NotNull
    private RecapView read(RecapRequest request) throws IOException, NoteAccessFailure
    {
        source.requireAccess();
        var result = source.prepare(request, ExecutionMode.NON_AI);
        if (result instanceof NoteNotFound) {
            throw new IOException("Missing saved note");
        }
        return RecapView.of(request, result);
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
