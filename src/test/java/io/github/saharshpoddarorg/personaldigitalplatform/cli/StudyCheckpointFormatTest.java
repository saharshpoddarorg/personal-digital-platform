package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.cli.ExplorationSessions.Outcome;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.SearchNotes;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.SearchResults;
import org.junit.jupiter.api.Test;

import java.io.EOFException;
import java.io.IOException;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StudyCheckpointFormatTest
{

    // Version 1 payload, one session with one empty search for "topic". No file checksum.
    private static final byte[] V1_SEARCH = HexFormat.of().parseHex(
            "001573616d706c652d73747564792f312f4e4f4e5f4149000673616d706c650000000100"
            + "0000010000000000000100010005746f706963e3b0c44298fc1c149afbf4c8996fb92427"
            + "ae41e4649b934ca495991b7852b855000000010006534541524348010005746f70696300"
            + "05746f706963");

    // Two closed slots followed by an empty active session.
    private static final byte[] V2_OUTCOMES = HexFormat.of().parseHex(
            "001573616d706c652d73747564792f322f4e4f4e5f4149000673616d706c650000000300"
            + "0000030009434f4d504c4554454400094142414e444f4e454400044f50454e0000000000"
            + "000000000000");

    private final StudyCheckpointFormat format = new StudyCheckpointFormat("sample");

    @Test
    void readsAndWritesFrozenVersionOneBytes() throws IOException
    {
        var request = new SearchNotes("topic");
        var saved = format.read(V1_SEARCH).sessions().getFirst();
        assertEquals(request, saved.frames().getFirst().view().request());
        assertEquals(RecapNavigation.Visit.Kind.SEARCH, saved.history().getFirst().kind());

        var sessions = new ExplorationSessions();
        sessions.active().navigation().visit(new RecapView.Search(request, new SearchResults(List.of())));
        assertArrayEquals(V1_SEARCH, format.write(sessions));
    }

    @Test
    void readsAndWritesFrozenVersionTwoBytes() throws IOException
    {
        var saved = format.read(V2_OUTCOMES);
        assertEquals(3, saved.activeNumber());
        assertEquals(Map.of(1, Outcome.COMPLETED, 2, Outcome.ABANDONED), saved.outcomes());

        var sessions = new ExplorationSessions();
        sessions.finish(Outcome.COMPLETED);
        sessions.finish(Outcome.ABANDONED);
        assertArrayEquals(V2_OUTCOMES, format.write(sessions));
    }

    @Test
    void rejectsUnknownOutcome()
    {
        var bytes = V2_OUTCOMES.clone();
        bytes[41] = 'X'; // First byte of COMPLETED.
        assertThrows(IOException.class, () -> format.read(bytes));
    }

    @Test
    void truncatedViewDigestFailsDuringParsing()
    {
        assertThrows(EOFException.class, () -> format.read(Arrays.copyOf(V1_SEARCH, 86)));
    }

    @Test
    void invalidWireKindIsAFormatError()
    {
        var bytes = V1_SEARCH.clone();
        bytes[93] = 'X';
        assertThrows(IOException.class, () -> format.read(bytes));
    }
}
