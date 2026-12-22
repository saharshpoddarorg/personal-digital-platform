package io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.codec;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.NoteReference;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.note.RecapNote;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.note.RevisionQuestion;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.request.SearchNotes;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.request.SelectNote;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.result.NoteFound;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.result.SearchResults;
import io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.StudyCheckpoints;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.EnhancementFrame;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.EnhancementReview;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.NoteView;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.ReviewStatus;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.SearchView;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.SessionDraft;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.SessionOutcome;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.VisitKind;
import io.github.saharshpoddarorg.personaldigitalplatform.study.session.ExplorationSessions;
import io.github.saharshpoddarorg.personaldigitalplatform.study.session.VisitFieldExceeded;
import io.github.saharshpoddarorg.personaldigitalplatform.workflow.ExecutionMode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StudyCheckpointSerializerTest
{

    @ParameterizedTest
    @ValueSource(strings = {"a", "漢", "\0", "😀"})
    void admissionMatchesWriteUtfAtTheExactBoundary(String unit) throws IOException
    {
        int width = switch (unit) {
            case "a" -> 1;
            case "漢" -> 3;
            case "\0" -> 2;
            default -> 6;
        };
        String topic = "a".repeat(65535 - width) + unit;
        var sessions = StudyCheckpoints.newSessions();
        sessions.startNewSession();
        sessions.restartActiveSession();
        var active = sessions.active();
        var results = new SearchResults(List.of());
        active.visit(new SearchView(new SearchNotes(topic), results));
        var oversized = new SearchView(new SearchNotes(topic + "x"), results);
        assertThrows(VisitFieldExceeded.class, () -> active.visit(oversized));
        active.back();
        assertEquals(1, active.history().size());
        serializer.serialize(sessions);

        var memory = new ExplorationSessions();
        memory.active().visit(oversized);
        memory.active().back();
        var failure = assertThrows(CheckpointLimitExceeded.class, () -> serializer.serialize(memory));
        assertEquals(CheckpointLimit.TOPIC, failure.limit());
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void checksBothTitleAndReferenceBeforePushingANote(boolean title)
    {
        String large = "漢".repeat(21846);
        var request = new SelectNote(new NoteReference(title ? "one.md" : large));
        var note = new RecapNote(title ? large : "One", "sample", Optional.empty());
        var view = new NoteView(request, new NoteFound(note), List.of());
        var active = StudyCheckpoints.newSessions().active();
        assertThrows(VisitFieldExceeded.class, () -> active.visit(view));
        assertEquals(List.of(), active.history());
        assertEquals(List.of(), active.navigation().framesFromCurrent());
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void writerStillChecksUnboundedInMemoryVisits(boolean back)
    {
        var sessions = new ExplorationSessions();
        var view = new SearchView(new SearchNotes("topic"), new SearchResults(List.of()));
        for (int i = 0; i <= CheckpointFormat.MAX_ITEMS; i++) {
            sessions.active().visit(view);
            if (back) {
                sessions.active().back();
            }
        }
        var serializer = new StudyCheckpointSerializer("sample");
        var failure = assertThrows(CheckpointLimitExceeded.class, () -> serializer.serialize(sessions));
        assertEquals(back ? CheckpointLimit.HISTORY : CheckpointLimit.PATH, failure.limit());
    }

    @Test
    void viewVersionMatchesThePersistedDigestWidth()
    {
        assertEquals(32, CheckpointDigests.VIEW_VERSION_BYTES);
        assertEquals(CheckpointDigests.VIEW_VERSION_BYTES, CheckpointDigests.digest()
                .digest().length);
    }

    // Version 1 payload, one session with one empty search for "topic". No file checksum.
    private static final byte[] V1_SEARCH = HexFormat.of()
            .parseHex(
            "001573616d706c652d73747564792f312f4e4f4e5f4149000673616d706c650000000100"
            + "0000010000000000000100010005746f706963e3b0c44298fc1c149afbf4c8996fb92427"
            + "ae41e4649b934ca495991b7852b855000000010006534541524348010005746f70696300"
            + "05746f706963");

    // Two closed slots followed by an empty active session.
    private static final byte[] V2_OUTCOMES = HexFormat.of()
            .parseHex(
            "001573616d706c652d73747564792f322f4e4f4e5f4149000673616d706c650000000300"
            + "0000030009434f4d504c4554454400094142414e444f4e454400044f50454e0000000000"
            + "000000000000");

    // Frozen at 28ac698. Session 1 has a preview, session 2 is active and empty.
    private static final byte[] V3_PREVIEW = HexFormat.of().parseHex(
            "001573616d706c652d73747564792f332f4e4f4e5f4149000673616d706c65000000020000000200044f5045"
            + "4e0000010000066f6e652e6d6412b849351c2246c98494ad0d87fe7e8712329223a9a66f5b34f01814135a52"
            + "0700084164646974696f6e000000010200000001000b454e48414e43454d454e540000066f6e652e6d640003"
            + "4f6e6500044f50454e0000000000000000000000");

    // Same sessions after approving a fixed review identity.
    private static final byte[] V4_APPROVED = HexFormat.of().parseHex(
            "001573616d706c652d73747564792f342f4e4f4e5f4149000673616d706c65000000020000000200044f5045"
            + "4e0000010000066f6e652e6d6412b849351c2246c98494ad0d87fe7e8712329223a9a66f5b34f01814135a52"
            + "0700084164646974696f6e010008415050524f56454400103031323334353637383961626364656600406161"
            + "6161616161616161616161616161616161616161616161616161616161616161616161616161616161616161"
            + "616161616161616161616161616161616161000000010200000001000b454e48414e43454d454e540000066f"
            + "6e652e6d6400034f6e6500044f50454e0000000000000000000000");

    private final StudyCheckpointSerializer serializer = new StudyCheckpointSerializer("sample");

    @Test
    void readsAndWritesFrozenVersionOneBytes() throws IOException
    {
        var request = new SearchNotes("topic");
        var saved = serializer.deserialize(V1_SEARCH)
                .sessions()
                .getFirst();
        assertEquals(request, saved.frames()
                .getFirst()
                .view()
                .request());
        assertEquals(VisitKind.SEARCH, saved.history()
                .getFirst()
                .kind());

        var sessions = new ExplorationSessions();
        sessions.active()
                .navigation()
                .visit(new SearchView(request, new SearchResults(List.of())));
        assertArrayEquals(V1_SEARCH, serializer.serialize(sessions));
    }

    @Test
    void readsAndWritesFrozenVersionTwoBytes() throws IOException
    {
        var saved = serializer.deserialize(V2_OUTCOMES);
        assertEquals(3, saved.activeNumber());
        assertEquals(Map.of(1, SessionOutcome.COMPLETED, 2, SessionOutcome.ABANDONED), saved.outcomes());

        var sessions = new ExplorationSessions();
        sessions.closeActiveSession(SessionOutcome.COMPLETED);
        sessions.closeActiveSession(SessionOutcome.ABANDONED);
        assertArrayEquals(V2_OUTCOMES, serializer.serialize(sessions));
    }

    @Test
    void inactiveEnhancementAndReviewSelectTheOldestCompatibleLayout() throws IOException
    {
        var sessions = new ExplorationSessions();
        var delayed = new CheckpointWriter(sessions);
        var first = sessions.active();
        var request = new SelectNote(new NoteReference("one.md"));
        var note = new RecapNote("One", "sample", Optional.empty());
        var origin = new NoteView(request, new NoteFound(note), List.of());
        first.setDraft(new SessionDraft(origin, "Addition"));
        first.navigation().visit(new EnhancementFrame(origin));
        sessions.startNewSession();

        assertArrayEquals(V3_PREVIEW, serializer.serialize(sessions));
        var preview = serializer.deserialize(V3_PREVIEW);
        assertEquals(2, preview.activeNumber());
        assertEquals(Optional.empty(), preview.openSession(1).draft().orElseThrow().review());

        var review = new EnhancementReview(ReviewStatus.APPROVED, "0123456789abcdef", "a".repeat(64));
        first.setDraft(new SessionDraft(origin, "Addition", Optional.of(review)));
        assertArrayEquals(V4_APPROVED, serializer.serialize(sessions));
        assertArrayEquals(V4_APPROVED, delayed.write("sample"));
        var approved = serializer.deserialize(V4_APPROVED).openSession(1).draft().orElseThrow();
        assertEquals(Optional.of(review), approved.review());

        first.setDraft(new SessionDraft(origin, "Addition"));
        assertArrayEquals(V3_PREVIEW, serializer.serialize(sessions));
    }

    @Test
    void rejectsTrailingDataAfterACompleteCheckpoint()
    {
        var padded = Arrays.copyOf(V4_APPROVED, V4_APPROVED.length + 1);
        var failure = assertThrows(IOException.class, () -> serializer.deserialize(padded));
        assertEquals("Trailing checkpoint data", failure.getMessage());
    }

    @Test
    void writerRejectsAppendingAnotherPayload() throws IOException
    {
        var writer = new CheckpointWriter(new ExplorationSessions());
        writer.write("sample");
        assertThrows(IllegalStateException.class, () -> writer.write("sample"));
    }

    @Test
    void modifiedUtfLimitIsInclusiveAndReportsTheInactiveSession() throws IOException
    {
        var sessions = new ExplorationSessions();
        var first = sessions.active();
        String maximum = "漢".repeat(21845);
        first.setObjectiveLabel(maximum);
        sessions.startNewSession();
        var saved = serializer.deserialize(serializer.serialize(sessions));
        assertEquals(Optional.of(maximum), saved.openSession(1).objective());

        first.setObjectiveLabel(maximum + "x");
        var failure = assertThrows(CheckpointLimitExceeded.class, () -> serializer.serialize(sessions));
        assertEquals(CheckpointLimit.OBJECTIVE, failure.limit());
        assertEquals(1, failure.sessionNumber());
    }

    @ParameterizedTest
    @EnumSource(CheckpointLayout.class)
    void checkpointLimitAppliesAcrossIndividuallyValidFields(CheckpointLayout layout) throws IOException
    {
        var sessions = new ExplorationSessions();
        if (layout.includesSessionStatus()) {
            sessions.closeActiveSession(SessionOutcome.COMPLETED);
        }
        var first = sessions.active();
        var request = new SelectNote(new NoteReference("one.md"));
        var note = new RecapNote("One", "sample", Optional.empty());
        var view = new NoteView(request, new NoteFound(note), List.of(new RevisionQuestion("Q", "A")));
        first.visit(view);
        first.revision().start(ExecutionMode.NON_AI);
        first.revision().answer("漢");
        if (layout.includesEnhancements()) {
            var draft = new SessionDraft(view, "😀");
            if (layout.includesReviews()) {
                var review = new EnhancementReview(ReviewStatus.APPROVED, "0123456789abcdef", "a".repeat(64));
                draft = new SessionDraft(view, "😀", Optional.of(review));
            }
            first.setDraft(draft);
            first.navigation().visit(new EnhancementFrame(view));
        }
        sessions.startNewSession();
        for (int i = 0; i < 15; i++) {
            sessions.active()
                    .setObjectiveLabel("a".repeat(65535));
            sessions.startNewSession();
        }
        int limit = 1024 * 1024;
        int remaining = limit - serializer.serialize(sessions).length;
        sessions.active()
                .setObjectiveLabel("b".repeat(remaining - 1));
        assertEquals(limit - 1, serializer.serialize(sessions).length);
        sessions.active()
                .setObjectiveLabel("b".repeat(remaining));
        var exact = serializer.serialize(sessions);
        assertEquals(limit, exact.length);
        assertEquals(layout.header(), new DataInputStream(new ByteArrayInputStream(exact)).readUTF());
        sessions.active()
                .setObjectiveLabel("b".repeat(remaining + 1));
        var failure = assertThrows(CheckpointLimitExceeded.class, () -> serializer.serialize(sessions));
        assertEquals(CheckpointLimit.PAYLOAD, failure.limit());
        assertEquals(limit + 1, failure.payloadBytes());
        assertEquals(sessions.count(), failure.usage().size());
        // Two length-prefixed ASCII fields, active number and session count.
        int header = 2 + layout.header().length() + 2 + "sample".length() + 2 * Integer.BYTES;
        assertEquals(limit + 1 - header, failure.usage().stream().mapToLong(SessionUsage::bytes).sum());
        if (layout.includesSessionStatus()) {
            assertEquals(new SessionUsage(1, 11, 0, 0), failure.usage().getFirst());
        }
        var measured = failure.usage().get(layout.includesSessionStatus() ? 1 : 0);
        assertEquals(layout.includesEnhancements() ? 9 : 3, measured.editableBytes());
        // Each visit stores three UTF fields (kind, reference, title) and a request flag.
        assertEquals(layout.includesEnhancements() ? 71 : 44, measured.historyBytes());
        assertEquals(remaining + 1, failure.usage().getLast().editableBytes());

        sessions.active().setObjectiveLabel("Recovered");
        var saved = serializer.deserialize(serializer.serialize(sessions));
        assertEquals(Optional.of("Recovered"), saved.openSession(saved.activeNumber()).objective());
    }

    @ParameterizedTest
    @ValueSource(strings = {"other/1/NON_AI", "sample-study/5/NON_AI", "sample-study/1/BOUNDED_AI"})
    void rejectsUnsupportedHeadersBeforeReadingSessionData(String header) throws IOException
    {
        var bytes = new ByteArrayOutputStream();
        new DataOutputStream(bytes)
                .writeUTF(header);

        var failure = assertThrows(IOException.class, () -> serializer.deserialize(bytes.toByteArray()));
        assertEquals("Unsupported checkpoint header", failure.getMessage());
    }

    @Test
    void rejectsAnEnhancementFrameWithoutItsSessionDraft() throws IOException
    {
        var bytes = new ByteArrayOutputStream();
        var out = new DataOutputStream(bytes);
        out.writeUTF("sample-study/3/NON_AI");
        out.writeUTF("sample");
        out.writeInt(1);
        out.writeInt(1);
        out.writeUTF("OPEN");
        out.writeUTF("");
        out.writeBoolean(false);
        out.writeInt(1);
        out.writeByte(2);
        var failure = assertThrows(IOException.class, () -> serializer.deserialize(bytes.toByteArray()));
        assertEquals("Invalid frame or missing enhancement draft", failure.getMessage());
    }

    @Test
    void rejectsAnotherSampleDirectoryEvenWithASupportedHeader()
    {
        var other = new StudyCheckpointSerializer("other");
        var failure = assertThrows(IOException.class, () -> other.deserialize(V1_SEARCH));
        assertEquals("Checkpoint belongs to another sample directory", failure.getMessage());
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void blankSavedTextFailsDuringParsing(boolean hasDraft) throws IOException
    {
        var bytes = new ByteArrayOutputStream();
        var out = startSingleSession(bytes);
        out.writeUTF(hasDraft ? "" : " ");
        out.writeBoolean(hasDraft);
        if (hasDraft) {
            out.writeBoolean(false); // Note selection
            out.writeUTF("one");
            out.write(new byte[32]);
            out.writeUTF(" ");
        }
        out.writeInt(0); // Frames
        out.writeInt(0); // Visits

        var failure = assertThrows(IOException.class, () -> serializer.deserialize(bytes.toByteArray()));
        assertEquals("Invalid saved field", failure.getMessage());
    }

    @ParameterizedTest
    @ValueSource(strings = {"draft", "revision", "visit", "topic"})
    void rejectsInconsistentSearchDataBeforeRecovery(String invalidField) throws IOException
    {
        var bytes = new ByteArrayOutputStream();
        var out = startSingleSession(bytes);
        out.writeUTF(""); // No objective
        boolean draft = invalidField.equals("draft");
        out.writeBoolean(draft);
        if (draft) {
            writeSearchView(out);
            out.writeUTF("a draft");
        }
        out.writeInt(1); // One frame
        boolean revision = invalidField.equals("revision");
        out.writeBoolean(revision);
        writeSearchView(out);
        if (revision) {
            out.writeInt(1);
            out.writeBoolean(false);
            out.writeUTF("");
        }
        out.writeInt(1); // One visit
        out.writeUTF(invalidField.equals("visit") ? "NOTE" : "SEARCH");
        out.writeBoolean(true);
        out.writeUTF("topic");
        out.writeUTF(invalidField.equals("topic") ? "other" : "topic");

        assertThrows(IOException.class, () -> serializer.deserialize(bytes.toByteArray()));
    }

    private static DataOutputStream startSingleSession(ByteArrayOutputStream bytes) throws IOException
    {
        var out = new DataOutputStream(bytes);
        out.writeUTF("sample-study/1/NON_AI");
        out.writeUTF("sample");
        out.writeInt(1); // Active session
        out.writeInt(1); // Session count
        return out;
    }

    private static void writeSearchView(DataOutputStream out) throws IOException
    {
        out.writeBoolean(true);
        out.writeUTF("topic");
        out.write(new byte[32]);
    }

    @Test
    void rejectsUnknownOutcome()
    {
        var bytes = V2_OUTCOMES.clone();
        bytes[41] = 'X'; // First byte of COMPLETED.
        assertThrows(IOException.class, () -> serializer.deserialize(bytes));
    }

    @Test
    void truncatedViewDigestFailsDuringParsing()
    {
        assertThrows(EOFException.class, () -> serializer.deserialize(Arrays.copyOf(V1_SEARCH, 86)));
    }

    @Test
    void invalidWireKindIsAFormatError()
    {
        var bytes = V1_SEARCH.clone();
        bytes[93] = 'X';
        assertThrows(IOException.class, () -> serializer.deserialize(bytes));
    }
}
