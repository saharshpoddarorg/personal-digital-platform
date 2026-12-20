package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow;
import io.github.saharshpoddarorg.personaldigitalplatform.storage.markdown.MarkdownNoteRepository;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RecapCommandLoopTest
{

    @TempDir
    private Path directory;

    private final RecapCliHarness cli = new RecapCliHarness();

    @Test
    void terminalLinesUseTheHostSeparatorAndKeepAuthoredLineBreaks() throws IOException
    {
        String source = "# One\r\n## Recap\r\nFirst\r\n\r\nLast";
        Files.writeString(directory.resolve("one.md"), source);
        String text = runSuccessfully("ref:one.md\n/draft My answer\n/draft\n/done\n", "--explore");
        String separator = System.lineSeparator();
        assertTrue(text.contains("/done exits." + separator + "/draft [text]"));
        assertTrue(text.contains("Draft for One [ref:one.md]" + separator + "My answer" + separator));
        assertTrue(text.contains(String.join(System.lineSeparator(), "Authored recap:", "First", "", "Last") + separator));
        assertEquals(source, Files.readString(directory.resolve("one.md")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/history", "/sessions", "/refresh", "/switch 0", "ref:missing.md", ""})
    void otherOverridesOnlyOneLineOfInput(String line) throws IOException
    {
        Path note = Files.writeString(directory.resolve("a.md"), "# Strategy\n## Recap\nAlpha");
        String transcript = runSuccessfully("strategy\nOther\n" + line + "\n1\n/done\n", "--explore");
        assertTrue(transcript.contains("Source: " + note), transcript);
    }

    @Test
    void otherStillSearchesForANumericTopic() throws IOException
    {
        Files.writeString(directory.resolve("a.md"), "# Strategy\n## Recap\nWrong selection");
        Path numeric = Files.writeString(directory.resolve("b.md"), "# Chapter 1");
        String transcript = runSuccessfully("strategy\nOther\n1\n1\n");
        assertTrue(transcript.contains("Source: " + numeric), transcript);
        assertFalse(transcript.contains("Wrong selection"));
    }

    @Test
    void switchesBetweenThreeIndependentPathsWithoutAddingVisits() throws IOException
    {
        Files.writeString(directory.resolve("a.md"), "# Strategy\n## Recap\nAlpha");
        Files.writeString(directory.resolve("b.md"), "# Memory\n## Recap\nBeta");
        String transcript = runSuccessfully(
                "strategy\n/new\n/history\nmemory\n1\n/new\n/sessions\n/switch 1\n1\n/history\n"
                        + "/switch 2\n/back\n/sessions\n1\n/switch 3\n/back\n/history\n/done\n", "--explore");

        assertEquals(2, transcript.lines()
                .filter(line -> line.contains("No visits yet."))
                .count());
        assertTrue(transcript.contains(String.join(System.lineSeparator(),
                "1. Search: strategy", "  2. Note: Memory", "* 3. Topic prompt")));
        assertTrue(transcript.contains("* 2. Search: memory"));
        assertTrue(transcript.contains(String.join(System.lineSeparator(),
                "Visit history:", "  Search: strategy", "  Note: Strategy", "Topic")));
        assertEquals(List.of("Beta", "Alpha", "Beta", "Beta"),
                transcript.lines()
                        .filter(line -> line.equals("Alpha") || line.equals("Beta"))
                        .toList());
    }

    @ParameterizedTest
    @ValueSource(strings = {"/switch", "/switch -1", "/switch 0", "/switch 2", "/switch 1 2", "/switch 999999999999"})
    void invalidSwitchKeepsTheCurrentChoices(String command) throws IOException
    {
        Files.writeString(directory.resolve("a.md"), "# Strategy\n## Recap\nAlpha");
        String transcript = runSuccessfully("strategy\n" + command + "\n1\n/done\n", "--explore");
        assertTrue(transcript.contains("Use /switch N"));
        assertTrue(transcript.contains(String.join(System.lineSeparator(), "Authored recap:", "Alpha")));
    }

    @Test
    void newSessionClearsTheOldNumbering() throws IOException
    {
        Files.writeString(directory.resolve("a.md"), "# Strategy\n## Recap\nAlpha");
        String transcript = runSuccessfully("strategy\n/new\n1\n/history\n/done\n", "--explore");
        assertTrue(transcript.contains("Search: 1"));
        assertFalse(transcript.contains("Alpha"));
    }

    @Test
    void freshConversationHasNoPreviousVisitHistory() throws IOException
    {
        Files.writeString(directory.resolve("saved.md"), "# Earlier topic");
        assertTrue(runSuccessfully("ref:saved.md\n", "--explore")
                .contains("Earlier topic"));
        String fresh = runSuccessfully("/history\n/back\n/done\n", "--explore");
        assertTrue(fresh.contains("No visits yet."));
        assertFalse(fresh.contains("Earlier topic"));
    }

    @Test
    void selectsOnlyTheNumberedNotesAuthoredSection() throws IOException
    {
        Files.writeString(directory.resolve("a.md"), "# Strategy A\n## Recap\nUnselected");
        String original = "# Strategy B\n## Recap\n\nFirst\n\nSecond\n## Related\nExcluded";
        Path selected = Files.writeString(directory.resolve("b.md"), original);

        String transcript = runSuccessfully(" STRATEGY \n2\n");
        assertTrue(transcript.contains("Source: " + selected));
        assertTrue(transcript.contains(String.join(System.lineSeparator(), "Authored recap:", "First", "", "Second")));
        assertFalse(transcript.contains("Unselected"));
        assertFalse(transcript.contains("Excluded"));
        assertEquals(original, Files.readString(selected));
    }

    @ParameterizedTest
    @ValueSource(strings = {"memory", "Other\nmemory"})
    void newTopicReplacesOldNumberingAndReportsMissingRecap(String nextTopic) throws IOException
    {
        Files.writeString(directory.resolve("a.md"), "# Strategy\n## Recap\nPrevious");
        Path missing = Files.writeString(directory.resolve("b.md"), "# Memory\nBody only");

        String transcript = runSuccessfully("strategy\n" + nextTopic + "\n1\n");
        assertTrue(transcript.contains("Source: " + missing));
        assertTrue(transcript.contains("No authored recap available"));
        assertFalse(transcript.contains("Previous"));
    }

    @Test
    void retriesEmptySearchAndUnknownReferenceBeforeExactSelection() throws IOException
    {
        Path note = Files.writeString(directory.resolve("one.md"), "# Memory\n## Recap\nFound");
        String transcript = runSuccessfully("absent\nref:missing.md\nref:one.md\n");
        assertTrue(transcript.contains("No matching sample notes"));
        assertTrue(transcript.contains("Unknown sample reference"));
        assertTrue(transcript.contains("Source: " + note));
        assertTrue(transcript.contains(String.join(System.lineSeparator(), "Authored recap:", "Found")));
    }

    @Test
    void invalidUtf8IsAReadFailureRatherThanAMissingNote() throws IOException
    {
        Path invalid = Files.write(directory.resolve("bad.md"), new byte[]{(byte) 0xff});
        assertEquals(1, run("ref:bad.md\n"));
        assertTrue(cli.diagnostics()
                .contains("Could not read " + invalid));
        assertFalse(cli.transcript()
                .contains("Unknown sample reference"));
    }

    @Test
    void nestedBackRestoresRecapThenNumberingAndRetainsVisitHistory() throws IOException
    {
        Files.writeString(directory.resolve("a.md"), "# Topic A\n## Recap\nAlpha");
        Files.writeString(directory.resolve("b.md"), "# Topic B\n## Recap\nBeta");
        String transcript = runSuccessfully(
                "topic\n2\nref:a.md\n/back\n/back\n/history\n1\n/done\nref:b.md\n", "--explore");

        assertEquals(2, transcript.lines()
                .filter(line -> line.contains("1. Topic A"))
                .count());
        assertEquals(List.of("Beta", "Alpha", "Beta", "Alpha"),
                transcript.lines()
                        .filter(line -> line.equals("Alpha") || line.equals("Beta"))
                        .toList());
        assertTrue(transcript.contains(String.join(System.lineSeparator(),
                "Visit history:", "  Search: topic", "  Note: Topic B", "  Note: Topic A")));
    }

    @Test
    void firstScreenAndUnknownReferenceDoNotCorruptTheReturnPath() throws IOException
    {
        Files.writeString(directory.resolve("note.md"), "# Topic\n## Recap\nExample");
        String transcript = runSuccessfully(
                "/back\n/history\ntopic\nref:missing.md\n1\n/back\n1\n", "--mode=NON_AI", "--explore");
        assertTrue(transcript.contains("No visits yet."));
        assertTrue(transcript.contains("Unknown sample reference"));
        assertEquals(2, transcript.lines()
                .filter("Example"::equals)
                .count());
    }

    @Test
    void confirmedRestartKeepsOnlyTheObjectiveAndLeavesTheOtherSessionIntact() throws IOException
    {
        String original = "# Strategy\n## Recap\nFirst answer";
        Path file = Files.writeString(directory.resolve("strategy.md"), original);
        Files.writeString(directory.resolve("memory.md"), "# Memory\n## Recap\nSecond answer");
        String transcript = runSuccessfully(
                "/objective Compare  patterns\nstrategy\n1\n/draft First draft\n/back\n"
                + "/new\n/objective\nref:memory.md\n/draft Second draft\n/switch 1\n"
                + "/restart confirm\n/draft\n/history\n/back\n/sessions\n1\n"
                + "/switch 2\n/draft\n/history\n/switch 1\n/objective\n", "--explore");
        assertTrue(transcript.contains("No objective in this session."));
        assertTrue(transcript.contains("Restarted session 1."));
        String after = transcript.substring(transcript.indexOf("Restarted session 1."));
        assertEquals(2, after.lines()
                .filter(line -> line.contains("Objective: Compare  patterns"))
                .count());
        assertTrue(after.contains("No draft in this session."));
        assertTrue(after.contains("No visits yet."));
        assertTrue(after.contains("* 1. Topic prompt"));
        assertTrue(after.contains("No matching sample notes"));
        assertFalse(after.contains("Strategy"));
        assertFalse(after.contains("First draft"));
        assertTrue(after.contains("Second draft"));
        assertTrue(after.contains("Note: Memory"));
        assertEquals(original, Files.readString(file));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/restart", "/restart yes", "/restart confirm extra"})
    void restartRequiresExactConfirmation(String command) throws IOException
    {
        Files.writeString(directory.resolve("note.md"), "# Topic\n## Recap\nOriginal");
        String text = runSuccessfully("topic\n1\n/draft Keep this\n/back\n" + command +
                "\n/draft\n1\n/history\n", "--explore");
        assertTrue(text.contains("type /restart confirm"));
        assertFalse(text.contains("Restarted session"));
        assertTrue(text.lines()
                .anyMatch("Keep this"::equals));
        assertEquals(2, text.lines()
                .filter("Original"::equals)
                .count());
        assertFalse(text.contains("Search: /restart"));
    }

    @Test
    void ordinaryLookupFinishesAfterOneSelection() throws IOException
    {
        Files.writeString(directory.resolve("a.md"), "# Topic A\n## Recap\nFirst");
        Files.writeString(directory.resolve("b.md"), "# Topic B\n## Recap\nSecond");
        String transcript = runSuccessfully("ref:a.md\nref:b.md\n");
        assertTrue(transcript.contains("First"));
        assertFalse(transcript.contains("Second"));
        assertFalse(transcript.contains("/back"));
    }

    @Nested
    class Drafts
    {

        @Test
        void malformedDiscardLeavesDraftFocusAndHistoryIntact() throws IOException
        {
            Files.writeString(directory.resolve("a.md"), "# Strategy\n## Recap\nExample");
            String text = runSuccessfully("ref:a.md\n/draft Keep me\n/discard-draft now\n/history\n/sessions\n/draft\n", "--explore");
            assertTrue(text.contains("does not accept arguments"));
            assertFalse(text.contains("Search:"));
            assertTrue(text.contains("* 1. Note: Strategy"));
            assertTrue(text.lines()
                    .anyMatch("Keep me"::equals));
        }

        @Test
        void draftSurvivesBackAndSwitchWithoutLeakingIntoHistoryOrNotes() throws IOException
        {
            String source = "# Strategy\n## Recap\nAlpha";
            Path note = Files.writeString(directory.resolve("a.md"), source);
            String text = runSuccessfully("strategy\n1\n/draft First idea\n/back\n/new\n/draft\n"
                    + "ref:a.md\n/draft Second idea\n/switch 1\n/history\n/sessions\n/draft\n1\n/switch 2\n/draft\n", "--explore");

            assertTrue(text.contains("No draft in this session."));
            assertEquals(List.of("First idea", "Second idea"),
                    text.lines()
                            .filter(line -> line.endsWith(" idea"))
                            .toList());
            assertEquals(4, text.lines()
                    .filter("Alpha"::equals)
                    .count());
            assertEquals(source, Files.readString(note));
        }

        @Test
        void draftRequiresANoteAndExplicitDiscardBeforeReplacement() throws IOException
        {
            Files.writeString(directory.resolve("one.md"), "# One");
            String text = runSuccessfully("one\n/draft invalid\n1\n/draft Original\n/draft Replacement\n/draft\n"
                    + "/discard-draft\n/draft\n/draft New explanation\n/draft\n", "--explore");

            assertTrue(text.contains("Open a note before starting a draft."));
            assertTrue(text.contains("Draft unchanged."));
            assertTrue(text.contains("Draft discarded."));
            assertTrue(text.contains("No draft in this session."));
            assertFalse(text.contains("Replacement"));
            assertTrue(text.lines()
                    .anyMatch("Original"::equals));
            assertTrue(text.lines()
                    .anyMatch("New explanation"::equals));
        }

        @Test
        void draftIsUnavailableAfterExit() throws IOException
        {
            Files.writeString(directory.resolve("one.md"), "# One");
            runSuccessfully("ref:one.md\n/draft Temporary\n/done\n", "--explore");
            String text = runSuccessfully("/draft\n", "--explore");
            assertTrue(text.contains("No draft in this session."));
            assertFalse(text.contains("Temporary"));
        }
    }

    @Nested
    class Suggestions
    {

        @Test
        void suggestionExplainsTheChoiceAndNeverCreatesOrRetargetsADraft() throws IOException
        {
            Files.writeString(directory.resolve("a.md"), "# Alpha\n## Recap\nFirst");
            Files.writeString(directory.resolve("b.md"), "# Beta\n## Recap\nSecond");
            String text = runSuccessfully("ref:a.md\n/draft\nref:b.md\n/draft My explanation\n/draft\n"
                    + "ref:a.md\n/history\n", "--explore");
            assertEquals(2, text.lines()
                    .filter(line -> line.startsWith("Suggestion:"))
                    .count());
            assertTrue(text.contains("compare your explanation with the authored recap"));
            assertTrue(text.contains("No draft in this session."));
            assertTrue(text.contains("Draft for Beta [ref:b.md]"));
            assertTrue(text.contains(String.join(System.lineSeparator(),
                    "Visit history:", "  Note: Alpha", "  Note: Beta", "  Note: Alpha")));
        }

        @Test
        void dismissalSurvivesSwitchAndRestartUntilExplicitlyEnabledOrTheRunEnds() throws IOException
        {
            Files.writeString(directory.resolve("a.md"), "# Topic\n## Recap\nFirst");
            String text = runSuccessfully("ref:a.md\n/suggestions off\n/new\nref:a.md\n/switch 1\n"
                    + "/restart confirm\nref:a.md\n/suggestions\n/suggestions on\nref:a.md\n", "--explore");
            assertEquals(2, text.lines()
                    .filter(line -> line.startsWith("Suggestion:"))
                    .count());
            assertEquals(2, text.lines()
                    .filter(line -> line.contains("Suggestions are off"))
                    .count());
            assertFalse(text.substring(text.indexOf("Suggestions are off"), text.indexOf("Suggestions are on"))
                    .contains("Suggestion:"));
            assertTrue(runSuccessfully("/suggestions off\n/suggestions\n", "--explore")
                    .contains("Suggestions are off"));
            assertTrue(runSuccessfully("ref:a.md\n", "--explore")
                    .contains("Suggestion:"));
            assertFalse(runSuccessfully("ref:a.md\n")
                    .contains("Suggestion:"));
        }

        @Test
        void suggestionsSkipMissingRecapsAndSnapshotRestoration() throws IOException
        {
            Files.writeString(directory.resolve("a.md"), "# Alpha\n## Recap\nFirst");
            Files.writeString(directory.resolve("b.md"), "# Beta");
            String text = runSuccessfully("ref:a.md\nref:b.md\n/back\n/new\n/switch 1\n/refresh\n", "--explore");
            assertEquals(1, text.lines()
                    .filter(line -> line.startsWith("Suggestion:"))
                    .count());
        }

        @Test
        void invalidSuggestionSettingDoesNotReplaceChoices() throws IOException
        {
            Files.writeString(directory.resolve("a.md"), "# Topic\n## Recap\nFirst");
            String text = runSuccessfully("topic\n/suggestions off now\n1\n", "--explore");
            assertTrue(text.contains("Use /suggestions on or off."));
            assertTrue(text.contains("Suggestion:"));
        }
    }

    private String runSuccessfully(String commands, String... args)
    {
        assertEquals(0, run(commands, args));
        assertEquals("", cli.diagnostics());
        return cli.transcript();
    }

    private int run(String commands, String... args)
    {
        var notes = new MarkdownNoteRepository(directory);
        return cli.run(new RecapWorkflow(notes, notes), new Scanner(commands), args);
    }
}
