package io.github.saharshpoddarorg.personaldigitalplatform.study;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteReference;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.request.RecapRequest;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.request.SearchNotes;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.request.SelectNote;
import io.github.saharshpoddarorg.personaldigitalplatform.revision.RevisionPosition;
import io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.CheckpointBuffer;
import io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.CheckpointLayout;
import io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.SavedDraft;
import io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.SavedFrame;
import io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.SavedSession;
import io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.SavedStudy;
import io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.SavedView;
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
        var outcomes = new HashMap<Integer, SessionOutcome>();
        var sessions = new ArrayList<SavedSession>();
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
                        case SESSION_COMPLETED -> SessionOutcome.COMPLETED;
                        case SESSION_ABANDONED -> SessionOutcome.ABANDONED;
                        default -> throw new IOException("Unknown session outcome");
                    });
                    sessions.add(
                            new SavedSession(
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
    private SavedSession readSession() throws IOException
    {
        var objective = readOptionalString();
        objective.ifPresent(label -> TextChecks.requireNonBlank(label, "Blank saved objective"));
        Optional<SavedDraft> draft = readDraft();
        var frames = readFrames(draft);
        var history = readHistory();
        if (frames.size() > history.size()) {
            throw new IOException("Invalid navigation state");
        }
        return new SavedSession(objective, draft, frames, history);
    }

    @NotNull
    private Optional<SavedDraft> readDraft() throws IOException
    {
        if (!in.readBoolean()) {
            return Optional.empty();
        }
        var origin = readNoteView();
        var text = TextChecks.requireNonBlank(in.readUTF(), "Blank saved draft");
        Optional<EnhancementReview> review = Optional.empty();
        if (layout.includesReviews() && in.readBoolean()) {
            var status = switch (in.readUTF()) {
                case STATUS_REVIEWED -> ReviewStatus.REVIEWED;
                case STATUS_APPROVED -> ReviewStatus.APPROVED;
                case STATUS_REJECTED -> ReviewStatus.REJECTED;
                case STATUS_APPLIED -> ReviewStatus.APPLIED;
                default -> throw new IOException("Unknown enhancement decision");
            };
            review = Optional.of(new EnhancementReview(status, in.readUTF(), in.readUTF()));
        }
        return Optional.of(new SavedDraft(origin, text, review));
    }

    @NotNull
    private List<SavedFrame> readFrames(@NotNull Optional<SavedDraft> draft) throws IOException
    {
        var frames = new ArrayList<SavedFrame>();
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
    private SavedFrame readFrame(@NotNull Optional<SavedDraft> draft) throws IOException
    {
        int tag = in.readUnsignedByte();
        if (layout.includesEnhancements() && tag == ENHANCEMENT_FRAME && draft.isPresent()) {
            return new SavedFrame(draft.get().origin(), Optional.empty(), true);
        }
        if (tag > 1) {
            throw new IOException("Invalid frame or missing enhancement draft");
        }
        if (tag == 0) {
            return new SavedFrame(readView(), Optional.empty());
        }
        var view = readNoteView();
        var position = new RevisionPosition(in.readInt(), in.readBoolean(), readOptionalString());
        return new SavedFrame(view, Optional.of(position));
    }

    @NotNull
    private Visit readVisit() throws IOException
    {
        var kind = switch (in.readUTF()) {
            case VISIT_SEARCH -> VisitKind.SEARCH;
            case VISIT_NOTE -> VisitKind.NOTE;
            case VISIT_REVISION -> VisitKind.REVISION;
            case VISIT_ENHANCEMENT -> {
                if (!layout.includesEnhancements()) {
                    throw new IOException("Unexpected enhancement");
                }
                yield VisitKind.ENHANCEMENT;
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
    private SavedView readNoteView() throws IOException
    {
        var view = readView();
        if (!(view.request() instanceof SelectNote)) {
            throw new IOException("Expected a saved note selection");
        }
        return view;
    }

    @NotNull
    private SavedView readView() throws IOException
    {
        var request = readRequest();
        var version = new byte[CheckpointDigests.VIEW_VERSION_BYTES];
        in.readFully(version);
        return new SavedView(request, version);
    }
}
