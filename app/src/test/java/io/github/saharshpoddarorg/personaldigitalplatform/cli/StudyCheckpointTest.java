package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.cli.output.CheckpointNotice;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.output.RecapCliMessages;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.NoteAccessOperation;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.note.RecapNote;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.note.RevisionQuestion;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.note.StudyNote;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.note.StudyReader;
import io.github.saharshpoddarorg.personaldigitalplatform.sample.SampleStudy;
import io.github.saharshpoddarorg.personaldigitalplatform.storage.markdown.MarkdownEnhancements;
import io.github.saharshpoddarorg.personaldigitalplatform.storage.markdown.MarkdownNoteRepository;
import io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.StudyCheckpoints;
import io.github.saharshpoddarorg.personaldigitalplatform.study.source.StudySource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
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
    private RecapWorkflow sampleWorkflow;
    private StudySource source;
    private Optional<StudyCheckpoints> checkpoints;

    @BeforeEach
    void setup() throws IOException
    {
        notes = Files.createDirectory(directory.resolve("notes"));
        saves = directory.resolve("saves");
        Files.writeString(notes.resolve("a.md"), ALPHA);
        Files.writeString(notes.resolve("b.md"), "# Beta\n## Question 1\nNested prompt\n## Answer 1\nNested key");
        var repository = new MarkdownNoteRepository(notes);
        sampleWorkflow = new RecapWorkflow(repository, repository);
        source = new StudySource(sampleWorkflow, () -> true);
        checkpoints = Optional.of(new StudyCheckpoints(saves, notes));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/new", "/complete confirm", "/abandon confirm"})
    void fullCheckpointRejectsGrowthWithoutLosingWork(String command) throws Exception
    {
        String full = "/new\n".repeat(1023) + "/objective Keep\nref:a.md\n/draft Retain\n" + command + "\n/pause full\n";
        String first = explore(full);
        assertTrue(first.contains("Session limit reached"));
        assertTrue(first.contains("Paused."));
        String restored = explore("/restore full\n" + command + "\n/pause next\n");
        assertTrue(restored.contains("Session limit reached"), restored);
        assertTrue(restored.contains("Paused."), restored);
        var saved = checkpoints.orElseThrow().restore("next", source);
        byte[] original = Files.readAllBytes(saves.resolve("full.study"));
        assertArrayEquals(original, Files.readAllBytes(saves.resolve("next.study")));
        assertEquals("Retain", saved.active().draft().orElseThrow().text());
        assertEquals(1024, saved.count());
        assertEquals(1024, saved.activeNumber());
        assertEquals(Optional.of("Keep"), saved.active().objectiveLabel());
        assertTrue(saved.outcomes().isEmpty());
    }

    @Test
    void reportsSeparateCheckpointAndCopyLocationsAcrossRestore()
    {
        var copies = directory.resolve("copies");
        source = new StudySource(sampleWorkflow, () -> true, Optional.of(new MarkdownEnhancements(notes, copies)));
        String review = explore("ref:a.md\n/enhance Example\n/review\n/pause original\n");
        var match = java.util.regex.Pattern.compile("Reviewed ([0-9a-f]{16})").matcher(review);
        assertTrue(match.find(), review);
        String id = match.group(1);
        var copy = copies.resolve(id + ".md");
        assertTrue(review.contains("unencrypted in " + saves + " until manually deleted"), review);
        assertTrue(review.contains("Copy destination " + copy), review);
        assertTrue(Files.exists(saves.resolve("original.study")));
        String applied = explore("/restore original\n/approve " + id + "\n/apply " + id + "\n/pause published\n");
        assertTrue(applied.contains("creates " + copy), applied);
        assertTrue(applied.contains("Applied as a separate copy at " + copy), applied);
        assertTrue(Files.exists(copy));

        source = new StudySource(sampleWorkflow, () -> true, Optional.of(new MarkdownEnhancements(notes, saves)));
        String replay = explore("/restore published\n/enhance\n/done\n");
        assertTrue(replay.contains("Applied as a separate copy."), replay);
        assertFalse(replay.contains(saves.resolve(id + ".md").toString()), replay);
    }

    @Test
    void memoryOnlyRunsDoNotInheritCheckpointCapacity()
    {
        checkpoints = Optional.empty();
        String result = explore("/new\n".repeat(1024) + "/objective Memory\n/objective\n/done\n");
        assertFalse(result.contains("Session limit reached"));
        assertTrue(result.contains("Objective: Memory"));
    }

    private String review(String commands)
    {
        source = new StudySource(sampleWorkflow, () -> true, Optional.of(new MarkdownEnhancements(notes, saves)));
        var output = explore(commands + "\n/review\n/pause reviewed\n");
        var match = java.util.regex.Pattern.compile("Reviewed ([0-9a-f]{16})").matcher(output);
        assertTrue(match.find(), output);
        assertTrue(output.contains("Paused."), output);
        return match.group(1);
    }

    @Test
    void approvedCopySurvivesSessionSwitchAndReturnsToTheExactQuestion() throws IOException
    {
        var id = review("ref:a.md\n/revise\n/skip\n/answer Original\n/enhance Example");
        Path copy = saves.resolve(id + ".md");
        var approved = explore("/restore reviewed\n/approve " + id + "\n/new\n/pause approved\n");
        assertTrue(approved.contains("Approved " + id), approved);
        assertFalse(Files.exists(copy));
        var result = explore("/restore approved\n/switch 1\n/apply " + id + "\n/resume\n/pause applied\n");
        assertTrue(result.contains("Applied as a separate copy"), result);
        assertTrue(result.contains("Original"), result);
        assertTrue(result.contains("Second key"), result);
        assertEquals(ALPHA, Files.readString(notes.resolve("a.md")));
        assertEquals(ALPHA.replace("Summary", "Summary\nExample"), Files.readString(copy));
        assertTrue(explore("/restore applied\n/enhance\n/apply " + id + "\n").contains("Decision unavailable"));
        Files.writeString(copy, "Existing");
        assertTrue(explore("/restore approved\n/switch 1\n/apply " + id + "\n").contains("No overwrite"));
        assertEquals("Existing", Files.readString(copy));
    }

    @Test
    void editingOrRejectingRevokesApprovalAcrossRestart()
    {
        var id = review("ref:a.md\n/enhance Idea");
        String rejected = explore("/restore reviewed\n/apply " + id + "\n/approve " + id + "\n/reject " + id +
                "\n/pause rejected\n");
        assertTrue(rejected.contains("Decision unavailable"), rejected);
        assertTrue(rejected.contains("Rejected " + id), rejected);
        String result = explore("/restore rejected\n/apply " + id +
                "\n/edit Another idea\n/review\n/approve " + id + "\n");
        assertTrue(result.contains("Decision unavailable"), result);
        assertTrue(result.contains("exact ID"), result);
        assertFalse(Files.exists(saves.resolve(id + ".md")));
        var edited = explore("/restore reviewed\n/approve " + id + "\n/edit New\n/apply " + id + "\n");
        assertTrue(edited.contains("exact ID"), edited);
        assertFalse(Files.exists(saves.resolve(id + ".md")));
    }

    @Test
    void detectsSourceChangesOutsideTheStudyViewAfterApproval() throws IOException
    {
        String id = review("ref:a.md\n/enhance Example");
        explore("/restore reviewed\n/approve " + id + "\n/pause approved\n");
        Files.writeString(notes.resolve("a.md"), ALPHA + "\n## Other\nNew detail");
        var result = explore("/restore approved\n/apply " + id + "\n");
        assertTrue(result.contains("Source changed"), result);
        assertFalse(Files.exists(saves.resolve(id + ".md")));
    }

    @Test
    void addsMissingRecapAndPreservesWindowsLineEndings() throws IOException
    {
        String before = "# Beta\r\n## Question 1\r\nWhy?\r\n## Answer 1\r\nBecause";
        Files.writeString(notes.resolve("b.md"), before);
        var id = review("ref:b.md\n/enhance New recap");
        explore("/restore reviewed\n/approve " + id + "\n/apply " + id + "\n");
        assertEquals(before + "\r\n## Recap\r\nNew recap\r\n", Files.readString(saves.resolve(id + ".md")));
    }

    @Test
    void returnFromDetourDoesNotTransferReviewToAnotherSessionsDraft()
    {
        var id = review("ref:a.md\n/enhance Original");
        var paused = explore("/restore reviewed\n/recap\n/revise\n/new\nref:b.md\n/enhance Other\n/pause both\n");
        assertTrue(paused.contains("Paused."), paused);
        var result = explore("/restore both\n/approve " + id + "\n/switch 1\n/back\n/back\n/approve " + id + "\n");
        assertTrue(result.contains("exact ID"), result);
        assertTrue(result.contains("First prompt"), result);
        assertTrue(result.contains("Approved " + id), result);
    }

    @Test
    void rejectsMissingIdsAndSectionInjection()
    {
        source = new StudySource(sampleWorkflow, () -> true, Optional.of(new MarkdownEnhancements(notes, saves)));
        var result = explore("ref:a.md\n/enhance ## Answer 1\n/review\n/approve\n/reject\n/apply\n");
        assertTrue(result.contains("Could not prepare"), result);
        assertTrue(result.contains("displayed ID"), result);
        assertFalse(Files.exists(saves));
    }

    @Test
    void enhancementRestoresBothAnEditedPreviewAndTheSuspendedComparison() throws IOException
    {
        assertTrue(explore("ref:a.md\n/revise\n/skip\n/answer Outer\n/enhance First idea\n/edit Better idea\n"
                + "/new\nref:b.md\n/enhance Independent\n/pause edits\n").contains("Paused."));
        var result = explore("/restore edits\n/switch 1\n/resume\n/enhance\n");
        assertTrue(result.contains("Independent"), result);
        assertTrue(result.contains("Second key"), result);
        assertTrue(result.contains("Outer"), result);
        assertTrue(result.contains("Summary" + System.lineSeparator() + "Better idea"), result);
        assertFalse(result.contains("First idea"));
        assertEquals(ALPHA, Files.readString(notes.resolve("a.md")));
    }

    @Test
    void explanationCanBePreviewedAndRevisitedUnderNestedRevision()
    {
        explore("ref:b.md\n/draft Idea\n/enhance\n/recap\n/revise\n/pause buried\n");
        var result = explore("/restore buried\n/back\n/back\n/enhance Replacement\n/edit Revised\n/back\n/enhance\n");
        assertTrue(result.contains("Nested prompt"), result);
        assertTrue(result.contains("(no recap)"), result);
        assertTrue(result.contains("Draft unchanged"), result);
        assertTrue(result.contains("Revised"), result);
        assertFalse(result.contains("Replacement"));
    }

    @Test
    void discardClearsSuspendedPreviewsAndKeepsHistory()
    {
        explore("ref:a.md\n/enhance Private\nref:b.md\n/discard-draft\n/pause discarded\n");
        var result = explore("/restore discarded\n/back\n/history\n/enhance\n");
        assertTrue(result.contains("Enhancement: Alpha"), result);
        assertTrue(result.contains("Summary"), result);
        assertTrue(result.contains("No draft"), result);
        assertFalse(result.contains("Private"));
    }

    @Test
    void explicitOuterRecoveryCanOmitTheDraftAndItsReturnPoints()
    {
        explore("ref:a.md\n/enhance Addition\n/recap\n/revise\nref:b.md\n/pause branch\n");
        var result = explore("/outer branch 1 without-draft\n/back\n/back\n/enhance\n");
        assertTrue(result.contains("First prompt"), result);
        assertTrue(result.contains("No draft"), result);
        assertFalse(result.contains("Addition"));
        assertTrue(explore("/restore branch\n/enhance\n").contains("Addition"));
    }

    @Test
    void changedOriginBlocksPreviewRestore() throws IOException
    {
        assertTrue(explore("ref:a.md\n/enhance Pinned\n/pause original\n").contains("Paused."));
        Files.writeString(notes.resolve("a.md"), ALPHA.replace("Summary", "Changed"));
        var result = explore("/restore original\n");
        assertTrue(result.contains("Restore failed"), result);
        assertFalse(result.contains("Pinned"));
    }

    @Test
    void checkpointNoticesAbbreviateTheDefaultSaveDirectory()
    {
        var messages = new RecapCliMessages();
        var label = new SampleStudy(notes).checkpoints().orElseThrow().directoryLabel();
        String help = messages.checkpointNotice(CheckpointNotice.HELP, label);
        String warning = messages.checkpointNotice(CheckpointNotice.PAUSED_WITH_CLEANUP_WARNING, label);

        assertTrue(help.contains("unencrypted in ~/.pdp-study until manually deleted"));
        assertTrue(warning.contains("temporary copy may remain in ~/.pdp-study."));
    }

    @ParameterizedTest
    @ValueSource(strings = {"ref:broken.md", "alpha"})
    void failedExplorationLookupAllowsRetryAndPauseWithoutChangingHistory(String lookup) throws Exception
    {
        Files.write(notes.resolve("broken.md"), new byte[]{(byte) 0xff});
        String commands = "ref:a.md\n/draft Keep\n/new\n" + lookup + "\nref:b.md\n/switch 1\n/draft\n/pause retry\n";
        String text = explore(commands);
        assertTrue(cli.diagnostics().contains("Could not read"));
        assertTrue(text.contains("Paused."));
        var saved = checkpoints.orElseThrow().restore("retry", source);
        assertEquals("Keep", saved.active().draft().orElseThrow().text());
        assertTrue(saved.switchTo(2));
        assertEquals(1, saved.active().history().size());
        assertEquals("Beta", saved.active().history().getFirst().subject());
    }

    @Test
    void failedExplorationReadWithRevokedAccessCannotShowThePreviousDraft()
    {
        var allowed = new AtomicBoolean(true);
        var workflow = new RecapWorkflow(topic -> {
            allowed.set(false);
            throw new NoteAccessFailure(NoteAccessOperation.LIST_NOTES, "private/path", new IOException());
        }, ref -> Optional.of(new RecapNote("Alpha", "a.md", Optional.empty())));
        var restricted = new StudySource(workflow, allowed::get);
        var input = new Scanner("ref:a.md\n/draft Secret\nlookup\n/draft\n/pause denied\n");
        assertEquals(1, cli.run(restricted, checkpoints, input, "--explore"));
        assertTrue(cli.diagnostics().contains("Access denied"));
        assertFalse(cli.diagnostics().contains("private/path"));
        assertFalse(cli.transcript().contains("Secret"));
        assertFalse(Files.exists(saves));
    }

    private String explore(String input)
    {
        assertEquals(0, cli.run(source, checkpoints, new Scanner(input), "--explore"));
        return cli.transcript();
    }

    @Test
    void customReaderKeepsAllQuestionsButRestoresOnlyTheFirstThreeForRevision()
    {
        source = fourQuestionSource("Fourth");
        String saved = explore("ref:a.md\n/revise\n/skip\n/skip\n/pause three\n");
        assertTrue(saved.contains("Question 1 of 3: First"));
        assertTrue(saved.contains("Question 2 of 3: Second"));
        assertTrue(saved.contains("Paused."));

        String restored = explore("/restore three\n/skip\n");
        assertTrue(restored.contains("Question 3 of 3: Third"));
        assertTrue(restored.contains("Revision ended."));
        assertFalse(restored.contains("Fourth"));

        source = fourQuestionSource("Edited fourth");
        assertTrue(explore("/restore three\n")
                .contains("Restore failed"));
    }

    private StudySource fourQuestionSource(String fourth)
    {
        var questions = List.of("First", "Second", "Third", fourth)
                .stream()
                .map(prompt -> new RevisionQuestion(prompt, "Guidance"))
                .toList();
        var note = new RecapNote("Alpha", "a.md", Optional.empty());
        StudyReader reader = reference -> Optional.of(new StudyNote(note, questions));
        var workflow = new RecapWorkflow(topic -> List.of(), reader);
        return new StudySource(workflow, () -> true);
    }

    @Test
    void coldReturnKeepsNestedChecksChoiceOrderDraftObjectiveAndHistory() throws IOException
    {
        String saved = explore("/objective Study patterns\nalpha\n1\n/draft Separate\n/revise\n"
                + "/answer Discarded\n/next\n/answer My  reasoning\nbeta\n1\n/revise\n"
                + "/new\nalpha\n/pause lesson\n/done\n");
        assertTrue(saved.contains("Paused."));
        assertTrue(saved.contains("/pause also saves it to disk."));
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
    void failedRestoreAllowsRetryUntilTheFirstSuccess()
    {
        explore("/objective Original\n/pause one\n");
        String text = explore("/restore absent\n/restore one\n/restore one\n/objective\n");
        assertTrue(text.contains("Restore failed"));
        assertTrue(text.contains("Objective: Original"));
        assertEquals(1, text.lines()
                .filter(line -> line.contains("Restore only"))
                .count());
    }

    @Test
    void answeringAfterRestoreUpdatesTheSessionsUsedByTheNextPause()
    {
        explore("ref:a.md\n/revise\n/pause original\n");
        String resumed = explore("/restore absent\n/restore original\n/answer After restore\n/pause updated\n");
        assertTrue(resumed.contains("Restore failed"), resumed);
        assertTrue(resumed.contains("Your response: After restore"), resumed);

        String updated = explore("/restore updated\n");
        assertTrue(updated.contains("Your response: After restore"), updated);
        assertTrue(updated.contains("First key"), updated);
        assertFalse(explore("/restore original\n").contains("After restore"));
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void refusesExcessVisitsAndKeepsSiblingSaveable(boolean back) throws Exception
    {
        String visit = back ? "alpha\n/back\n" : "alpha\n";
        String result = explore(visit.repeat(1024) + "alpha\n/pause full\n");
        assertTrue(result.contains("Visit limit reached"));
        assertTrue(result.contains("Paused."));
        String restored = explore("/restore full\nalpha\n/new\n/objective Sibling\n/pause next\n");
        assertTrue(restored.contains("Visit limit reached"));
        var saved = checkpoints.orElseThrow().restore("next", source);
        assertEquals(Optional.of("Sibling"), saved.active().objectiveLabel());
        assertTrue(saved.switchTo(1));
        assertEquals(1024, saved.active().history().size());
        assertEquals(back ? 0 : 1024, saved.active().navigation().framesFromCurrent().size());
    }

    @Test
    void rejectedSearchAfterRestorePreservesTheDraftAndAllowsAnotherPause() throws Exception
    {
        explore("ref:a.md\n/draft Keep\n/pause first\n");
        String topic = "x".repeat(65536);
        String text = explore("/restore first\n" + topic + "\n/draft\n/pause next\n");
        assertTrue(text.contains("Visit too large"));
        assertFalse(text.contains(topic));
        var active = checkpoints.orElseThrow().restore("next", source).active();
        assertEquals("Keep", active.draft().orElseThrow().text());
        assertEquals(1, active.history().size());
        assertEquals(1, active.navigation().framesFromCurrent().size());
    }

    @Test
    void reopeningAnOversizedNewTitleKeepsThePromptAvailable() throws IOException
    {
        explore("ref:a.md\n/pause first\n");
        Files.writeString(notes.resolve("a.md"), "# " + "x".repeat(65536) + "\n");
        String result = explore("/reopen first 1\n/objective Live\n");
        assertTrue(result.contains("Objective: Live"));
        assertFalse(result.contains("x".repeat(256)));
    }

    @Test
    void reportsOversizedFieldWithoutRepeatingItsContentsAndAllowsCorrection()
    {
        String secret = "漢".repeat(21846);
        String result = explore("/new\n/objective " + secret + "\n/pause bad\n/objective Fixed\n/pause good\n");
        int failure = result.indexOf("Pause failed");
        assertTrue(failure >= 0);
        String after = result.substring(failure);
        assertTrue(after.contains("Session 2 objective exceeds 65535 modified UTF-8 bytes"), after);
        assertFalse(after.contains("漢"));
        assertTrue(after.contains("Paused."));
        assertFalse(Files.exists(saves.resolve("bad.study")));
        assertTrue(Files.exists(saves.resolve("good.study")));
    }

    @Test
    void oversizedSourceDigestDoesNotDiscloseTheSourceInTheDiagnostic() throws IOException
    {
        Files.writeString(notes.resolve("a.md"), "# Alpha\n## Recap\n" + "private".repeat(10000));
        String result = explore("ref:a.md\n/pause large\n");
        int failure = result.indexOf("Pause failed");
        assertTrue(failure >= 0);
        String notice = result.substring(failure);
        assertTrue(notice.contains("Session 1 source field exceeds 65535"), notice);
        assertFalse(notice.contains("private"));
        assertFalse(Files.exists(saves.resolve("large.study")));
    }

    @Test
    void shorteningThePathCanMakeTheSameNameSaveableWithoutTrimmingHistory() throws Exception
    {
        String topic = "x".repeat(60000);
        String text = explore((topic + "\n").repeat(6) + "/pause retry\n/back\n/pause retry\n");
        assertTrue(text.contains("Text edits alone cannot close the gap"));
        assertTrue(text.contains("Paused."));
        var active = checkpoints.orElseThrow().restore("retry", source).active();
        assertEquals(6, active.history().size());
        assertEquals(5, active.navigation().framesFromCurrent().size());
    }

    @Test
    void retainedHistoryAloneCanExceedTheBudgetAfterBack()
    {
        String topic = "sensitive".repeat(7000);
        String commands = (topic + "\n/back\n").repeat(9);
        String text = explore(commands + "/new\n/objective Live\n/pause huge\n/objective\n");
        String notice = text.substring(text.indexOf("Pause failed"));
        assertTrue(notice.contains("Session 1 uses"));
        assertTrue(notice.contains("History alone exceeds 1 MiB"));
        assertFalse(notice.contains("Shorten"));
        assertFalse(notice.contains("sensitive"));
        assertTrue(notice.contains("Objective: Live"));
        assertFalse(Files.exists(saves.resolve("huge.study")));
    }

    @Test
    void oversizedPauseRetainsLiveObjectiveAndPublishesNothing()
    {
        String largeSession = "/objective " + "a".repeat(65535) + "\n/new\n";
        String text = explore(largeSession.repeat(16) + "/objective Live\n/pause huge\n/objective\n");
        assertTrue(text.contains("Pause failed. The checkpoint exceeds 1 MiB."));
        assertTrue(text.contains("65535 editable text bytes"));
        assertTrue(text.contains("Shorten"));
        assertTrue(text.indexOf("Pause failed") < text.lastIndexOf("Objective: Live"));
        assertFalse(Files.exists(saves.resolve("huge.study")));
    }

    @Test
    void pauseRefusesAChangedRecapEvenWhenTheHistoryTitleStillMatches()
    {
        var reads = new AtomicInteger();
        source = changingSource(reads, 2);

        String text = explore("ref:a.md\n/objective Keep me\n/pause changed\n/objective\n");
        assertTrue(text.contains("Pause failed"));
        assertTrue(text.lastIndexOf("Keep me") > text.indexOf("Pause failed"));
        assertFalse(Files.exists(saves.resolve("changed.study")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "/draft Hidden draft\n/back\n"})
    void staleInactiveFrameOrDetachedDraftReportsItsSession(String draft)
    {
        source = changingSource(new AtomicInteger(), 1);
        String result = explore("/new\nref:a.md\n" + draft + "/switch 1\n/pause stale\n/objective Live\n");
        assertTrue(result.contains("Pause failed. Session 2 source changed or missing"), result);
        String after = result.substring(result.indexOf("Pause failed"));
        assertFalse(after.contains("Alpha"));
        assertFalse(after.contains("Hidden draft"));
        assertTrue(after.contains("Objective: Live"));
        assertFalse(Files.exists(saves.resolve("stale.study")));
    }

    @Test
    void finalRecheckNamesTheFullViewOwnerEvenWhenHistoryWasReadFirst() throws IOException
    {
        var reads = new AtomicInteger();
        source = changingSource(reads, 3);
        String result = explore("ref:a.md\n/back\n/new\nref:a.md\n/new\n/pause race\n");
        assertTrue(result.contains("Pause failed. Session 2 source changed or missing"), result);
        assertEquals(4, reads.get());
        try (var files = Files.list(saves)) {
            assertEquals(0, files.count());
        }
    }

    @Test
    void unavailableStorageDoesNotSuggestRenamingOrDisclosePaths() throws IOException
    {
        Files.writeString(saves, "existing file");
        String result = explore("/pause blocked\n/objective Live\n");
        assertTrue(result.contains("Pause failed. Check save storage"), result);
        String after = result.substring(result.indexOf("Pause failed"));
        assertFalse(after.contains(saves.toString()));
        assertFalse(after.contains("new name"));
        assertTrue(after.contains("Objective: Live"));
        assertEquals("existing file", Files.readString(saves));
    }

    @Test
    void temporarySourceFailureOnPauseIsPrivateAndRetryable()
    {
        var reads = new AtomicInteger();
        source = new StudySource(new RecapWorkflow(topic -> List.of(), reference -> {
            if (reads.incrementAndGet() == 2) {
                throw new NoteAccessFailure(NoteAccessOperation.READ_NOTE, "private/path", new IOException());
            }
            return Optional.of(new RecapNote("Alpha", "a.md", Optional.empty()));
        }), () -> true);
        String result = explore("ref:a.md\n/pause retry\n/pause retry\n");
        assertTrue(result.contains("Pause failed. Session 1 source unavailable"), result);
        assertTrue(result.contains("Paused."));
        assertFalse((result + cli.diagnostics()).contains("private/path"));
    }

    @Test
    void restoreRechecksRetainedContentBeforeDisplayingAnything()
    {
        source = changingSource(new AtomicInteger(), Integer.MAX_VALUE);
        explore("ref:a.md\n/objective Private\n/pause initial\n");
        source = changingSource(new AtomicInteger(), 1);
        String text = explore("/restore initial\n/objective\n");
        assertTrue(text.contains("Restore failed"));
        assertFalse(text.contains("Private"));
        assertFalse(text.contains("Original"));
    }

    @Test
    void repeatedRequestsShareVerificationOnlyWithinOneOperation()
    {
        var reads = new AtomicInteger();
        source = changingSource(reads, Integer.MAX_VALUE);
        assertTrue(explore("ref:a.md\n".repeat(10) + "/draft text\n/pause repeated\n")
                .contains("Paused."));
        assertEquals(12, reads.get());
        assertTrue(explore("/restore repeated\n/draft\n")
                .contains("text"));
        assertEquals(14, reads.get());
    }

    private StudySource changingSource(AtomicInteger reads, int originalReads)
    {
        return new StudySource(changingWorkflow(reads, originalReads), () -> true);
    }

    private RecapWorkflow changingWorkflow(AtomicInteger reads, int originalReads)
    {
        return new RecapWorkflow(topic -> List.of(), reference -> {
            String text = reads.incrementAndGet() <= originalReads ? "Original" : "Updated";
            return Optional.of(new RecapNote("Alpha", "a.md", Optional.of(text)));
        });
    }

    @Test
    void denialDuringTheFinalReadCannotPublishOrRedisplayCachedText()
    {
        var reads = new AtomicInteger();
        var workflow = changingWorkflow(reads, Integer.MAX_VALUE);
        var restricted = new StudySource(workflow, () -> reads.get() < 3);
        var input = new Scanner("ref:a.md\n/draft Private\n/pause denied\n/draft\n");
        assertEquals(1, cli.run(restricted, checkpoints, input, "--explore"));
        assertTrue(cli.diagnostics()
                .contains("Access denied"));
        assertFalse(cli.transcript()
                .contains("Private"));
        assertFalse(Files.exists(saves.resolve("denied.study")));
    }

    @Test
    void unexpectedReaderBugIsNotReportedAsBadSaveData()
    {
        var reads = new AtomicInteger();
        var workflow = new RecapWorkflow(topic -> List.of(), reference -> {
            if (reads.incrementAndGet() > 1) {
                throw new IllegalArgumentException("reader failure");
            }
            return Optional.of(new RecapNote("Alpha", "a.md", Optional.empty()));
        });
        source = new StudySource(workflow, () -> true);
        var failure = assertThrows(IllegalArgumentException.class, () -> explore("ref:a.md\n/pause one\n"));
        assertEquals("reader failure", failure.getMessage());
        assertFalse(Files.exists(saves.resolve("one.study")));
    }

    @Test
    void invalidPauseNameDoesNotRereadTheSource()
    {
        var reads = new AtomicInteger();
        var workflow = new RecapWorkflow(topic -> List.of(), reference -> {
            reads.incrementAndGet();
            return Optional.of(new RecapNote("Alpha", "a.md", Optional.empty()));
        });
        source = new StudySource(workflow, () -> true);

        String output = explore("ref:a.md\n/pause ../invalid\n");
        assertTrue(output.contains("Pause failed. Invalid name"));
        assertTrue(output.contains("1-48 ASCII letters"));
        assertEquals(1, reads.get());
        assertFalse(Files.exists(saves));
    }

    @Test
    void noImplicitSaveOrReplacementOfLiveWork()
    {
        explore("alpha\n/done\n");
        assertFalse(Files.exists(saves));
        explore("/objective Original\n/pause one\n");
        String text = explore("/objective Live\n/restore one\n/pause one\n/objective\n");
        assertTrue(text.contains("Restore only"));
        assertTrue(text.contains("Pause failed. Name already in use"));
        assertTrue(text.contains("Live"));
        assertTrue(explore("/restore one\n/objective\n")
                .contains("Original"));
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
        checkpoints = Optional.of(new StudyCheckpoints(saves, other));
        assertTrue(explore("/restore one\n")
                .contains("Restore failed"));
    }

    @Test
    void brokenFileAndTraversalAreRejected() throws IOException
    {
        assertTrue(explore("/pause ../escape\n")
                .contains("Pause failed"));
        assertFalse(Files.exists(directory.resolve("escape.study")));
        explore("alpha\n1\n/pause one\n");
        Files.writeString(saves.resolve("one.study"), "truncated");
        assertTrue(explore("/restore one\n")
                .contains("Restore failed"));
    }

    @Test
    void revokedDuringRestoreExitsWithoutDisplayingAnythingSaved()
    {
        explore("alpha\n1\n/pause one\n");
        var checks = new AtomicInteger();
        var restricted = new StudySource(sampleWorkflow, () -> checks.incrementAndGet() < 4);
        assertEquals(1, cli.run(restricted, checkpoints, new Scanner("/restore one\n"), "--explore"));
        assertFalse(cli.transcript()
                .contains("Summary"));
    }

    @Test
    void failedPauseRetainsLiveQuestionAndNoFile() throws IOException
    {
        var input = RecapCliHarness.inputWithActionBetweenReads("alpha\n1\n/revise\n",
                () -> notes.resolve("a.md")
                        .toFile()
                        .delete(), "/pause stale\n/reveal\n");
        assertEquals(0, cli.run(source, checkpoints, input, "--explore"));
        assertTrue(cli.transcript()
                .contains("Pause failed"));
        assertTrue(cli.transcript()
                .contains("First key"));
        assertFalse(Files.exists(saves.resolve("stale.study")));
    }

    @Test
    void staleVersionAndSymlinkAreRejected() throws Exception
    {
        explore("alpha\n1\n/pause one\n");
        var file = saves.resolve("one.study");
        Files.createSymbolicLink(saves.resolve("alias.study"), file);
        assertTrue(explore("/restore alias\n")
                .contains("Restore failed"));
        var data = Files.readAllBytes(file);
        data[32 + 2] ^= 1;
        var checksum = java.security.MessageDigest.getInstance("SHA-256")
                .digest(java.util.Arrays.copyOfRange(data, 32, data.length));
        System.arraycopy(checksum, 0, data, 0, 32);
        Files.write(file, data);
        assertTrue(explore("/restore one\n")
                .contains("Restore failed"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"AGENT_LED", "BOUNDED_AI"})
    void unavailableModeCannotOpenFile(String mode)
    {
        explore("alpha\n1\n/pause one\n");
        var blocked = new StudySource(sampleWorkflow, () -> fail("Access attempted"));
        assertEquals(2, cli.run(blocked, checkpoints, new Scanner("/restore one\n"), "--explore", "--mode=" + mode));
        assertFalse(cli.transcript()
                .contains("Summary"));
    }

    @Test
    void listReviewAndDeleteDoNotModifyLiveWork() throws IOException, NoteAccessFailure
    {
        assertTrue(explore("/saves\n")
                .contains("No matching saves."));
        assertFalse(Files.exists(saves));
        explore("/objective PrivateLabel\n/pause lesson\n");
        Path file = saves.resolve("lesson.study");
        var now = java.time.Instant.now();
        Files.setLastModifiedTime(file, java.nio.file.attribute.FileTime.from(now.minus(java.time.Duration.ofDays(30))));
        assertFalse(checkpoints.get()
                .list(source, now.minusSeconds(60))
                .getFirst()
                .reviewDue());
        String listed = explore("/saves\n/delete lesson\n");
        assertTrue(listed.contains("lesson | 30 days old | review retention"));
        assertFalse(listed.contains("PrivateLabel"));
        assertTrue(Files.exists(file));
        String text = explore("/saves\n/restore lesson\n/delete lesson confirm\n/objective\n/saves\n");
        assertTrue(text.contains("Deleted the named checkpoint"));
        assertTrue(text.contains("PrivateLabel"));
        assertTrue(text.contains("No matching saves."));
        assertFalse(Files.exists(file));
    }

    @Test
    void invalidOrUnrelatedFilesCannotBeListedOrDeleted() throws IOException
    {
        explore("/pause original\n");
        Path file = saves.resolve("original.study");
        Files.createSymbolicLink(saves.resolve("alias.study"), file);
        Files.writeString(saves.resolve("broken.study"), "bad");
        var other = Files.createDirectory(directory.resolve("other"));
        checkpoints = Optional.of(new StudyCheckpoints(saves, other));
        assertTrue(explore("/saves\n/delete original confirm\n")
                .contains("No matching saves."));
        assertTrue(Files.exists(file));
        checkpoints = Optional.of(new StudyCheckpoints(saves, notes));
        String output = explore("/saves\n/delete alias confirm\n/delete broken confirm\n"
                + "/delete ../original confirm\n/delete original confirm extra\n");
        assertFalse(output.contains("alias |"));
        assertFalse(output.contains("broken |"));
        assertTrue(Files.isSymbolicLink(saves.resolve("alias.study")));
        assertTrue(Files.exists(saves.resolve("broken.study")));
        assertTrue(Files.exists(file));
    }

    @Test
    void changedSessionDoesNotStrandOtherNestedWork() throws IOException
    {
        explore("alpha\n1\n/revise\n/answer Sensitive\n/new\nbeta\n1\n/draft Separate\n"
                + "/revise\n/answer Survives\n/recap\n/pause lesson\n");
        Files.writeString(notes.resolve("a.md"), ALPHA.replace("First prompt", "Replacement"));
        String text = explore("/restore lesson\n/inspect lesson\n/recover lesson 1\n/recover lesson 2\n/resume\n/draft\n");
        assertTrue(text.contains("Restore failed"));
        assertTrue(text.contains("Session 1 | changed or missing"));
        assertTrue(text.contains("Session 2 (active) | verified"));
        assertTrue(text.contains("Your response: Survives"));
        assertTrue(text.contains("Separate"));
        assertFalse(text.contains("Sensitive"));
        assertFalse(text.contains("Replacement"));
        assertTrue(Files.exists(saves.resolve("lesson.study")));
    }

    @Test
    void onlyRetainedViewsShowTheSnapshotNoticeAndNeitherRecoveryOffersSuggestions()
    {
        explore("ref:a.md\n/pause lesson\n");
        String restored = explore("/restore lesson\n");
        String reopened = explore("/reopen lesson 1\n");

        assertTrue(restored.contains("Restored snapshot."), restored);
        assertFalse(reopened.contains("Restored snapshot."), reopened);
        for (var text : List.of(restored, reopened)) {
            assertTrue(text.contains("Summary"), text);
            assertFalse(text.contains("Suggestion:"), text);
        }
    }

    @Test
    void freshLookupUsesUpdatedQuestionWithoutOldAnswerOrDraft() throws IOException
    {
        explore("alpha\n1\n/draft OldDraft\n/revise\n/answer OldResponse\n/pause lesson\n");
        Files.writeString(notes.resolve("a.md"), ALPHA.replace("First prompt", "Replacement"));
        String text = explore("/inspect lesson\n/reopen lesson 1\n/revise\n/draft\n");
        assertTrue(text.contains("Replacement"));
        assertFalse(text.contains("OldDraft"));
        assertFalse(text.contains("OldResponse"));
        assertFalse(text.contains("First key"));
        assertFalse(text.contains("Suggestion:"));
        Files.writeString(notes.resolve("a.md"), ALPHA);
        assertTrue(explore("/restore lesson\n")
                .contains("OldResponse"));
    }

    @Test
    void missingFocusInvalidNumberAndLateRecoveryLeaveLiveStateAlone() throws IOException
    {
        explore("alpha\n1\n/pause lesson\n");
        Files.move(notes.resolve("a.md"), directory.resolve("away.md"));
        String text = explore("/reopen lesson 1\n/recover lesson 0\n/recover lesson 99\n"
                + "/objective LiveWork\n/reopen lesson 1\n/recover lesson 1\n/objective\n");
        assertEquals(3, text.split("Restore failed", -1).length - 1);
        assertEquals(2, text.split("Restore only", -1).length - 1);
        assertTrue(text.contains("LiveWork"));
        assertFalse(text.contains("Summary"));
    }

    @Test
    void revokedBeforeDeletionPreservesFile() throws IOException
    {
        explore("/pause lesson\n");
        var calls = new AtomicInteger();
        var restricted = new StudySource(sampleWorkflow, () -> calls.incrementAndGet() < 3);
        assertEquals(1, cli.run(restricted, checkpoints, new Scanner("/delete lesson confirm\n"), "--explore"));
        assertTrue(Files.exists(saves.resolve("lesson.study")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"BOUNDED_AI", "AGENT_LED"})
    void unsupportedModeCannotManageSaves(String mode)
    {
        explore("/pause lesson\n");
        var input = new Scanner("/saves\n/delete lesson confirm\n/reopen lesson 1\n");
        assertEquals(2, cli.run(source, checkpoints, input, "--explore", "--mode=" + mode));
        assertFalse(cli.transcript()
                .contains("lesson"));
        assertTrue(Files.exists(saves.resolve("lesson.study")));
    }

    @Test
    void closurePreservesOtherSessionsAndOnlyPersistsTheOutcome() throws IOException
    {
        String preview = explore("alpha\n1\n/revise\n/answer Kept\n/new\n/objective DiscardMe\n"
                + "/complete\n/objective\n/complete confirm\n/abandon confirm\n/switch 1\n/pause closed\n");
        assertTrue(preview.contains("Objective: DiscardMe"));
        String data = Files.readString(saves.resolve("closed.study"), StandardCharsets.ISO_8859_1);
        assertTrue(data.contains("sample-study/2/NON_AI"));
        assertFalse(data.contains("DiscardMe"));
        String restored = explore("/inspect closed\n/recover closed 2\n/restore closed\n/sessions\n"
                + "/switch 2\n/switch 3\n/reveal\n");
        assertTrue(restored.contains("Session 2 | COMPLETED"));
        assertTrue(restored.contains("Session 3 | ABANDONED"));
        assertTrue(restored.contains("Restore failed"));
        assertTrue(restored.contains("2. COMPLETED"));
        assertTrue(restored.contains("3. ABANDONED"));
        assertTrue(restored.contains("Session 2 is closed (COMPLETED)."));
        assertTrue(restored.contains("Session 3 is closed (ABANDONED)."));
        assertTrue(restored.contains("Your response: Kept"));
    }

    @Test
    void openSessionsKeepVersionOneAndSuspendedRevision()
            throws IOException
    {
        explore("alpha\n1\n/revise\n/skip\n/answer Pricing\n/new\n/pause open\n");
        String data = Files.readString(saves.resolve("open.study"), StandardCharsets.ISO_8859_1);
        assertTrue(data.contains("sample-study/1/NON_AI"));
        String text = explore("/restore open\n/switch 1\n/next\n/sessions\n");
        assertTrue(text.contains("Your response: Pricing"));
        assertTrue(text.contains("Second key"));
        assertTrue(text.contains("* 1. Note: Alpha"));
    }

    @Test
    void branchAtEnclosingRevisionAfterNestedNoteGoesMissing() throws IOException
    {
        explore("/objective Practice\nalpha\n1\n/draft Separate\n/revise\n/skip\n/answer OuterAnswer\n"
                + "beta\n1\n/revise\n/answer NestedAnswer\n/pause nested\n");
        Files.move(notes.resolve("b.md"), directory.resolve("away.md"));
        String text = explore("/restore nested\n/outer nested 1\n/draft\n/objective\n/history\n/pause branch\n");
        assertTrue(text.contains("Restore failed"));
        assertTrue(text.contains("Your response: OuterAnswer"));
        assertTrue(text.contains("Second key"));
        assertTrue(text.contains("Separate"));
        assertTrue(text.contains("Practice"));
        assertFalse(text.contains("NestedAnswer"));
        assertFalse(text.contains("Beta"));
        assertTrue(explore("/restore branch\n")
                .contains("OuterAnswer"));
        Files.move(directory.resolve("away.md"), notes.resolve("b.md"));
        assertTrue(explore("/restore nested\n")
                .contains("NestedAnswer"));
    }

    @Test
    void changedParentCannotBeSkippedOrRestored() throws IOException
    {
        explore("alpha\n1\n/revise\n/answer SecretResponse\n/recap\n/pause parent\n");
        Files.writeString(notes.resolve("a.md"), ALPHA.replace("First key", "New key"));
        String text = explore("/outer parent 1\n");
        assertTrue(text.contains("Restore failed"));
        assertFalse(text.contains("SecretResponse"));
        assertFalse(text.contains("New key"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"BOUNDED_AI", "AGENT_LED"})
    void unavailableModesCannotBranchOrClose(String mode)
    {
        var blocked = new StudySource(sampleWorkflow, () -> fail("Unexpected read"));
        var input = new Scanner("/outer saved 1\n/complete confirm\n");
        assertEquals(2, cli.run(blocked, checkpoints, input, "--explore", "--mode=" + mode));
        assertFalse(cli.transcript()
                .contains("is closed"));
    }

    @Test
    void resumeByNumberReturnsToNearestComparisonAndPreservesOtherSession()
    {
        explore("alpha\n1\n/revise\n/skip\n/answer ParentResponse\nbeta\n1\n/revise\n"
                + "/answer NestedResponse\n/recap\n/new\nalpha\n/pause nested\n");
        String text = explore("/restore nested\n/resume 1\n/next\n/resume\n/switch 2\n1\n");
        assertTrue(text.contains("Your response: NestedResponse"));
        assertTrue(text.contains("Your response: ParentResponse"));
        assertTrue(text.contains("Second key"));
        assertTrue(text.contains("Summary"));
    }

    @Test
    void failedResumeLeavesActiveSelectionAndTargetHistoryIntact()
    {
        explore("beta\n1\n/new\n/complete confirm\nalpha\n/pause selections\n");
        String text = explore("/restore selections\n/resume 1\n/resume 2\n/resume 999\n1\n/switch 1\n/history\n");
        assertTrue(text.contains("Summary"));
        assertTrue(text.contains("Note: Beta"));
        assertTrue(text.contains("No revision"));
    }

    @Test
    void explicitOuterBranchLeavesStaleDraftOnlyInOriginalSave() throws IOException
    {
        explore("alpha\n1\n/revise\n/answer RetainedAnswer\nbeta\n1\n/draft DetachedText\n/pause saved\n");
        Path beta = notes.resolve("b.md");
        String original = Files.readString(beta);
        Files.writeString(beta, original.replace("Nested key", "Updated"));
        String text = explore("/outer saved 1\n/outer saved 1 without-draft\n/draft\n/pause branch\n");
        assertTrue(text.contains("Restore failed"));
        assertTrue(text.contains("Your response: RetainedAnswer"));
        assertTrue(text.contains("No draft in this session."));
        assertFalse(text.contains("DetachedText"));
        assertTrue(explore("/restore branch\n").contains("RetainedAnswer"));
        Files.writeString(beta, original);
        assertTrue(explore("/restore saved\n/draft\n").contains("DetachedText"));
    }

    @Test
    void omittingDraftStillVerifiesTheEnclosingQuestion() throws IOException
    {
        explore("alpha\n1\n/revise\n/answer PrivateAnswer\n/recap\n/pause saved\n");
        Files.writeString(notes.resolve("a.md"), ALPHA.replace("First key", "Changed"));
        String text = explore("/outer saved 1 without-draft\n");
        assertTrue(text.contains("Restore failed"));
        assertFalse(text.contains("PrivateAnswer"));
    }
}
