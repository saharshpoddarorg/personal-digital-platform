package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteReference;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.ExecutionMode;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.RecapRequest;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.SearchNotes;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.SelectNote;
import io.github.saharshpoddarorg.personaldigitalplatform.revision.GuidedRevision;
import org.jetbrains.annotations.NotNull;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.security.DigestOutputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Optional;

/** Version one is restricted to deterministic sample reads. Never execute saved commands. */
record StudyCheckpoint(@NotNull RecapCliSource source, @NotNull String scope)
{
    private static final String FORMAT = "sample-study/1/NON_AI";
    private static final int MAX_ITEMS = 1024;

    @NotNull
    byte[] encode(@NotNull RecapSessionSwitcher sessions) throws IOException
    {
        var bytes = new ByteArrayOutputStream();
        var out = new DataOutputStream(bytes);
        out.writeUTF(FORMAT);
        out.writeUTF(scope);
        out.writeInt(sessions.activeNumber());
        out.writeInt(count(sessions.count()));
        for (var session : sessions.allSessions()) {
            out.writeUTF(session.objectiveLabel().orElse(""));
            out.writeBoolean(session.draft().isPresent());
            if (session.draft().isPresent()) {
                var draft = session.draft().get();
                writeView(out, draft.original());
                out.writeUTF(draft.text());
            }
            var navigation = session.navigation();
            var frames = navigation.frames();
            out.writeInt(count(frames.size()));
            for (var frame : frames) {
                switch (frame) {
                    case RecapView view -> {
                        out.writeBoolean(false);
                        writeView(out, view);
                    }
                    case StudyFrame.Revision revision -> {
                        out.writeBoolean(true);
                        writeView(out, revision.origin());
                        var position = revision.exercise().position();
                        out.writeInt(position.number());
                        out.writeBoolean(position.revealed());
                        out.writeUTF(position.response().orElse(""));
                    }
                }
            }
            var history = navigation.history();
            out.writeInt(count(history.size()));
            for (var visit : history) {
                out.writeUTF(visit.kind().name());
                writeRequest(out, visit.request());
                out.writeUTF(visit.subject());
            }
        }
        return bytes.toByteArray();
    }

    @NotNull
    RecapSessionSwitcher decode(byte[] bytes) throws IOException, NoteAccessFailure
    {
        var in = new DataInputStream(new ByteArrayInputStream(bytes));
        if (!FORMAT.equals(in.readUTF()) || !scope.equals(in.readUTF())) {
            throw new IOException("Incompatible checkpoint");
        }
        int active = in.readInt();
        int size = count(in.readInt());
        var restored = new RecapSessionSwitcher();
        for (int index = 0; index < size; index++) {
            if (index > 0) {
                restored.startNewSession();
            }
            var session = restored.active();
            optional(in).ifPresent(session::setObjectiveLabel);
            if (in.readBoolean()) {
                session.restoreDraft(new RecapCliSession.Draft(readNote(in), in.readUTF()));
            }
            var frames = new ArrayList<StudyFrame>();
            for (int left = count(in.readInt()); left > 0; left--) {
                if (in.readBoolean()) {
                    var origin = readNote(in);
                    var position = new GuidedRevision.Position(in.readInt(), in.readBoolean(), optional(in));
                    var exercise = GuidedRevision.restore(ExecutionMode.NON_AI,
                            origin.result().note().revisionQuestions(), position);
                    frames.add(new StudyFrame.Revision(origin, exercise));
                }
                else {
                    frames.add(readView(in));
                }
            }
            var history = new ArrayList<RecapNavigation.Visit>();
            for (int left = count(in.readInt()); left > 0; left--) {
                var kind = RecapNavigation.Visit.Kind.valueOf(in.readUTF());
                var request = readRequest(in);
                String subject = in.readUTF();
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
                history.add(new RecapNavigation.Visit(kind, subject, request));
            }
            session.navigation().restore(frames, history);
        }
        if (size == 0 || !restored.switchTo(active) || in.available() != 0) {
            throw new IOException("Invalid session list");
        }
        source.requireAccess();
        return restored;
    }

    private static int count(int size) throws IOException
    {
        if (size < 0 || size > MAX_ITEMS) {
            throw new IOException("Checkpoint limit exceeded");
        }
        return size;
    }

    @NotNull
    private static Optional<String> optional(DataInputStream in) throws IOException
    {
        return Optional.of(in.readUTF()).filter(text -> !text.isEmpty());
    }

    private static void writeRequest(DataOutputStream out, RecapRequest request) throws IOException
    {
        switch (request) {
            case SearchNotes search -> {
                out.writeBoolean(true);
                out.writeUTF(search.topic());
            }
            case SelectNote selection -> {
                out.writeBoolean(false);
                out.writeUTF(selection.reference().value());
            }
        }
    }

    @NotNull
    private static RecapRequest readRequest(DataInputStream in) throws IOException
    {
        return in.readBoolean() ? new SearchNotes(in.readUTF()) : new SelectNote(new NoteReference(in.readUTF()));
    }

    private static void writeView(DataOutputStream out, RecapView view) throws IOException
    {
        writeRequest(out, view.request());
        out.write(version(view));
    }

    @NotNull
    private RecapView resolve(RecapRequest request) throws NoteAccessFailure
    {
        source.requireAccess();
        return RecapView.of(request, source.prepare(request, ExecutionMode.NON_AI));
    }

    @NotNull
    private RecapView readView(DataInputStream in) throws IOException, NoteAccessFailure
    {
        var view = resolve(readRequest(in));
        if (!MessageDigest.isEqual(in.readNBytes(32), version(view))) {
            throw new IOException("Changed source");
        }
        return view;
    }

    @NotNull
    private RecapView.Note readNote(DataInputStream in) throws IOException, NoteAccessFailure
    {
        if (readView(in) instanceof RecapView.Note note) {
            return note;
        }
        throw new IOException("Expected note");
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
    private static byte[] version(RecapView view) throws IOException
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
