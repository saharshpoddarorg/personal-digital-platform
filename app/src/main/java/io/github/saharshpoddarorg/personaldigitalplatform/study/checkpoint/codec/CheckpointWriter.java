package io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.codec;

import io.github.saharshpoddarorg.personaldigitalplatform.recap.request.RecapRequest;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.request.SearchNotes;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.request.SelectNote;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.EnhancementFrame;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.EnhancementReview;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.RecapView;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.ReviewStatus;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.RevisionFrame;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.SessionDraft;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.SessionOutcome;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.StudyFrame;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.Visit;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.VisitKind;
import io.github.saharshpoddarorg.personaldigitalplatform.study.session.ExplorationSession;
import io.github.saharshpoddarorg.personaldigitalplatform.study.session.ExplorationSessions;
import org.jetbrains.annotations.NotNull;

import java.io.DataOutputStream;
import java.io.IOException;
import java.io.UTFDataFormatException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Encodes one payload. Keep live sessions unchanged during write. */
public final class CheckpointWriter
{

    @NotNull private final PayloadMeter meter = new PayloadMeter();
    @NotNull private final DataOutputStream out = new DataOutputStream(meter);
    @NotNull private final ExplorationSessions source;
    private boolean started;
    private int sessionNumber;

    public CheckpointWriter(@NotNull ExplorationSessions source)
    {
        this.source = source;
    }

    public byte @NotNull [] write(@NotNull String sampleRootPath) throws IOException
    {
        if (started) {
            throw new IllegalStateException("A checkpoint writer can only write one payload");
        }
        started = true;
        var sessions = source.allSessions();
        var outcomes = source.outcomes();
        var layout = layoutForSessions(sessions, outcomes);
        out.writeUTF(layout.header());
        writeText(sampleRootPath, CheckpointLimit.SAMPLE_ROOT);
        out.writeInt(source.activeNumber());
        writeCount(sessions.size(), CheckpointLimit.SESSIONS);
        for (var session : sessions) {
            sessionNumber++;
            meter.beginSession();
            if (layout.includesSessionStatus()) {
                var outcome = outcomes.get(sessionNumber);
                out.writeUTF(switch (outcome) {
                    case null -> CheckpointFormat.SESSION_OPEN;
                    case COMPLETED -> CheckpointFormat.SESSION_COMPLETED;
                    case ABANDONED -> CheckpointFormat.SESSION_ABANDONED;
                });
                if (outcome != null) {
                    meter.endSession(0);
                    continue;
                }
            }
            writeSession(session, layout);
        }
        return meter.finish();
    }

    private void writeCount(int count, @NotNull CheckpointLimit limit) throws IOException
    {
        if (count > CheckpointFormat.MAX_ITEMS) {
            throw new CheckpointLimitExceeded(limit, sessionNumber);
        }
        out.writeInt(count);
    }

    private void writeText(@NotNull String value, @NotNull CheckpointLimit field) throws IOException
    {
        try {
            long start = meter.size();
            out.writeUTF(value);
            if (field == CheckpointLimit.OBJECTIVE || field == CheckpointLimit.DRAFT
                    || field == CheckpointLimit.RESPONSE) {
                meter.recordText(start);
            }
        }
        catch (UTFDataFormatException tooLong) {
            throw new CheckpointLimitExceeded(field, sessionNumber);
        }
    }

    /** Use the oldest layout capable of representing all sessions. */
    @NotNull
    private CheckpointLayout layoutForSessions(
            @NotNull List<ExplorationSession> sessions, @NotNull Map<Integer, SessionOutcome> outcomes)
    {
        var selected = outcomes.isEmpty() ? CheckpointLayout.OPEN_SESSIONS : CheckpointLayout.SESSION_STATUS;
        for (var session : sessions) {
            if (session.draft()
                    .flatMap(SessionDraft::review)
                    .isPresent()) {
                return CheckpointLayout.REVIEWS;
            }
            if (session.history()
                    .stream()
                    .anyMatch(visit -> visit.kind() == VisitKind.ENHANCEMENT)) {
                selected = CheckpointLayout.ENHANCEMENTS;
            }
        }
        return selected;
    }

