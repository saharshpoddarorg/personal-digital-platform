package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow;
import io.github.saharshpoddarorg.personaldigitalplatform.storage.markdown.MarkdownNoteRepository;
import io.github.saharshpoddarorg.personaldigitalplatform.study.StudySource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RevisionCommandsTest
{

    private static final String NOTE = "# Alpha\n## Recap\nSummary\n## Question 1\nFirst prompt\n"
            + "## Answer 1\nFirst key\n## Question 2\nSecond prompt\n## Answer 2\nSecond key";
    private final RecapCliHarness cli = new RecapCliHarness();

    @TempDir
    private Path directory;

    private RecapWorkflow workflow() throws IOException
    {
        Files.writeString(directory.resolve("a.md"), NOTE);
        Files.writeString(directory.resolve("b.md"), "# Beta\n## Question 1\nNested prompt\n## Answer 1\nNested key");
        Files.writeString(directory.resolve("c.md"), "# Gamma\n## Recap\nNo questions");
        var source = new MarkdownNoteRepository(directory);
        return new RecapWorkflow(source, source);
    }

    private String explore(String commands) throws IOException
    {
        assertEquals(0, cli.run(workflow(), new Scanner(commands), "--explore"));
        assertEquals("", cli.diagnostics());
        return cli.transcript();
    }

    @Test
    void nestedChecksAndSessionSwitchPreserveTheExactComparisonAndSeparateDraft() throws IOException
    {
        String text = explore("alpha\n1\n/draft Separate\n/revise\n/skip\n/answer My  reasoning\n"
                + "beta\n1\n/revise\n/new\n/resume\n/switch 1\n/reveal\n/next\n/resume\n"
                + "/sessions\n/history\n/next\n/draft\n/back\n");
        assertTrue(text.contains("No revision to resume in this session."));
        assertEquals(3, text.lines()
                .filter(line -> line.contains("Nested prompt"))
                .count());
        assertEquals(2, text.lines()
                .filter("Your response: My  reasoning"::equals)
                .count());
        assertEquals(2, text.lines()
                .filter("Second key"::equals)
                .count());
        assertFalse(text.contains("First key"));
        assertTrue(text.contains("* 1. Revision: Alpha"));
        assertEquals(1, text.lines()
                .filter("  Revision: Alpha"::equals)
                .count());
        assertTrue(text.lines()
                .anyMatch("Separate"::equals));
        assertEquals(2, text.lines()
                .filter(line -> line.contains("1. Alpha"))
                .count());
        assertEquals(NOTE, Files.readString(directory.resolve("a.md")));
    }

    @Test
    void recapAndBackKeepAnUnansweredCheckHiddenUntilReveal() throws IOException
    {
        String text = explore("ref:a.md\n/revise\n/next\n/recap\n/back\n/refresh\n/answer\n"
                + "/reveal\n/answer replacement\n/next\n/skip\n/resume\n");
        assertTrue(text.contains("Answer, reveal or skip"));
        assertTrue(text.contains("keeps its original question"));
        assertTrue(text.contains("Use /answer <text> or /reveal"));
        assertTrue(text.contains("Answer already revealed"));
        assertFalse(text.contains("Your response:"));
        assertEquals(1, text.lines()
                .filter("First key"::equals)
                .count());
        assertFalse(text.contains("Second key"));
        assertTrue(text.contains("No revision to resume"));
    }

    @Test
    void absentQuestionsAndInvalidCommandsLeaveThePathAlone() throws IOException
    {
        String text = explore("gamma\n/revise\n/resume\n1\n/revise\n/skip extra\n/answer test\n/history\n");
        assertTrue(text.contains("Open a note before"));
        assertTrue(text.contains("No authored questions"));
        assertTrue(text.contains("does not accept arguments"));
        assertTrue(text.contains("No active question"));
        assertFalse(text.contains("Search: /"));
        assertFalse(text.contains("  Revision:"));
    }

    @Test
    void restartDropsSuspendedRevisionAndItsResponse() throws IOException
    {
        String text = explore("ref:a.md\n/revise\n/answer Temporary\n/recap\n/restart confirm\n/resume\n/history\n");
        assertTrue(text.contains("No revision to resume"));
        assertTrue(text.contains("No visits yet."));
        assertEquals(1, text.lines()
                .filter("Your response: Temporary"::equals)
                .count());
    }

    @Test
    void resumeUsesTheOriginalEvenAfterAChangedNoteIsRefreshed() throws IOException
    {
        var source = workflow();
        var input = RecapCliHarness.inputWithActionBetweenReads("ref:a.md\n/draft Separate\n/revise\n/recap\n", () -> {
            try {
                Files.writeString(directory.resolve("a.md"), NOTE.replace("First key", "Updated key"));
            }
            catch (IOException failure) {
                throw new AssertionError(failure);
            }
        }, "/refresh\n/resume\n/reveal\n");
        assertEquals(0, cli.run(source, input, "--explore"));
        assertTrue(cli.transcript()
                .contains("Result changed"));
        assertFalse(cli.transcript()
                .contains("differs from your draft"));
        assertTrue(cli.transcript()
                .contains("First key"));
        assertFalse(cli.transcript()
                .contains("Updated key"));
    }

    @Test
    void denialBeforeResumeSuppressesCachedQuestionAndResponse() throws IOException
    {
        var allowed = new AtomicBoolean(true);
        var input = RecapCliHarness.inputWithActionBetweenReads("ref:a.md\n/revise\n/answer Private\n/recap\n",
                () -> allowed.set(false), "/resume\n");
        assertEquals(1, cli.run(new StudySource(workflow(), allowed::get), input, "--explore"));
        assertTrue(cli.diagnostics()
                .contains("Access denied"));
        assertEquals(1, cli.transcript()
                .lines()
                .filter("Your response: Private"::equals)
                .count());
    }

    @ParameterizedTest
    @ValueSource(strings = {"/revise", "/answer example", "/skip", "/next", "/reveal", "/resume", "/recap"})
    void quickLookupKeepsRevisionCommandsAsTopics(String topic) throws IOException
    {
        assertEquals(0, cli.run(workflow(), new Scanner(topic + "\n")));
        assertTrue(cli.transcript()
                .contains("No matching sample notes"));
    }
}
