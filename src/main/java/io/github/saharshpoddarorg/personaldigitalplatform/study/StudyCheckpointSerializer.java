package io.github.saharshpoddarorg.personaldigitalplatform.study;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteReference;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.RecapRequest;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.SearchNotes;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.SelectNote;
import io.github.saharshpoddarorg.personaldigitalplatform.revision.GuidedRevision;
import io.github.saharshpoddarorg.personaldigitalplatform.study.ExplorationSessions.Outcome;
import io.github.saharshpoddarorg.personaldigitalplatform.text.TextChecks;
import org.jetbrains.annotations.NotNull;

import java.io.*;
import java.util.*;

/** Reads and writes the sample checkpoint payload, excluding the file checksum. */
public final class StudyCheckpointSerializer
{

    public static final int MAX_PAYLOAD_BYTES = 1024 * 1024;
    // Persisted identifiers: data type / layout version / execution mode.
    // Use the oldest layout that represents the session history.
    private static final String OPEN_SESSIONS_ONLY_HEADER = "sample-study/1/NON_AI";
    private static final String SESSION_STATUS_HEADER = "sample-study/2/NON_AI";
    private static final String REVIEW_HEADER = "sample-study/4/NON_AI";
    private static final String ENHANCEMENT_HEADER = "sample-study/3/NON_AI";
    private static final String VISIT_ENHANCEMENT = "ENHANCEMENT";
    private static final int ENHANCEMENT_FRAME = 2;
    private static final String SESSION_OPEN = "OPEN";
    private static final String SESSION_COMPLETED = "COMPLETED";
    private static final String SESSION_ABANDONED = "ABANDONED";
    private static final String VISIT_SEARCH = "SEARCH";
    private static final String VISIT_NOTE = "NOTE";
    private static final String VISIT_REVISION = "REVISION";
    private static final int MAX_ITEMS = 1024;

    private static final String REVIEWED = "REVIEWED";
    private static final String APPROVED = "APPROVED";
    private static final String REJECTED = "REJECTED";
    private static final String APPLIED = "APPLIED";

    private final String sampleRootPath;

    public StudyCheckpointSerializer(@NotNull String sampleRootPath)
    {
        this.sampleRootPath = sampleRootPath;
    }

    /** Reject oversized saves before allocating space for the rest of the sessions. */
    private static final class CheckpointBuffer extends OutputStream
    {

        private final ByteArrayOutputStream bytes = new ByteArrayOutputStream();

        @Override
        public void write(int value) throws IOException
        {
            requireSpace(1);
            bytes.write(value);
        }

        @Override
        public void write(byte[] data, int offset, int length) throws IOException
        {
            requireSpace(length);
            bytes.write(data, offset, length);
        }

        private void requireSpace(int length) throws IOException
        {
            if (length > MAX_PAYLOAD_BYTES - bytes.size()) {
                throw new IOException("Save too large");
            }
        }
    }

    public byte @NotNull [] serialize(@NotNull ExplorationSessions sessions) throws IOException
    {
        var buffer = new CheckpointBuffer();
        var out = new DataOutputStream(buffer);
        var outcomes = sessions.outcomes();
        boolean reviewed =
                sessions.allSessions()
                        .stream()
                        .anyMatch(session ->
                                session.draft()
                                        .flatMap(ExplorationSession.Draft::review)
                                        .isPresent());
        boolean enhanced =
                reviewed ||
                        sessions.allSessions()
                                .stream()
                                .flatMap(session -> session.history().stream())
                                .anyMatch(visit -> visit.kind() == Visit.Kind.ENHANCEMENT);
        boolean includesSessionStatus = enhanced || !outcomes.isEmpty();
        String header = includesSessionStatus ? SESSION_STATUS_HEADER : OPEN_SESSIONS_ONLY_HEADER;
        if (enhanced) {
            header = reviewed ? REVIEW_HEADER : ENHANCEMENT_HEADER;
        }
        out.writeUTF(header);
        out.writeUTF(sampleRootPath);
        out.writeInt(sessions.activeNumber());
        out.writeInt(validateItemCount(sessions.count()));
        int number = 0;
        for (var session : sessions.allSessions()) {
            number++;
            if (includesSessionStatus) {
                var outcome = outcomes.get(number);
                out.writeUTF(switch (outcome) {
                    case null -> SESSION_OPEN;
                    case COMPLETED -> SESSION_COMPLETED;
                    case ABANDONED -> SESSION_ABANDONED;
                });
                if (outcome != null) {
                    continue;
                }
            }
            writeSession(out, session, reviewed);
        }
        return buffer.bytes.toByteArray();
    }

