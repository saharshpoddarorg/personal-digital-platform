# Package review · 2026-12-19

**Implemented on [PR #29](https://github.com/saharshpoddarorg/personal-digital-platform/pull/29).**
See [implementation and verification](#implementation-on-pr-29) for the
final result. The original review below describes the starting point.

Reviewed [PR #29](https://github.com/saharshpoddarorg/personal-digital-platform/pull/29)
at b7f8636 against main f31dafd. Planning main was 48b4f9a. No package
moves or public API changes in this review.

## Which responsibilities belong to a terminal?

Imagine a desktop client with a Back button and a list of saved sessions.
It needs the same return path, draft ownership, permission rechecks and
recovery rules. It does not need slash syntax, numbered text, a Scanner,
terminal messages or process exit codes. A decision can be UI independent
even when only the CLI uses it today. Keep sample-only limits explicit.

For example, when a user requests an enclosing revision, the terminal
parses `/outer demo 2`. The application selects session 2, finds the
nearest enclosing exercise, checks its retained material and returns a
new session or a failure. The terminal chooses the wording. Another client
should be able to request the same operation without creating a RecapCommand.

## Inventory and recommendations

The eight current packages contain 42 production files and 18 Java test
files including the harness. Counts below are source files, not nested types.
Keep one Gradle project. Group by the behavior that must change together.

| Package | Main / test | Recommendation |
|---|---:|---|
| Application root | 1 / 0 | Keep the entry point. Application.createSampleWorkflow and RecapCli.runSamples both wire the Markdown repository to the workflow. Share that recipe at the sample boundary while preserving both public entry points and one sample root. |
| cli | 28 / 11 | Keep terminal input, output and dispatch. Extract study behavior as described below. |
| knowledge.search | 3 / 1 | Keep NoteSearch and its matches. NoteReference and NoteAccessFailure also cover direct reads. Revisit a broader knowledge package during an intentional public API migration. |
| recap | 5 / 1 | Keep the workflow, reader contracts, authored question data and recommendation policy together. StudyReader supplies note data independently of a running session. |
| revision | 1 / 1 | Keep GuidedRevision as the state machine for one exercise. It depends on recap for the question and execution mode. Moving the question here alone would create a cycle. |
| storage.markdown | 2 / 2 | Keep the Markdown adapter and its private parsing rules together. |
| storage.study | 1 / 1 | Keep StudyFileStore responsible for local file operations. The application decides what is safe to restore. The storage callback currently propagates NoteAccessFailure, so this is an application adapter rather than a general file library. |
| text | 1 / 1 | Keep LineEndings shared by Markdown and terminal rendering. Avoid a miscellaneous utility package. |

## Proposed sibling package study

The following grouping identifies responsibilities, not a mechanical
file move or a requirement to preserve every existing type.

| Responsibility | Current types |
|---|---|
| Live state, history and drafts | ExplorationSession, ExplorationSessions, RecapNavigation |
| Lookup snapshots and exercise positions | RecapView, StudyFrame |
| Save and recovery | StudyCheckpoints, CheckpointRestorer, SavedStudy, StudyCheckpointSerializer, CheckpointDigests |
| Permission-aware lookup | RecapCliSource, renamed to StudySource if moved |

The checkpoint payload describes the study model, including the order of
the return path. Keep it beside the model for now. Moving its serializer
alone into storage.study requires that package to see internal study types
while study already needs file storage. An independent format adapter may
be worth extracting if there is another persistence consumer.

Keep these CLI roles together with package access.

- Startup and loop — RecapCli, RecapOptions, RecapCommandLoop.
- Input and command grammar — RecapInput, RecapCommand, RecapCommandParser,
  RecapCommandSyntax and the label rendering part of NumberedChoices.
- Command translation — ExplorationCommands and RevisionCommands. Move rules
  for refresh eligibility, updating history and returning when an exercise
  finishes behind study operations. Keep mapping commands to those operations
  and rendering their results here.
- Presentation — RecapOutput, RecapCliMessages, RecapResultFormatter,
  RecapSessionFormatter, RevisionFormatter, RevisionNotice, CheckpointNotice.

## Why a direct move fails

Compiled Java 25 dependencies were inspected using `jdeps -verbose:class
-filter:none build/classes/java/main` after the branch build. Grouping
nested classes under their enclosing type showed no package cycle.
RecapCli is the only public top-level CLI type. Modelling the eleven moves
above without edits produces three references back to cli.

1. StudyCheckpoints.recover accepts RecapCommand.Recover. Replace this
   dependency with a study recovery operation taking a save name, session
   number and recovery choice. Preserve exact, fresh and outer behavior.
2. StudyCheckpoints.selectSavedSession and ExplorationSessions.switchTo both
   use NumberedChoices.contains. Keep one range check for live and saved
   session numbers. Keep ASCII labels and signed note selection in cli.
   Do not make a presentation helper public to share a range check.

There are also output dependencies invisible to a package graph.
StudyCheckpoints.inspect produces English descriptions, and session status
uses enum names. Return typed results and map them to text in the terminal.
Keep checkpoint wire labels independent of presentation.

The reverse direction references seven top-level types — ExplorationSession,
ExplorationSessions, RecapNavigation, RecapView, StudyFrame, RecapCliSource
and StudyCheckpoints. Java subpackages have no special access to a parent.
A folder split would require exposing types and members or changing callers.
In particular StudyFrame.Revision gives access to a mutable GuidedRevision.
Keep the live exercise private and return just the visible prompt, response
and revealed guidance to presentation code.

## Implementation sequence if approved

1. Start with recovery. Remove command and display dependencies in place.
   Exercise the same recovery from a direct Java test and the CLI. Preserve
   refusal to replace live work and rechecks before exposing saved data.
2. Move session transitions behind a small application API. Let clients
   request actions and read immutable results. Keep mutable paths, checkpoint
   payloads, digests and the serializer package-private.
3. Move the cohesive group together into study. Verify that no study class
   imports cli, then keep cli dependent on study in one direction. Keep
   sample wiring separate from reusable decisions. Delay subpackages until
   their interfaces can remain narrow.
4. Mirror package ownership in tests. Move ExplorationSessionsTest,
   RecapNavigationTest and StudyCheckpointSerializerTest. Split direct
   state and byte checks from StudyCheckpointTest while retaining transcript
   and command tests in cli. Preserve access-denial tests, both checkpoint
   versions, CRLF behavior and public entry points. Recheck the compiled
   graph and public surface after the move.

No new Java test run for this review. [Naming verification](2026-12-19-naming.md)
records the tested baseline. Package implementation and publication are pending approval.

## Constant ownership

**Proposed on b7f8636.** Locate a constant by asking who would change the
rule and which callers must change together. Start with private static
final fields. Use package access for an actual shared vocabulary within
one package. Use a public member only for a supported external contract.
Interface fields are implicitly public, static and final. An interface
created only to share fields would unnecessarily publish internal choices.
A final reference alone does not make a mutable value immutable.

### Changes to consider with the package split

| Observation | Proposed owner and use |
|---|---|
| RecapCli.runSamples chooses .pdp-study and RecapCliMessages repeats it in help and a cleanup warning | Resolve the default once in sample startup wiring. Give the presenter the matching display location. Keep the default out of the reusable study API and file store. |
| StudyFileStore validates a name with a 1–48 character regex. RecapCliMessages repeats the limit and describes letters without specifying ASCII. | Keep the rule with storage. Build the pattern from a private named limit and use a read-only accessor for help if that limit must be displayed. Keep English wording in cli. Verify 48, 49, non-ASCII and the displayed guidance. |
| RecapOutput.showSessionClosure repeats the literal confirm | Use RecapCommandSyntax.CONFIRM like the parser and delete preview. The syntax class owns tokens and reference rendering. Keep startup flags on RecapOptions. Only the parser consumes the two command maps, so keep the maps private behind lookup methods or private to the parser. |
| StudyCheckpoints.Entry.reviewDue compares days to 30 | Name the threshold RETENTION_REVIEW_AFTER_DAYS beside that decision. It triggers a reminder, never deletion. Test days 29 and 30. Externalize only if the policy becomes configurable. |
| Serializer repeats OPEN, COMPLETED, ABANDONED and visit labels in both directions | Use private wire label constants shared by the read and write switches. Keep them independent of enum names, translated messages and frozen test fixtures. Header and item limits stay with serialization. Share MAX_PAYLOAD_BYTES only with the owner that budgets the full file. |
| GuidedRevision's diagnostic spells out three separately from its limit | Derive numerical guidance from the exercise limit, or use a diagnostic independent of the count. MAX_QUESTIONS is already public. Reducing access would be an API change even though production use is local. |

### Preserve these distinctions

- Three numbered Markdown headings and an exercise of up to three questions
  are separate rules. A longer exercise need not change Markdown parsing.
- CHECKSUM_BYTES describes the outer file. VIEW_VERSION_BYTES describes
  each retained snapshot. Both are 32 today. Preserve the meaning of each
  field and verify their widths against the digest implementation. Avoid
  a generic shared number. Keep the algorithm choice in CheckpointDigests.
- Markdown and save extensions, private permission patterns and file-size
  enforcement belong in their respective adapters. A payload limit excludes
  the outer checksum. Sample paths and exit codes are launch decisions.
- Keep typed line endings with LineEndings, mode availability with the
  workflow or exercise that supports the mode, and serialVersionUID with
  its exception. Avoid collecting these in a global utility.
- Use independent test expectations for durable headers, command spellings
  and boundary values. Using the production constant for both sides could
  hide an accidental contract change.

The constants section of docs/java-conventions.md still uses the former
MARKDOWN_SUFFIX name. Update it to MARKDOWN_FILE_EXTENSION in the next
implementation pass. No Java edits, test run or publication in this review.

## Implementation on PR #29

The package and constant recommendations above are approved for this
branch. Both main branches and the PR head still match the review.
First separate checkpoint requests, numeric range checks and inspection
results from terminal syntax. Exercise the Java recovery API directly.
Keep existing CLI paths under test as the implementation moves.

196 passed including direct Java recovery. Next give each persisted label a
single private owner, distinguish the checksum and view digest lengths,
and pin the retention boundary with tests.

198 passed with explicit labels, digest length and day 29/30 checks.
Next share sample workflow construction at the sample boundary, keep the
default save location there and share validation limits with help. Keep
command lookup tables private and render confirmation via the grammar.

199 passed including 48 and 49 character names and non-ASCII rejection.
The pause error now spells out ASCII. Next extract session refresh and
revision transitions in place. Return immutable views so a client can show
a question without obtaining the mutable exercise. Keep CLI labels local.

199 passed after moving refresh eligibility and history updates to
ExplorationSession. Next make revision actions callable without command
objects and return a snapshot of visible question fields. Keep the
exercise and navigation path internal.

199 passed after separating revision actions from terminal display. Next
return typed closure outcomes and expose a history entry as a value,
without exposing the path or its mutation methods. Add a direct test
that an earlier question snapshot stays unrevealed after answering.

200 passed including immutable question snapshots and returning to
the original note. Next move state and persistence into study. Keep
navigation, serializer, restorer and saved structures package-private.
Split byte-level tests from CLI recovery transcripts.

All 200 passed after the package move. Access modifier edits were
checked before compiling. Next remove incidental import changes, fix
links to moved sources and verify the compiled dependency direction.

The clean rebuild found a split StudyFrame identifier in Visit after
formatting changed during the move. Correct the token and trailing space,
retain the surrounding layout, and rebuild from scratch.

Clean build passed all 200 tests. Compiled graph has 17 CLI and 14
study types at file level, no package cycle and no study dependency on
cli. Next guard direct access to the newly public study source. Existing
callers checked before preparing, but a Java caller could omit the check.
Move that check into the read operation and test denied direct reads.
Keep cached commands and post-read checks guarded.

201 tests passed. StudySource encapsulates the workflow and checks
permission before and after each read. The loop guards commands that
can show cached state. The direct denial test fails on any reader call.
Next compare command transcripts and v1/v2 payloads with the branch
baseline, verify the API surface and update documentation.

The first compatibility comparison retained previous public signatures,
v1/v2 bytes and both restore transcripts. The public recovery method still
used fresh lookup as a catch-all. Use an exhaustive switch and a shared
final verification so adding a mode cannot silently reopen a note.

Final Java 25 clean build and simulated CRLF run each passed 201 tests
with none skipped. A compiled dependency check found no package cycles
and no study imports of cli. The mutually referring sealed view and frame
types are confined to study. Compared with f31dafd using javap and
separate JVMs. All existing public signatures remain available. Sample
v1/v2 transcripts and bytes matched and both applications restored each
other’s saves. The invalid-name diagnostic now specifies ASCII. The developer
guide now distinguishes study operations from terminal commands.
[PR #29](https://github.com/saharshpoddarorg/personal-digital-platform/pull/29)
includes these changes. See the [final architecture review](2026-12-19-validation.md#final-architecture-review) for the subsequent fixes and verification.
