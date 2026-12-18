# Refactoring review · 2026-12-17

> Historical snapshot. See the [integrated changes and verification](2026-12-17-integration.md) for current outcomes.

For subsequent implementation see [incremental refactoring](2026-12-17-refactoring.md).

The request was to make the code easier to follow, with particular attention to
packages, access, duplication, responsibilities and Java type choices. Review
only. All changes below are **proposed**. No implementation or publication approved.

## Scope and evidence

- [Main at 6fc3e30](https://github.com/saharshpoddarorg/personal-digital-platform/tree/6fc3e30) includes #23. Reviewed 28 production and 13 test Java files.
- [Guided revision at 25f8962](https://github.com/saharshpoddarorg/personal-digital-platform/tree/25f8962) has 35 production and 16 test files. [#24](https://github.com/saharshpoddarorg/personal-digital-platform/pull/24) merged into `codex/recap-source-isolation` at 8059ba2 with the same tree. It is outside main. Planning [#18](https://github.com/saharshpoddarorg/personal-digital-platform-planning/pull/18) also merged into that parent branch. Neither repository had open PRs.
- Checked handwritten Gradle configuration, the maintenance script and sample flow. Excluded generated wrapper internals. Initial sandbox restrictions blocked GitHub and a Gradle lock. Retried successfully with approved access. Java 25 offline Gradle tests in clean temporary exports passed 126 and 155 cases respectively, zero failures, errors or skips. Bash syntax passed. No dependency updates or IDE changes.
- A lightweight copy/paste scan found no repeated five-line Java windows after filtering imports, declarations of packages, annotations, comments, blank lines and standalone braces. A second exact scan found no non-overlapping 60-token copies within production or within tests per version. These are heuristics, not PMD CPD or a guarantee against near duplicates.

## Guided branch first · one reproducible failure

[RecapReader.java](https://github.com/saharshpoddarorg/personal-digital-platform/blob/25f8962/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/RecapReader.java#L20) accepts any immutable copy of a question list.
[RevisionInteraction.start](https://github.com/saharshpoddarorg/personal-digital-platform/blob/25f8962/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/RevisionInteraction.java#L65) checks for an empty list and passes the rest through. GuidedRevision rejects more than three. The Markdown adapter only reads slots 1–3.

Reproduced with this temporary Java caller using the public API and input
`ref:four`, `/revise`, `/done`. The note appeared, then an uncaught
IllegalArgumentException at GuidedRevision.java:33 terminated the run before Done.

```java
var questions = Collections.nCopies(4, new RevisionQuestion("Q", "A"));
var note = new RecapReader.RecapNote("Four", "example", Optional.empty(), questions);
var workflow = new RecapWorkflow(topic -> List.of(), ref -> Optional.of(note));
RecapCli.run(workflow, new String[]{"--explore"});
```

**First proposed increment** — add a failing CLI test with four distinct prompts.
Let revision select the first three for one exercise, keeping the entire note.
Use the same selection for start and restore. Keep strict validation for an
individual exercise and preserve full source comparisons. Check 0, 1, 3 and 4
questions, reveal/skip, returning to the note and restoring question 3.
An alternative is a clear refusal with the note left open if truncating the
exercise is undesirable. This behavior choice needs approval. Catching every
IllegalArgumentException would also hide unrelated defects.

## Both versions · follow one interaction

For `strategy` then `2`, Application wires the Markdown repository into
NoteSearch and RecapReader. RecapCli validates options. RecapInput prompts,
RecapCommandParser turns the selection into SelectNote, and RecapCliSource
checks access around the workflow call. RecapWorkflow reads the reference.
RecapOutput prints the result. Quick lookup ends here. In exploration,
RecapNavigation retains the view so Back can restore the numbered search
without reading the directory again.

1. **Make the loop visible.** [RecapConversation.run and nextRequest](https://github.com/saharshpoddarorg/personal-digital-platform/blob/6fc3e30/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/RecapConversation.java#L51)
   each loop. A method named nextRequest can switch sessions, refresh, and on
   the guided branch save and terminate the process. Use one loop that reads
   one command, handles exit, checks access and dispatches. Keep input retries
   in RecapInput and lookup result handling in one method. Give exploration
   commands a single dispatch point. Avoid a handler class per command.
   Compare quick lookup, Other, invalid commands, switch, Back, failed refresh,
   EOF, denial during input and denial during read. Preserve stdout, stderr,
   exit status and repository call counts.
2. **Simplify mode selection.** [RecapWorkflow](https://github.com/saharshpoddarorg/personal-digital-platform/blob/6fc3e30/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/RecapWorkflow.java#L73)
   stores a private interface, method reference and map per workflow for one
   implementation. Use a single immutable set containing NON_AI for supports
   and availableModes, then guard prepare and switch on the request directly.
   Keep unsupported modes side-effect free. Revisit dispatch when a second
   implementation exists. This is the smallest independent cleanup on main.
3. **Split tests by behavior as they change.** RecapConversationTest covers
   lookup, drafts, restart, navigation and suggestions. Move draft and
   suggestion scenarios into focused tests first. Reuse RecapCliHarness for
   streams and a small workflow fixture if needed. Keep input transcripts
   and expected output visible. Avoid a shared test superclass.

## Guided branch · separate recovery from the conversation

- [RecapCommand.java:9](https://github.com/saharshpoddarorg/personal-digital-platform/blob/25f8962/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/RecapCommand.java#L9)
  uses Checkpoint(boolean pause, String name). Prefer Pause(name) and
  Restore(name) records with explicit switch cases. Pause exits only on success.
  Restore can retry after failure and must never replace live work. Test those
  paths before simplifying the restoreAllowed flag.
- RecapExploration.java:45–90 repeats mode, storage and denial checks and
  embeds terminal wording. RecapConversation.java:111 and RecapOutput.java:31
  contain more wording. Keep the permission checks at the points of use.
  Put status text and help in RecapCliMessages, stream routing in RecapOutput,
  and failure handling for save/restore together. Preserve the distinction
  between fatal access denial and retryable storage failure.
- StudyCheckpoint.java:31–132 combines the binary layout, live source reads,
  history checks and session reconstruction. First pair read/write methods
  for a session, frame and visit. Then isolate source verification from byte
  parsing. Keep LocalStudyFiles responsible for private files and publication.
  Test with a saved version-1 fixture as well as round trips, damaged data,
  stale inactive sessions and revoked access. Avoid making internal session
  objects public just to move the file code.
- LocalStudyFiles.java:46–48 checks the 1 MiB limit after encode has buffered
  and copied everything. Bound the write while encoding. Test just below,
  at and above the limit with multiple individually legal fields. A rejected
  pause must keep the live session and publish no file.

## Packages, access and type choices

- **Keep** the existing knowledge.search, recap, storage.markdown and text
  responsibilities. One Markdown repository can implement two small interfaces.
  This keeps storage replaceable and avoids duplicate file policy. Keep
  Application as the wiring point. Do not introduce a generic service layer.
- **Break the guided package cycle.** RecapReader imports revision.RevisionQuestion
  while GuidedRevision imports recap.RecapWorkflow.ExecutionMode. Consider
  moving the authored question value to recap alongside RecapNote. Revision
  would then depend on recap in one direction. Check Java callers first since
  moving a public type changes imports. Avoid a new common package for one value.
- Keep CLI collaborators package-private. Subpackages would force broader
  access today. A future storage package can own byte-in/byte-out file I/O
  once it no longer needs RecapCliSource or the live switcher.
- No redundant public interface members found. Keep public on top-level
  public contracts, repository overrides, and the public record's canonical
  constructor. Keep helpers private and test classes package-private.
  No protected hooks or abstract base classes are justified. Follow the
  [Java conventions](../java-conventions.md).
- Use records for immutable data, sealed interfaces for alternatives carrying
  different data, enums for fixed actions, final classes for evolving state.
  StudyFrame.Revision wraps a mutable exercise, so it is a live frame.
  GuidedRevision.Position is the value to save. Avoid treating both as frozen.
- Keep separate numeric rules for signed note choices and unsigned sessions,
  exact reference whitespace, Markdown LF and native terminal endings.
  Refresh compares all note fields while a draft warning deliberately ignores
  changes to questions. Merging these similar rules would change behavior.
- Gradle already shares library pins through versions.gradle. Keep wrapper
  version validation stricter than the general release pattern. The two
  wrapper invocations bootstrap and refresh with different Gradle versions.
  Preserve them. No new build plugin is needed for this review.

## Developer walkthrough and naming review

The follow-up asks whether each name reveals what a type owns and whether
a developer would look in its current package. These are **proposals**.
The table covers both trees. † marks a type present only in guided revision.
Checked callers in production and the corresponding test locations.

### Start with the ambiguity a developer actually encounters

Suppose switching to session 2 shows the wrong numbered choices. Should a
contributor open RecapCliSession, RecapSessionSwitcher, RecapNavigation,
RecapExploration or RecapConversation? Trace the ownership in this order.

| Question | Current code | Proposed reading at the call site |
|---|---|---|
| Did the text become the right command? | RecapCommandParser.parseSwitchSession | Keep `SwitchSession(2)` |
| Was the right session selected? | RecapSessionSwitcher.switchTo | `sessions.switchTo(2)` on ExplorationSessions |
| Which search supplies numbers? | RecapCliSession.navigation and RecapNavigation.choices | `sessions.active().navigation().currentChoices()` |
| Did switching read the source? | RecapExploration.restoreSnapshot | `displayCurrentFrame()` on the guided tree. Switching has already changed the state. This step only displays it. |
| Where should the answer be proved? | RecapCliTest and RecapConversationTest | RecapNavigationTest for choices, a switching scenario for the transcript and read count |

The distinction matters when adding a new operation. **Back** changes the
path, **switch** changes the active session, **refresh** reads the source,
and **restore** on the guided branch rebuilds sessions from a file. Avoid
using “restore” for a method that only prints a view.

### Package and type inventory

Names in the decision column are suggested only where they add information.
Keep package access unless the caller actually crosses a package boundary.

| Current home | Type | Decision and reason |
|---|---|---|
| root | Application | Keep the launcher and sample wiring here. Keep the public factory discoverable from the Java example. |
| knowledge.search | NoteSearch | Keep. The query contract and nested NoteMatch belong together. |
| knowledge.search | NoteReference, NoteAccessFailure | Names fit. Both are also used for direct reads. If reorganizing this public API, move these two to parent package knowledge. Keep NoteSearch in knowledge.search. Defer the import change while the only consumers share one source model. |
| recap | RecapReader, RecapWorkflow | Keep. Reader loads a note and workflow coordinates search and selection. Consider `execute(request, mode)` in a future API revision because `prepare` actually performs I/O. Preserve current callers. |
| recap | RecapRecommendationProvider | Prefer `RecapSuggestions` with `suggestExplanation(note, hasDraft)` for the single rule. Leave the decision here and its terminal wording in cli. Low priority because the type is public. |
| storage.markdown | MarkdownNote, MarkdownNoteRepository | Keep. One interprets lines, the other discovers and reads files. No extra DAO or parser interface. |
| text | LineEndings | Keep. Both Markdown storage and terminal presentation use it. |
| revision | GuidedRevision † | Keep the exercise and its Step and Position types together. No dependency on the CLI. |
| revision | RevisionQuestion † | Prefer `recap.RevisionQuestion` for the authored data returned with RecapNote. This breaks the cycle above without moving the existing public ExecutionMode. Check downstream imports. |
| cli | RecapCli, RecapOptions | Keep. The public entry point and its startup flags are easy to locate. |
| cli | RecapCliSource | Keep on main. On the guided branch, move optional save storage to the CLI wiring so the source only pairs a workflow with its access check. |
| cli | RecapConversation | Prefer `RecapCommandLoop` once it owns one loop. Keep one place to see when input stops. |
| cli | RecapExploration | Prefer `ExplorationCommands` after moving exploration dispatch here. Keep command execution separate from state. |
| cli | RecapCliSession, RecapSessionSwitcher | Prefer `ExplorationSession` and `ExplorationSessions`. One holds a draft, objective and navigation. The collection creates, selects, replaces and lists sessions. |
| cli | RecapNavigation | Keep for now. It owns both the return path and visit history. Name `focus()` and `focuses()` as `currentVisit()` and `currentVisitsBySession()` to distinguish them from history. |
| cli | RecapView, StudyFrame † | Keep the sealed types. A search or note is a snapshot. A revision frame can change. Use `frame` for StudyFrame parameters and reserve `view` for RecapView. |
| cli | RecapCommand, RecapCommandParser, RecapCommandSyntax | Keep. Typed commands, parsing and spellings serve distinct callers. Prefer `Lookup(request)` over `Submit(request)` to distinguish lookup from submitting an answer. |
| cli | NumberedChoices | Keep. Both session and note numbers are one-based. `isValidNumber(number, count)` says more than `contains(number, count)`. |
| cli | RecapInput, RecapOutput, RecapCliMessages | Keep. The input retry loop, stream selection and wording differ. Keep checkpoint strings with the messages. |
| cli | RecapResultFormatter, RecapSessionFormatter, RevisionFormatter † | Keep together. Each names what it renders. No shared abstract formatter. |
| cli | RevisionInteraction † | Prefer `RevisionCommands` if paired with ExplorationCommands. Its job is to apply commands to navigation and report notices. |
| cli | StudyCheckpoint † | Prefer `StudyCheckpointCodec` after separating source validation. It encodes and decodes data. The current name sounds like the saved value itself. |
| cli | LocalStudyFiles † | Extract `storage.study.StudyFileStore` only when it accepts names and bytes and owns file policy alone. Keep session reconstruction in cli. A direct move today would expose CLI internals. |

### Tests and migration order

- Keep test packages aligned with production. Keep RecapCliHarness in cli.
  RecapSelectionTest also checks command grammar, whitespace and quick mode.
  Rename it RecapCommandParserTest. RecapCliTest should make launch, exit
  and input failure cases easy to find. Group refresh cases in RecapRefreshTest.
  Keep RecapSourceIsolationTest focused on independent access decisions.
- Rename RecapSessionSwitcherTest to ExplorationSessionsTest and update fixtures.
  Keep RecapNavigationTest, RecapOptionsTest, NoteReferenceTest,
  RecapWorkflowTest, MarkdownNoteRepositoryTest, MarkdownNoteTest and
  LineEndingsTest beside their subjects. On the guided branch keep
  GuidedRevisionTest, name RevisionInteractionTest after its command owner,
  and retain StudyCheckpointTest as a cross-run test. Add byte-format tests
  separately when extracting the codec.
- **First naming-only increment** — rename the session pair, their focused
  test and `focus` methods in one change. Update active README links and
  Java conventions. Preserve historical records. Check compilation, all tests,
  switch/back/restart transcripts and unchanged read counts. Review the guided
  callers before merging across branches.
- Keep structural changes separate. Revisit public package moves only with
  an explicit compatibility decision. Never rename persisted Visit.Kind
  constants as cosmetic cleanup. StudyCheckpoint writes their names into
  version 1 saves. Keep CLI command spellings stable too.

## Handoff

Local branch `codex/recap-refactoring-review` from 6fc3e30. Only this record,
RESUME.md and docs/work/current.md changed. No commit, push or merge.
Next obtain approval for the guided regression and question policy, or start
with the isolated mode simplification if working only on main. Keep the
personal walkthrough, suggestion frequency, stale-source refusal, retention
and explicit deletion reviews open.