    @NotNull
    public SavedStudy deserialize(byte @NotNull [] bytes) throws IOException
    {
        if (bytes.length > MAX_PAYLOAD_BYTES) {
            throw new IOException("Save too large");
        }
        var in = new DataInputStream(new ByteArrayInputStream(bytes));
        String header = in.readUTF();
        boolean includesSessionStatus = switch (header) {
            case OPEN_SESSIONS_ONLY_HEADER -> false;
            case SESSION_STATUS_HEADER, ENHANCEMENT_HEADER, REVIEW_HEADER -> true;
            default -> throw new IOException("Unsupported checkpoint header");
        };
        if (!sampleRootPath.equals(in.readUTF())) {
            throw new IOException("Checkpoint belongs to another sample directory");
        }
        int active = in.readInt();
        int size = validateItemCount(in.readInt());
        if (active < 1 || active > size) {
            throw new IOException("Invalid active session");
        }
        var outcomes = new HashMap<Integer, Outcome>();
        var sessions = new ArrayList<SavedStudy.Session>();
        try {
            for (int index = 0; index < size; index++) {
                String state = includesSessionStatus ? in.readUTF() : SESSION_OPEN;
                if (SESSION_OPEN.equals(state)) {
                    sessions.add(readSession(in, header));
                }
                else {
                    if (index + 1 == active) {
                        throw new IOException("Closed active session");
                    }
                    outcomes.put(index + 1, switch (state) {
                        case SESSION_COMPLETED -> Outcome.COMPLETED;
                        case SESSION_ABANDONED -> Outcome.ABANDONED;
                        default -> throw new IOException("Unknown session outcome");
                    });
                    sessions.add(
                            new SavedStudy.Session(
                                    Optional.empty(),
                                    Optional.empty(),
                                    List.of(),
                                    List.of()));
                }
            }
        }
        catch (IllegalArgumentException invalidField) {
            throw new IOException("Invalid saved field", invalidField);
        }
        if (in.available() != 0) {
            throw new IOException("Trailing checkpoint data");
        }
        return new SavedStudy(active, List.copyOf(sessions), Map.copyOf(outcomes));
    }

    private void writeSession(@NotNull DataOutputStream out, @NotNull ExplorationSession session, boolean reviewed)
            throws IOException
    {
        out.writeUTF(session.objectiveLabel().orElse(""));
        var currentDraft = session.draft();
        out.writeBoolean(currentDraft.isPresent());
        if (currentDraft.isPresent()) {
            var draft = currentDraft.get();
            writeView(out, draft.original());
            out.writeUTF(draft.text());
            if (reviewed) {
                out.writeBoolean(draft.review().isPresent());
                if (draft.review().isPresent()) {
                    var review = draft.review().get();
                    out.writeUTF(switch (review.status()) {
                        case REVIEWED -> "REVIEWED";
                        case APPROVED -> "APPROVED";
                        case REJECTED -> "REJECTED";
                        case APPLIED -> "APPLIED";
                    });
                    out.writeUTF(review.id());
                    out.writeUTF(review.version());
                }
            }
        }
        var navigation = session.navigation();
        var frames = navigation.framesFromCurrent();
        out.writeInt(validateItemCount(frames.size()));
        for (var frame : frames) {
            writeFrame(out, frame);
        }
        var history = navigation.history();
        out.writeInt(validateItemCount(history.size()));
        for (var visit : history) {
            writeVisit(out, visit);
        }
    }

    @NotNull
    private SavedStudy.Session readSession(@NotNull DataInputStream in, @NotNull String header) throws IOException
    {
        boolean reviewed = header.equals(REVIEW_HEADER);
        boolean enhanced = reviewed || header.equals(ENHANCEMENT_HEADER);
        var objective = readOptionalString(in);
        objective.ifPresent(label -> TextChecks.requireNonBlank(label, "Blank saved objective"));
        Optional<SavedStudy.Draft> draft = getDraft(in, reviewed);
        var frames = createFrames(in, enhanced, draft);
        var history = createHistory(in, enhanced);
        if (frames.size() > history.size()) {
            throw new IOException("Invalid navigation state");
        }
        return new SavedStudy.Session(objective, draft, List.copyOf(frames), List.copyOf(history));
    }

    @NotNull
    private Optional<SavedStudy.Draft> getDraft(@NotNull DataInputStream in, boolean reviewed) throws IOException
    {
        Optional<SavedStudy.Draft> draft = Optional.empty();
        if (!in.readBoolean()) {
            return draft;
        }
        var origin = readNoteView(in);
        var text = TextChecks.requireNonBlank(in.readUTF(), "Blank saved draft");
        Optional<EnhancementReview> review = Optional.empty();
        if (reviewed && in.readBoolean()) {
            var status = switch (in.readUTF()) {
                case REVIEWED -> EnhancementReview.Status.REVIEWED;
                case APPROVED -> EnhancementReview.Status.APPROVED;
                case REJECTED -> EnhancementReview.Status.REJECTED;
                case APPLIED -> EnhancementReview.Status.APPLIED;
                default -> throw new IOException("Unknown enhancement decision");
            };
            review = Optional.of(new EnhancementReview(status, in.readUTF(), in.readUTF()));
        }
        return Optional.of(new SavedStudy.Draft(origin, text, review));
    }

