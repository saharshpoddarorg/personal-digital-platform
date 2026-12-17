package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow;
import io.github.saharshpoddarorg.personaldigitalplatform.storage.markdown.MarkdownNoteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class StudyCheckpointTest
{
    private static final String ALPHA = "# Alpha\n## Recap\nSummary\n## Question 1\nFirst prompt\n"
            + "## Answer 1\nFirst key\n## Question 2\nSecond prompt\n## Answer 2\nSecond key";
    private final RecapCliHarness cli = new RecapCliHarness();
    @TempDir
    Path directory;
    private Path notes;
    private Path saves;
    private RecapCliSource source;

    @BeforeEach
    void setup() throws IOException
    {
        notes = Files.createDirectory(directory.resolve("notes"));
        saves = directory.resolve("saves");
        Files.writeString(notes.resolve("a.md"), ALPHA);
        Files.writeString(notes.resolve("b.md"), "# Beta\n## Question 1\nNested prompt\n## Answer 1\nNested key");
        var repository = new MarkdownNoteRepository(notes);
        source = new RecapCliSource(new RecapWorkflow(repository, repository), () -> true,
                Optional.of(new LocalStudyFiles(saves, notes)));
    }

    private String explore(String input)
    {
        assertEquals(0, cli.run(source, new Scanner(input), "--explore"));
        return cli.transcript();
    }

    @Test
    void coldReturnKeepsNestedChecksChoiceOrderDraftObjectiveAndHistory() throws IOException
    {
        String saved = explore("/objective Study patterns\nalpha\n1\n/draft Separate\n/revise\n"
                + "/answer Discarded\n/next\n/answer My  reasoning\nbeta\n1\n/revise\n"
                + "/new\nalpha\n/pause lesson\n/done\n");
        assertTrue(saved.contains("Paused."));
        String bytes = Files.readString(saves.resolve("lesson.study"), StandardCharsets.ISO_8859_1);
        assertFalse(bytes.contains("Discarded"));
        assertFalse(bytes.contains("Second key"));
        assertFalse(bytes.contains("Nested key"));
        String text = explore("/restore lesson\n1\n/switch 1\n/reveal\n/next\n/resume\n/objective\n/draft\n/history\n");
        assertTrue(text.contains("Summary"));
        assertTrue(text.contains("Nested prompt"));
        assertTrue(text.contains("Nested key"));
        assertTrue(text.contains("Your response: My  reasoning"));
        assertTrue(text.contains("Second key"));
        assertTrue(text.contains("Study patterns"));
        assertTrue(text.contains("Separate"));
        assertFalse(text.contains("First key"));
    }

    @Test
    void detachedDraftAndRevealedQuestionWithoutResponseSurvive()
    {
        explore("alpha\n1\n/draft Detached\n/back\nbeta\n1\n/revise\n/reveal\n/pause one\n");
        String text = explore("/restore one\n/draft\n");
        assertTrue(text.contains("Nested key"));
        assertTrue(text.contains("Detached"));
        assertFalse(text.contains("Suggestion:"));
    }

    @Test
    void noImplicitSaveOrReplacementOfLiveWork()
    {
        explore("alpha\n/done\n");
        assertFalse(Files.exists(saves));
        explore("/objective Original\n/pause one\n");
        String text = explore("/objective Live\n/restore one\n/pause one\n/objective\n");
        assertTrue(text.contains("Restore only"));
        assertTrue(text.contains("Pause failed"));
        assertTrue(text.contains("Live"));
        assertTrue(explore("/restore one\n/objective\n").contains("Original"));
    }

    @Test
    void changedGuidanceInInactiveSessionRejectsEntireSave() throws IOException
    {
        explore("alpha\n1\n/revise\n/new\nbeta\n1\n/revise\n/pause one\n");
        Files.writeString(notes.resolve("a.md"), ALPHA.replace("Second key", "Updated"));
        String text = explore("/restore one\n/history\n");
        assertTrue(text.contains("Restore failed"));
        assertFalse(text.contains("Nested prompt"));
        assertFalse(text.contains("Alpha"));
    }

    @Test
    void differentSourceWithSameNamesCannotRestore() throws IOException
    {
        explore("alpha\n1\n/pause one\n");
        Path other = Files.createDirectory(directory.resolve("other"));
        source = new RecapCliSource(source.workflow(), () -> true, Optional.of(new LocalStudyFiles(saves, other)));
        assertTrue(explore("/restore one\n").contains("Restore failed"));
    }

    @Test
    void brokenFileAndTraversalAreRejected() throws IOException
    {
        assertTrue(explore("/pause ../escape\n").contains("Pause failed"));
        assertFalse(Files.exists(directory.resolve("escape.study")));
        explore("alpha\n1\n/pause one\n");
        Files.writeString(saves.resolve("one.study"), "truncated");
        assertTrue(explore("/restore one\n").contains("Restore failed"));
    }

    @Test
    void revokedDuringRestoreExitsWithoutDisplayingAnythingSaved()
    {
        explore("alpha\n1\n/pause one\n");
        var checks = new AtomicInteger();
        var restricted = new RecapCliSource(source.workflow(), () -> checks.incrementAndGet() < 4, source.saves());
        assertEquals(1, cli.run(restricted, new Scanner("/restore one\n"), "--explore"));
        assertFalse(cli.transcript().contains("Summary"));
    }

    @Test
    void failedPauseRetainsLiveQuestionAndNoFile() throws IOException
    {
        var input = RecapCliHarness.twoInputs("alpha\n1\n/revise\n",
                () -> notes.resolve("a.md").toFile().delete(), "/pause stale\n/reveal\n");
        assertEquals(0, cli.run(source, input, "--explore"));
        assertTrue(cli.transcript().contains("Pause failed"));
        assertTrue(cli.transcript().contains("First key"));
        assertFalse(Files.exists(saves.resolve("stale.study")));
    }

    @Test
    void staleVersionAndSymlinkAreRejected() throws IOException
    {
        explore("alpha\n1\n/pause one\n");
        var file = saves.resolve("one.study");
        Files.createSymbolicLink(saves.resolve("alias.study"), file);
        assertTrue(explore("/restore alias\n").contains("Restore failed"));
        var data = Files.readAllBytes(file);
        data[32 + 2] ^= 1;
        var checksum = StudyCheckpoint.digest().digest(java.util.Arrays.copyOfRange(data, 32, data.length));
        System.arraycopy(checksum, 0, data, 0, 32);
        Files.write(file, data);
        assertTrue(explore("/restore one\n").contains("Restore failed"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"AGENT_LED", "BOUNDED_AI"})
    void unavailableModeCannotOpenFile(String mode)
    {
        explore("alpha\n1\n/pause one\n");
        var blocked = new RecapCliSource(source.workflow(), () -> fail("Access attempted"), source.saves());
        assertEquals(2, cli.run(blocked, new Scanner("/restore one\n"), "--explore", "--mode=" + mode));
        assertFalse(cli.transcript().contains("Summary"));
    }
}