    private void writeSession(@NotNull ExplorationSession session, @NotNull CheckpointLayout layout) throws IOException
    {
        writeText(session.objectiveLabel().orElse(""), CheckpointLimit.OBJECTIVE);
        writeDraft(session.draft(), layout);
        var navigation = session.navigation();
        var frames = navigation.framesFromCurrent();
        writeCount(frames.size(), CheckpointLimit.PATH);
        for (var frame : frames) {
            writeFrame(frame);
        }
        var history = navigation.history();
        writeCount(history.size(), CheckpointLimit.HISTORY);
        long start = meter.size();
        for (var visit : history) {
            writeVisit(visit);
        }
        meter.endSession(meter.size() - start);
    }

    private void writeDraft(@NotNull Optional<SessionDraft> draft, @NotNull CheckpointLayout layout) throws IOException
    {
        out.writeBoolean(draft.isPresent());
        if (draft.isEmpty()) {
            return;
        }
        var value = draft.get();
        writeView(value.original());
        writeText(value.text(), CheckpointLimit.DRAFT);
        if (layout.includesReviews()) {
            writeReview(value.review());
        }
    }

    private void writeReview(@NotNull Optional<EnhancementReview> review) throws IOException
    {
        out.writeBoolean(review.isPresent());
        if (review.isEmpty()) {
            return;
        }
        var value = review.get();
        out.writeUTF(switch (value.status()) {
            case ReviewStatus.REVIEWED -> CheckpointFormat.STATUS_REVIEWED;
            case ReviewStatus.APPROVED -> CheckpointFormat.STATUS_APPROVED;
            case ReviewStatus.REJECTED -> CheckpointFormat.STATUS_REJECTED;
            case ReviewStatus.APPLIED -> CheckpointFormat.STATUS_APPLIED;
        });
        out.writeUTF(value.id());
        out.writeUTF(value.version());
    }

    private void writeFrame(@NotNull StudyFrame frame) throws IOException
    {
        switch (frame) {
            case RecapView view -> {
                out.writeBoolean(false);
                writeView(view);
            }
            case EnhancementFrame _ -> out.writeByte(CheckpointFormat.ENHANCEMENT_FRAME);
            case RevisionFrame revision -> {
                out.writeBoolean(true);
                writeView(revision.origin());
                var position = revision.exercise().position();
                out.writeInt(position.number());
                out.writeBoolean(position.revealed());
                writeText(position.response().orElse(""), CheckpointLimit.RESPONSE);
            }
        }
    }

    private void writeVisit(@NotNull Visit visit) throws IOException
    {
        out.writeUTF(switch (visit.kind()) {
            case SEARCH -> CheckpointFormat.VISIT_SEARCH;
            case NOTE -> CheckpointFormat.VISIT_NOTE;
            case REVISION -> CheckpointFormat.VISIT_REVISION;
            case ENHANCEMENT -> CheckpointFormat.VISIT_ENHANCEMENT;
        });
        writeRequest(visit.request());
        writeText(visit.subject(), CheckpointLimit.SUBJECT);
    }

    private void writeRequest(@NotNull RecapRequest request) throws IOException
    {
        switch (request) {
            case SearchNotes search -> {
                out.writeBoolean(true);
                writeText(search.topic(), CheckpointLimit.TOPIC);
            }
            case SelectNote selection -> {
                out.writeBoolean(false);
                writeText(selection.reference().value(), CheckpointLimit.REFERENCE);
            }
        }
    }

    private void writeView(@NotNull RecapView view) throws IOException
    {
        writeRequest(view.request());
        try {
            out.write(CheckpointDigests.version(view));
        }
        catch (UTFDataFormatException tooLong) {
            throw new CheckpointLimitExceeded(CheckpointLimit.SOURCE_FIELD, sessionNumber);
        }
    }
}
