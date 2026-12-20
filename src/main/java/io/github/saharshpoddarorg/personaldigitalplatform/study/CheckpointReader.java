package io.github.saharshpoddarorg.personaldigitalplatform.study;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteReference;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.RecapRequest;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.SearchNotes;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.SelectNote;
import io.github.saharshpoddarorg.personaldigitalplatform.revision.GuidedRevision;
import io.github.saharshpoddarorg.personaldigitalplatform.study.ExplorationSessions.Outcome;
import io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.CheckpointBuffer;
import io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.CheckpointLayout;
import io.github.saharshpoddarorg.personaldigitalplatform.text.TextChecks;
import org.jetbrains.annotations.NotNull;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static io.github.saharshpoddarorg.personaldigitalplatform.study.CheckpointFormat.*;

/** One input stream and one verified layout per payload. */
public final class CheckpointReader
{

    @NotNull private final DataInputStream in;
    @NotNull private final CheckpointLayout layout;

    public CheckpointReader(byte @NotNull [] bytes) throws IOException
    {
        if (bytes.length > CheckpointBuffer.MAX_PAYLOAD_BYTES) {
            throw new IOException("Save too large");
        }
        in = new DataInputStream(new ByteArrayInputStream(bytes));
        layout = CheckpointLayout.fromHeader(in.readUTF());
    }

    @NotNull
    public SavedStudy read(@NotNull String sampleRootPath) throws IOException
    {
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
                String state = layout.includesSessionStatus() ? in.readUTF() : SESSION_OPEN;
                if (SESSION_OPEN.equals(state)) {
                    sessions.add(readSession());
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

    @NotNull
    private SavedStudy.Session readSession() throws IOException
    {
        var objective = readOptionalString();
        objective.ifPresent(label -> TextChecks.requireNonBlank(label, "Blank saved objective"));
        Optional<SavedStudy.Draft> draft = readDraft();
        var frames = readFrames(draft);
        var history = readHistory();
        if (frames.size() > history.size()) {
            throw new IOException("Invalid navigation state");
        }
        return new SavedStudy.Session(objective, draft, frames, history);
    }

    @NotNull
    private Optional<SavedStudy.Draft> readDraft() throws IOException
    {
        if (!in.readBoolean()) {
            return Optional.empty();
        }
        var origin = readNoteView();
        var text = TextChecks.requireNonBlank(in.readUTF(), "Blank saved draft");
        Optional<EnhancementReview> review = Optional.empty();
        if (layout.includesReviews() && in.readBoolean()) {
            var status = switch (in.readUTF()) {
                case STATUS_REVIEWED -> EnhancementReview.Status.REVIEWED;
                case STATUS_APPROVED -> EnhancementReview.Status.APPROVED;
                case STATUS_REJECTED -> EnhancementReview.Status.REJECTED;
                case STATUS_APPLIED -> EnhancementReview.Status.APPLIED;
                default -> throw new IOException("Unknown enhancement decision");
            };
            review = Optional.of(new EnhancementReview(status, in.readUTF(), in.readUTF()));
        }
        return Optional.of(new SavedStudy.Draft(origin, text, review));
    }

    @NotNull
    private List<SavedStudy.Frame> readFrames(@NotNull Optional<SavedStudy.Draft> draft) throws IOException
    {
        var frames = new ArrayList<SavedStudy.Frame>();
        for (int left = validateItemCount(in.readInt()); left > 0; left--) {
            frames.add(readFrame(draft));
        }
        return List.copyOf(frames);
    }

    @NotNull
    private List<Visit> readHistory() throws IOException
    {
        var history = new ArrayList<Visit>();
        for (int left = validateItemCount(in.readInt()); left > 0; left--) {
            history.add(readVisit());
        }
        return List.copyOf(history);
    }

    @NotNull
    private SavedStudy.Frame readFrame(@NotNull Optional<SavedStudy.Draft> draft) throws IOException
    {
        int tag = in.readUnsignedByte();
        if (layout.includesEnhancements() && tag == ENHANCEMENT_FRAME && draft.isPresent()) {
            return new SavedStudy.Frame(draft.get().origin(), Optional.empty(), true);
        }
        if (tag > 1) {
            throw new IOException("Invalid frame or missing enhancement draft");
        }
        if (tag == 0) {
            return new SavedStudy.Frame(readView(), Optional.empty());
        }
        var view = readNoteView();
        var position = new GuidedRevision.Position(in.readInt(), in.readBoolean(), readOptionalString());
        return new SavedStudy.Frame(view, Optional.of(position));
    }

    @NotNull
    private Visit readVisit() throws IOException
    {
        var kind = switch (in.readUTF()) {
            case VISIT_SEARCH -> Visit.Kind.SEARCH;
            case VISIT_NOTE -> Visit.Kind.NOTE;
            case VISIT_REVISION -> Visit.Kind.REVISION;
            case VISIT_ENHANCEMENT -> {
                if (!layout.includesEnhancements()) {
                    throw new IOException("Unexpected enhancement");
                }
                yield Visit.Kind.ENHANCEMENT;
            }
            default -> throw new IOException("Unknown visit kind");
        };
        var request = readRequest();
        String subject = in.readUTF();
        return new Visit(kind, subject, request);
    }

    @NotNull
    private Optional<String> readOptionalString() throws IOException
    {
        return Optional.of(in.readUTF())
                .filter(text -> !text.isEmpty());
    }

    @NotNull
    private RecapRequest readRequest() throws IOException
    {
        if (in.readBoolean()) {
            return new SearchNotes(in.readUTF());
        }
        return new SelectNote(new NoteReference(in.readUTF()));
    }

    @NotNull
    private SavedStudy.View readNoteView() throws IOException
    {
        var view = readView();
        if (!(view.request() instanceof SelectNote)) {
            throw new IOException("Expected a saved note selection");
        }
        return view;
    }

    @NotNull
    private SavedStudy.View readView() throws IOException
    {
        var request = readRequest();
        var version = new byte[CheckpointDigests.VIEW_VERSION_BYTES];
        in.readFully(version);
        return new SavedStudy.View(request, version);
    }
}