    @NotNull
    private ArrayList<SavedStudy.Frame> createFrames(@NotNull DataInputStream in, boolean enhanced, Optional<SavedStudy.Draft> draft) throws IOException
    {
        var frames = new ArrayList<SavedStudy.Frame>();
        for (int left = validateItemCount(in.readInt()); left > 0; left--) {
            frames.add(readFrame(in, enhanced, draft));
        }
        return frames;
    }

    @NotNull
    private ArrayList<Visit> createHistory(@NotNull DataInputStream in, boolean enhanced) throws IOException
    {
        var history = new ArrayList<Visit>();
        for (int left = validateItemCount(in.readInt()); left > 0; left--) {
            history.add(readVisit(in, enhanced));
        }
        return history;
    }

    private void writeFrame(@NotNull DataOutputStream out, @NotNull StudyFrame frame) throws IOException
    {
        switch (frame) {
            case RecapView view -> {
                out.writeBoolean(false);
                writeView(out, view);
            }
            case StudyFrame.Enhancement _ -> out.writeByte(ENHANCEMENT_FRAME);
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

    @NotNull
    private SavedStudy.Frame readFrame(
            @NotNull DataInputStream in, boolean enhanced, @NotNull Optional<SavedStudy.Draft> draft)
            throws IOException
    {
        int tag = in.readUnsignedByte();
        if (enhanced && tag == ENHANCEMENT_FRAME && draft.isPresent()) {
            return new SavedStudy.Frame(draft.get().origin(), Optional.empty(), true);
        }
        if (tag > 1) {
            throw new IOException("Invalid frame or missing enhancement draft");
        }
        if (tag == 0) {
            return new SavedStudy.Frame(readView(in), Optional.empty());
        }
        var view = readNoteView(in);
        var position = new GuidedRevision.Position(in.readInt(), in.readBoolean(), readOptionalString(in));
        return new SavedStudy.Frame(view, Optional.of(position));
    }

    private void writeVisit(@NotNull DataOutputStream out, @NotNull Visit visit) throws IOException
    {
        out.writeUTF(switch (visit.kind()) {
            case SEARCH -> VISIT_SEARCH;
            case NOTE -> VISIT_NOTE;
            case REVISION -> VISIT_REVISION;
            case ENHANCEMENT -> VISIT_ENHANCEMENT;
        });
        writeRequest(out, visit.request());
        out.writeUTF(visit.subject());
    }

    @NotNull
    private Visit readVisit(@NotNull DataInputStream in, boolean enhanced) throws IOException
    {
        var kind = switch (in.readUTF()) {
            case VISIT_SEARCH -> Visit.Kind.SEARCH;
            case VISIT_NOTE -> Visit.Kind.NOTE;
            case VISIT_REVISION -> Visit.Kind.REVISION;
            case VISIT_ENHANCEMENT -> {
                if (!enhanced) {
                    throw new IOException("Unexpected enhancement");
                }
                yield Visit.Kind.ENHANCEMENT;
            }
            default -> throw new IOException("Unknown visit kind");
        };
        var request = readRequest(in);
        String subject = in.readUTF();
        return new Visit(kind, subject, request);
    }

    private int validateItemCount(int size) throws IOException
    {
        if (size < 0 || size > MAX_ITEMS) {
            throw new IOException("Checkpoint limit exceeded");
        }
        return size;
    }

    @NotNull
    private Optional<String> readOptionalString(@NotNull DataInputStream in) throws IOException
    {
        return Optional.of(in.readUTF())
                .filter(text -> !text.isEmpty());
    }

    private void writeRequest(@NotNull DataOutputStream out, @NotNull RecapRequest request) throws IOException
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
    private RecapRequest readRequest(@NotNull DataInputStream in) throws IOException
    {
        if (in.readBoolean()) {
            return new SearchNotes(in.readUTF());
        }
        return new SelectNote(new NoteReference(in.readUTF()));
    }

    private void writeView(@NotNull DataOutputStream out, @NotNull RecapView view) throws IOException
    {
        writeRequest(out, view.request());
        out.write(CheckpointDigests.version(view));
    }

    @NotNull
    private SavedStudy.View readNoteView(@NotNull DataInputStream in) throws IOException
    {
        var view = readView(in);
        if (!(view.request() instanceof SelectNote)) {
            throw new IOException("Expected a saved note selection");
        }
        return view;
    }

    @NotNull
    private SavedStudy.View readView(@NotNull DataInputStream in) throws IOException
    {
        var request = readRequest(in);
        var version = new byte[CheckpointDigests.VIEW_VERSION_BYTES];
        in.readFully(version);
        return new SavedStudy.View(request, version);
    }
}
