package io.github.saharshpoddarorg.personaldigitalplatform.study;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteReference;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapReader.RecapNote;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.NoteFound;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.SearchNotes;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.SearchResults;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.SelectNote;
import io.github.saharshpoddarorg.personaldigitalplatform.study.ExplorationSessions.Outcome;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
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
        assertEquals(Visit.Kind.SEARCH, saved.history()
                .getFirst()
                .kind());

        var sessions = new ExplorationSessions();
        sessions.active()
                .navigation()
                .visit(new RecapView.Search(request, new SearchResults(List.of())));
        assertArrayEquals(V1_SEARCH, serializer.serialize(sessions));
    }

    @Test
    void readsAndWritesFrozenVersionTwoBytes() throws IOException
    {
        var saved = serializer.deserialize(V2_OUTCOMES);
        assertEquals(3, saved.activeNumber());
        assertEquals(Map.of(1, Outcome.COMPLETED, 2, Outcome.ABANDONED), saved.outcomes());

        var sessions = new ExplorationSessions();
        sessions.closeActiveSession(Outcome.COMPLETED);
        sessions.closeActiveSession(Outcome.ABANDONED);
        assertArrayEquals(V2_OUTCOMES, serializer.serialize(sessions));
    }

    @Test
    void inactiveEnhancementAndReviewSelectTheOldestCompatibleLayout() throws IOException
    {
        var sessions = new ExplorationSessions();
        var first = sessions.active();
        var request = new SelectNote(new NoteReference("one.md"));
        var note = new RecapNote("One", "sample", Optional.empty());
        var origin = new RecapView.Note(request, new NoteFound(note), List.of());
        first.setDraft(new ExplorationSession.Draft(origin, "Addition"));
        first.navigation().visit(new StudyFrame.Enhancement(origin));
        sessions.startNewSession();

        byte[] preview = serializer.serialize(sessions);
        assertEquals("sample-study/3/NON_AI", new DataInputStream(new ByteArrayInputStream(preview)).readUTF());
        assertEquals(Optional.empty(), serializer.deserialize(preview).openSession(1).draft().orElseThrow().review());

        var review = Optional.of(EnhancementReview.start("a".repeat(64)));
        first.setDraft(new ExplorationSession.Draft(origin, "Addition", review));
        byte[] reviewed = serializer.serialize(sessions);
        assertEquals("sample-study/4/NON_AI", new DataInputStream(new ByteArrayInputStream(reviewed)).readUTF());
        assertEquals(review, serializer.deserialize(reviewed).openSession(1).draft().orElseThrow().review());
    }

    @Test
    void writerRejectsAppendingAnotherPayload() throws IOException
    {
        var writer = new CheckpointWriter(new ExplorationSessions());
        writer.write("sample");
        assertThrows(IllegalStateException.class, () -> writer.write("sample"));
    }

    @Test
    void checkpointLimitAppliesAcrossIndividuallyValidFields() throws IOException
    {
        var sessions = new ExplorationSessions();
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
        assertEquals(limit, serializer.serialize(sessions).length);
        sessions.active()
                .setObjectiveLabel("b".repeat(remaining + 1));
        assertThrows(IOException.class, () -> serializer.serialize(sessions));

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
