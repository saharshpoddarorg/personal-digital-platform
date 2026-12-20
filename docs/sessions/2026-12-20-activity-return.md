# Activity return · 2026-12-20

Reconciled main through #32 and planning #22. Prior build passed 230 tests.
Keep the study and CLI separation. Verify cross-session revision return and
explicit draft omission without changing archive or learning policy.
Session selection now changes only on successful revision return. Outer recovery has an explicit draft omission path. Next test the original file and retained source guards.

A concurrent main update 6146bb5 removed runtime null checks. Reproduced
four failures after integration. Gradle does not enforce @NotNull at runtime.
Guard session closure before mutation, draft origin, selection, result and
request before mode dispatch. Keep the other constructor and comparison edits.

Both final Java 25 builds passed 234 tests, native and simulated CRLF.
Before the concurrent commit, seven isolated JVMs exercised the two closure
paths, direct return, stale draft omission, original save recovery and status
2 for both unavailable modes. New tests cover the command transitions.
No schema change. No archive added. Next compare whether a prior pause meets
the learner's needs and review a stale draft alongside an unchanged parent.

## Workflow engine

Before coding, verified #33 and planning #23 still open at the expected
heads and no newer main changes. Extract a shared typed dispatcher for
exploration lookups, revision and navigation. Verify independent Java
callers, exact return after restore, access denial and unavailable modes.
The Java engine now delegates typed requests to existing owners. Next route exploration through it and exercise the public API independently.
The existing 234 tests pass through the new dispatcher. Quick lookup
remains stateless. Next verify independent Java clients and access failures.

## Engine verification

238 tests passed with Java 25 in both the clean build and simulated CRLF run.
An independent Java caller restored the original comparison and visit list,
finished the exercise and returned to its note. Access denial blocked cached
navigation and response changes. Four separate JVMs verified nested return
and rejection of BOUNDED_AI and AGENT_LED with exit 2. Only NON_AI runs.
The checkpoint format and retention policy remain unchanged. The engine
covers lookup, revision, Back, new session, switch and direct resume.
Closure confirmation, refresh, drafts and persistence remain separate.
Next review these boundaries against a draft enhancement activity. Personal
closure comparison is still pending before any archive or retention change.

## Note enhancement • 2026-12-20

Before implementation, choose a reversible recap addition as the first enhancement. Reuse the one session draft so an explanation can become a proposal without copying text. Opening a preview adds a return point. Editing changes the shared draft, so every return to that proposal shows the latest edit. Back and resume retain it. Discard removes its return points and keeps visit history. Separate sessions can hold independent proposals.

Compare against the pinned recap. A preview grants no write permission. Applying changes later requires a fresh version check and explicit approval of the exact change. Defer multiple proposals per session, automatic suggestions and provider calls. Both AI modes must reject unsupported work before access. Verify nested return, changed sources, old saves and a restart with edits before review.

The first build exercised switching, discard and changed-source rejection. The previous unknown-header test reserved v3. Move its unsupported example to v4 and add a v3 guard against a preview with no draft. Explicit outer recovery without a draft drops dependent previews only after locating the enclosing question.

### Verified preview trial

Use `StudyActivity.Enhance` with an addition to start on a note or revision, or empty to reopen the session draft. `EditEnhancement` requires preview focus. The immutable view exposes the original recap and proposed addition separately. The CLI renders both, including a missing recap. A comparison is against the captured version. Use /recap then /refresh to check for drift. Exact restore still rejects a changed source.

Version 3 adds a preview marker pointing to the session draft and a title-only enhancement visit with the note request. The visit survives discard. Older layouts remain in use for histories without enhancement. No new retention policy. Exact return requires a successful pause and unchanged verified sources. Unsaved input and abandoned sessions are outside that guarantee.

Java 25 clean build and simulated CRLF each passed 244 tests. Separate packaged processes verified a question 2 answer across edit, pause, restore, resume and reopen. BOUNDED_AI and AGENT_LED each exited 2 without executing. Next review whether to surface a live difference directly beside the pinned comparison. Any future write needs a separately approved exact version and conflict handling.

## Review and approval trial · 2026-12-20

Implementation #33 at 8539a45 and planning #23 at 385b473 still match the local branches. Main remains 6146bb5 and a160035. No concurrent edits seen. Earlier stash left intact.

Apply only after the user reviews the displayed addition and explicitly approves that version. A second explicit action publishes a private Markdown copy. Overwriting a sample would invalidate other sessions and earlier snapshots. A copy preserves them and avoids conflating approval with a Git operation. Keep whole-note change detection through publication, including source sections outside the recap. Refuse stale versions and existing output names. Editing returns to a draft. Rejection retains text for amendment. Resume must restore the decision without replaying a write. Provider suggestions cannot bypass the same checks. Defer in-place writes, automated merging and a complete decision journal.

Decision state now belongs to the session draft. The v4 reader carries status, review ID and content version even while another activity is focused. Reuse earlier formats when no decisions remain. Next verify the Markdown copy adapter and CLI.

The first compile identified missing handling of the new transition in the CLI switch. Added the decision handler and explicit ID prompts. Approval alone has no file effect.

The CLI transition handler restored the green 244-test baseline. Sample publication uses the existing private no-overwrite store. Bind approval to a digest of source path, full original bytes and generated bytes. Parse the result and verify that only the displayed recap addition changed. Next test interrupted approval, stale IDs, source drift, denied access and no-clobber behavior.

249 tests passed after adding restart, rejection, stale version, missing recap, no-overwrite and malformed input cases. Added a mixed-session check, fixed stable decision identifiers in v4 and reused the CLI save directory label. Next verify both line-ending configurations and packaged runs.

### Trial verification

250 tests passed on Java 25 with normal and simulated CRLF separators. Six isolated JVM invocations exercised review, restore, approve, switch, restore, apply, resume question two, restore the applied state and reject both unavailable modes. Verified the exact copy bytes, 0600 permissions and unchanged original. No real user note or vault was used.

Try rejection then edit. The earlier ID cannot authorize that edit. A previous save is an independent snapshot and can still contain its original decision. No global revocation ledger exists. Copies outlive saves and require separate deletion. Revisit conflict handling, feedback history and copy management before wider use.

## Parser refactor · 2026-12-20

Extracted exploration dispatch from the public parser entry point. Split
checkpoint parsing into save-management and recovery helpers. Added an
explicit check that `/complete` and `/abandon` reject unexpected arguments.
Public access modifiers and typed command contracts remain unchanged.

Split exploration parsing into lifecycle and revision helpers. Lifecycle
parsing owns pause, restore, Done, switch and both resume routes. Revision
parsing owns enhancement, edit, answer, revision actions and fixed exploration
actions. Consolidated optional string parsing and added malformed review and
resume tests.

Extracted review-command construction into a focused parser helper and moved
the `/resume` session route under revision parsing. Added valid review
construction coverage so decision and ID mapping remain visible.

Removed the low-value `argumentCount` helper. Command shapes now use direct
`parts.length` checks so the command token and its argument count remain
explicit. Behavior and public contracts remain unchanged.

Centralized unsigned ASCII session-number recognition and integer conversion
for switch/resume and checkpoint recovery. Recovery syntax still reports
`INVALID_CHECKPOINT` for malformed digit tokens, while numeric overflow remains
`INVALID_SESSION`; parser tests protect both outcomes.

## Parser CPD refactor · 2026-12-20

Centralized repeated exploration command argument validation in
`RecapCommandParser`: close-session confirmation, optional text, required text
and fixed zero-argument commands now call focused helpers. The typed command
variants and invalid input problems remain unchanged. Added parser cases for
pause/restore optional text, edit/answer missing text and fixed revision
arguments. The full Gradle suite passes after the refactor. Planning requirements
and decisions were unchanged; no commit or merge was requested.

## Markdown enhancement class refactor · 2026-12-20

Reviewed `MarkdownEnhancements.prepare` for copied-note responsibilities.
Extracted note reading, UTF-8 decoding, captured-draft validation and
enhanced-content construction as focused private methods. Kept approval,
version conflict and no-overwrite behavior in the existing publish flow.
The baseline and post-change Gradle suites cover source drift, exact copy
bytes, missing recaps and CRLF output. No planning requirement or decision
changed.

## CLI action lookup review · 2026-12-20

The user asked whether `RecapCommandSyntax.REVISION_ACTIONS` and `ACTIONS`
belong in another type or should be folded into `RecapCommand`'s enums.
The first review proposed, but did not adopt, keeping both maps in
`RecapCommandSyntax`. The user then authorized the focused refactor and asked
that slash-prefix spelling be made consistent.

The first follow-up placed both lookups in `RecapCommandSyntax`; that placement
is superseded by the user's further direction to make the token-to-enum
relationship explicit.

**Accepted for this increment:** keep the full command spellings in
`RecapCommandSyntax`, including one `COMMAND_PREFIX` used to construct every
slash command token, but move each token-to-action lookup into its corresponding
enum as `BY_COMMAND_TOKEN` plus `fromCommandToken`. The enum owns the mapping to
its typed values; the syntax class owns the literal vocabulary. The
`ExplorationAction` lookup includes only actions reached directly by a command
token; argument-derived outcomes such as enabling suggestions and confirming a
restart are not command tokens. Keep `ref:`, `on`, `off`, `confirm` and
`without-draft` distinct.

This co-locates each relation without adding a forwarding class or placing
optional token fields on derived enum values. Preserve complete compile-time
command constants for parser switch labels. Revisit a richer command-spec type
only if another parser or help generator needs shared token and argument
metadata. No behavior change is intended; preserve all pre-existing
uncommitted parser work.

The full Gradle test suite passed with Java 25 after moving the lookups into
their enums.

## MarkdownNote class review · 2026-12-20

The user asked for any warranted in-class refactoring, including CPD, and
specifically asked how to handle the regex-related variable. The current
`withAddition` compiles the same line-break regex on every invocation, validates
the new text, selects a line separator, finds an insertion point and splices
the copy. Keep the class as the Markdown convention owner; a new class would
only relocate these cohesive rules. Extract focused helpers for validation,
separator selection and insertion-offset calculation. Keep the immutable
`Pattern` as a private static constant and create a stateful `Matcher` locally
for each call. There is no CPD configuration or duplicated implementation to
address. Add focused tests for CRLF preservation, recap insertion and the
no-existing-line-ending fallback. Planning requirements and architecture
decisions are unchanged.

The class now uses one static final `Pattern` and a per-call `Matcher`.
`withAddition` delegates validation, separator selection and insertion-offset
calculation to private helpers. The existing section-joining helper is static
because it does not use record state. Focused CRLF, missing-section and LF
fallback tests pass; the full Gradle suite and IntelliJ inspections pass.
No CPD-specific rule or duplicated implementation was found.

## MarkdownNoteRepository class review · 2026-12-20

The repository review kept the existing public search and study contracts and
consolidated top-level Markdown listing and regular-file filtering in one
private helper. Search and reference lookup both use that same entry set;
stateless filesystem and reference helpers remain static. The refactor changes
no reference, suffix or access-denial behavior.

Validation: the focused `MarkdownNoteRepositoryTest` and the full Java 25
Gradle test suite pass after the refactor. No commit or merge was requested.
The follow-up repository review extracted the filename suffix check into
`isMarkdownNote(Path)` so `.md` filtering is named separately from stream
sorting and directory listing.

## StudyFileStore class review · 2026-12-20

The store review keeps private save and copy behavior in one class. Extract
the temporary-file prefix and extension with the private save constants.
Make candidate listing use the same regular-file, ownership and POSIX
permission checks as direct reads, so a symlink or incorrectly formed entry
does not appear as a recoverable save. Keep the no-clobber publication and
cleanup-warning behavior unchanged, and make the stateless content writer
static. Add a focused candidate-filter test and rerun the storage tests and
full Java 25 suite.

The focused `StudyFileStoreTest` and the full Java 25 Gradle test suite pass
after the refactor. The candidate test confirms that permission changes and
symlink entries are excluded. No planning requirement or decision changed.

## EnhancementReview class review · 2026-12-20

The user asked for an in-class refactoring of review identity validation,
including magic values, regexes and null contracts. Keep `Status`, ID
generation and validation together because they define one review value.

Use private static `Pattern` constants for the lowercase hexadecimal ID and
source-version formats. Name their lengths and reuse the ID length when
truncating a UUID. Initial reasoning (superseded below) was to omit null guards because `@NotNull` annotations
and the regex validation define the constructor contract. Rebuild status
through `withStatus` without changing the public record contract.

Add focused tests for malformed identities and the reviewed factory state.
Planning requirements and decision policy are unchanged.

## StudyWorkflowEngine class review · 2026-12-20

The typed dispatcher already keeps mode/access checks at the request boundary
and delegates revision and navigation state to their owners. Keep that
coordination in the engine; extracting another class or wrapping one-line
delegations would add indirection without another caller. The enhancement
review and edit branches each have a separate focus guard and state transition,
so move those operations to named private handlers while leaving request
dispatch, lookup, revision and navigation behavior unchanged. This is an
in-class clarity refactor only; no planning decision or public contract changes.

Implementation: `execute` now delegates review and edit requests to these
private handlers. The existing focus checks, workflow call and draft update are
preserved. The focused `StudyWorkflowEngineTest` passes. Next run the full
Gradle suite reported 271 tests with two failures in
`ExplorationSessionsTest` (`missingClosureOutcomeCannotDiscardLiveWork` and
`rejectsADraftWithNoOrigin`). These are outside the edited class; inspect their
failure details and current local changes before concluding whether they are
pre-existing. The assertions expect runtime null rejection, while concurrent
local edits removed the corresponding guard in `closeActiveSession` and the
draft value has only static `@NotNull` annotations. These failures are
independent of this dispatcher refactor and are left unchanged. The focused
`StudyWorkflowEngineTest` and enhancement integration `StudyCheckpointTest`
both pass; the target and session-record diff passes `git diff --check`.
The final diff confirms only the two enhancement handlers were extracted by
this increment. `RESUME.md` and `docs/work/current.md` now link this review and
record the full-suite failures. No planning decision changed. Next resolve
the unrelated local null-contract test failures before continuing the broader
copy/return review.

## StudyWorkflowEngine SRP follow-up · 2026-12-20

The user requested another in-class review focused on method responsibilities.
After the enhancement extraction, `execute` still maps lookup outcomes and
records visits, interprets revision actions (including returning from an
enhancement), and maps session switch/resume results. Extract those cohesive
workflows into named private methods; make revision-result projection name its
role and use the active session passed to the workflow. Keep mode/access
preconditions and request dispatch in `execute`, and leave simple Back/New
Session operations inline. Keeping all multi-step cases inline obscures their
separate policies; extracting every one-line case or adding a dispatcher class
would add indirection without a second caller. No behavior, public contract or
planning decision is intended to change. The previously recorded full-suite
failures in `ExplorationSessionsTest` remain outside this increment.

Implementation: `execute` now delegates lookup interpretation, revision-action
handling, session switching and revision resumption to named helpers. Revision
result projection is named `revisionTransition` and receives the active
session directly. Back and New Session remain inline because each is a direct
state operation. The first compile failed because `StudyActivity.Lookup` carries
a `RecapRequest`, not a `Lookup`, and the handler signature caused downstream
sealed-switch type errors. The handler now accepts the activity and extracts
its request. The focused engine and checkpoint/enhancement tests pass, as do
line-length and whitespace checks. The full suite again reports 271 tests with
the same two `ExplorationSessionsTest` failures and no additional regressions.
Corrected the nested resume-switch indentation found in final review; focused
tests and whitespace/line-length checks pass afterward. `RESUME.md` and
`docs/work/current.md` now record the extraction and the full-suite status.
Next resolve the local null-contract test failures before continuing the
broader copy/return review.

## Local refactoring review

Starting from merged #33 (`28ac698`) on `refactor/recap-study-review`,
the user requested cohesive local commits and a behavior-preservation review.
Keep the supplied Java changes intact apart from trailing whitespace. Isolate
the removed runtime guards so a reviewer can compare closing a session with
a null outcome before and after the change. No publication or fixes requested.

Java 25 offline Gradle verification passed 250 tests on main. The initial
commit order exposed a compile dependency on the Markdown suffix in the CLI.
Moving the repository change before the formatter fixed the intermediate
builds without changing the final tree. The parser, repository and CLI steps
passed 265 tests each, Markdown insertion 268, private candidate checks 269,
and review, navigation, workflow and checkpoint steps 271 each through
`97681b1`. The isolated guard removal `ea9af05` and final working tree both
failed two of 271 tests in ExplorationSessionsTest (lines 63 and 73).

Recommendations pending authorization, in priority order:

1. Restore the four runtime checks. A standalone Java probe confirmed that
   closing with null replaces the active session and breaks outcomes() with
   a NullPointerException. A null draft origin is accepted and a valid ID
   and version allow null review status. Test null review and status too.
2. Keep mutable navigation and EnhancementWorkflow.decide internal. Direct
   callers can bypass the engine's focus guard. Review widened CLI access
   and avoid exposing the repository suffix across packages for display.
3. Check the requested reference before reading attributes. Eager filtering
   now lets a failure reading an unrelated entry block a valid lookup.
   Review the separate save candidate behavior change in `7f0dc93` independently.
   StudyCheckpoints.list already checked readability before showing entries.

No planning policy changed. Personal closure, archive and copy/return review
remain deferred. Local commits only. The planning handoff's draft labels
predate the verified merges.

## Parser test cleanup

2026-12-20 · Local follow-up to `f190e79`. The user requested removal of
redundant tests. Quick lookup bypasses exploration dispatch, so use examples
of bare commands, text, session numbers and an unexpected argument instead
of repeating the same assertion for every spelling. Combine identical invalid
session assertions while retaining the distinct malformed inputs. Keep both
failing session tests because they protect separate runtime invariants.

Consolidated three quick-lookup methods and the separate /back example,
merged the /switch and /resume error tables, and reduced the end-to-end
revision examples to /revise, /answer with text and /resume. This removes
ten runs and trades exhaustive token examples for representative coverage.
Both focused CLI classes passed on Java 25. The full offline suite passed
259 of 261, with only the two previously recorded ExplorationSessionsTest
failures. No production changes. Next review the runtime guard restoration.

## Responsibility review

2026-12-20 · Local over f190e79. The user selected reference lookup,
save candidate discovery and the CLI filename dependency. The earlier
null and visibility recommendations are declined. Preserve the two
known failing tests and prior test cleanup. No new publication authority.

An absent reference must stay absent even when another entry cannot be
inspected. Match listed names before checking attributes. Discover save
names without reading them and keep privacy checks on read and deletion.
Use a file type enum for suffix matching and construction so storage and
display agree without importing the repository into presentation.

Storage verification passed all 97 selected cases after adding the checked
exception declaration to the new missing-reference assertion. Next split
checkpoint grammar and input problems from parser dispatch. Keep typed
command variants with their sealed parent. Separate numeric syntax from
range conversion so invalid checkpoint tokens and overflow keep distinct errors.

All 169 CLI tests passed after extracting CheckpointCommandParser,
CommandNumber, InputProblem and InvalidInput. Next group preview navigation
in EnhancementHandler. It needs the current session on every request,
while EnhancementWorkflow owns decision and publication policy. Leave
single-operation lookups and revision routing as methods. Keep Markdown
section boundaries with the note and move byte-preserving insertion into
a per-operation helper with the original text.

A partial Markdown method edit failed compilation. Corrected it and kept
the section predicate and end-line calculation on MarkdownNote. All 102
selected workflow, enhancement, Markdown, revision and checkpoint tests
passed. Next extract the reader and bounded buffer. The format package
must have no dependencies on live study state. Moving the whole reader
there would introduce a cycle, as discussed in the earlier package review.

The checkpoint split passed all 76 selected tests, including frozen v1
and v2 payloads. Next exercise header selection for an inactive session
with an enhancement (v3) and then a review (v4), and check package edges.

Final Java 25 verification passed 260 of 262 with no new failures.
The new inactive-session test checked exact v3 and v4 headers and review
round trips. The only failures remain missingClosureOutcomeCannotDiscardLiveWork
and rejectsADraftWithNoOrigin in ExplorationSessionsTest. Those expectations
are unchanged per scope. Java dependency inspection showed study.checkpoint
depends only on java.io and java.lang. FileType has no repository dependency.

The original four extractions were methods. The new class boundaries group
checkpoint commands, enhancement previews, recap insertion and per-payload
decoding. InputProblem, InvalidInput and CheckpointBuffer are top-level.
Keep the sealed command variants nested and avoid a separate class for
every dispatch branch. The former branch-only repository suffix constant
is replaced by FileType. No change to private planning policy, permissions,
or the wire format. All follow-up edits are uncommitted on the review branch.
Next review the local diff before seeking commit authorization.

## Session validation and explicit access

2026-12-20 · Local over f190e79. The user requested deletion only for
redundant failures and fixes otherwise, superseding the earlier deferral
for these two cases. Only missingClosureOutcomeCannotDiscardLiveWork checks
that a missing outcome leaves the active session intact. Only
rejectsADraftWithNoOrigin checks the draft's source at construction.
Blank text and invalid session numbers cover different inputs. Retain
both tests and validate before mutation or construction. The Gradle build
does not enforce @NotNull at runtime. Leave unrelated contracts alone.

For newly extracted production types the user wants explicit private
access for owner-only code and public access for cross-class callers,
including callers in the same package. Check the compiled declarations.

Restored checks for outcome before map insertion and original in the
canonical draft constructor. All 10 ExplorationSessionsTest cases passed
on Java 25. Next apply explicit access to the 11 new production types
and new members called by those types. Leave existing JUnit conventions
unchanged. Use a final class for insertion so its original text stays
private instead of gaining a public record accessor.

Java 25 reran all 262 tests with zero failures, errors or skips.
Compiled access inspection with javap -private confirmed all 11 new
production types use only public or private declarations. Also made the
new Markdown and session collaborators public. The public checkpoint
command parser snapshots its input array to keep later edits by a caller
from changing the command. Updated the Java conventions. No planning
or wire format changes. Changes remain unstaged and untracked on
refactor/recap-study-review. Next review the local diff before committing.

## Checkpoint writer proposal

2026-12-20 · Discussion only. A separate study.CheckpointWriter could own
layout selection and encoding with one bounded output stream per save.
Five helpers currently take that stream. An inactive reviewed draft still
requires v4 for the whole payload. Keep this choice with the writer, the
header definitions in CheckpointLayout and the read checks in CheckpointReader.
Keeping the existing methods saves a class but mixes the entry point with
wire encoding. A thin StudyCheckpointSerializer would retain the sample
root and the existing API used for save followed by verification.
Inspected the current code and v1–v4 tests. No implementation authorized
by this question. If accepted, verify frozen bytes, layout selection,
payload limits and independent consecutive saves with one serializer.

## Checkpoint writer extraction

2026-12-20 · Accepted by the user for local implementation and full
verification on refactor/recap-study-review over f190e79. Keep the sample
root on the reusable serializer. Create a fresh writer per payload, as
with the reader. A failed oversized save must leave the next save clean.
A shared output stream would risk appending old bytes. Keep file checksums
and publication in StudyCheckpoints and the persisted tags unchanged.

Before the move, all 19 serializer cases passed including the extended
size-limit test that immediately saves and reads a corrected session.
Next compare after moving the write methods.

After extraction, all 20 serializer cases passed. The extra case covers
the public writer's single-use guard against appending another payload.
Next separate draft and review encoding to mirror the reader and run
the full suite.

The first full run passed 261 of 263. All 20 serializer tests passed,
but both session validation failures recurred. The current session sources
had different imports and lacked both guards from the previous green run.
Reapply only the previously requested outcome and draft-origin checks
while retaining the local import and type qualification edits.

Final offline Java 25 Gradle test rerun passed 263 of 263 with no skips.
The serializer delegates to a new CheckpointWriter or CheckpointReader per
call. Frozen v1 and v2 bytes, v3 and v4 layout selection, size limits and
retry after a failed save passed. javap confirmed only the constructor and
write method are public on the writer. Live sessions must stay unchanged
during encoding. No publication, policy or format change. Review the local
diff including the new untracked writer before committing.

## Committed refactoring review

2026-12-20 · The user authorized cohesive local commits and review.
Implementation main remains 28ac698 and planning main 7388853. Both
latest PRs target main and are merged, with no open PRs. The planning
checkout and separate guided worktree were clean and unchanged.

On refactor/recap-study-review after f190e79, a0c813c and 699c565 restore
validation and isolate import cleanup. 1fd8afc and f593fad consolidate CLI
tests and extract parsing. 7c1035d and 3a2ba07 restore lookup and listing
behavior. 87ceb67 and c67921a separate filename and insertion rules.
8e7daa6 handles preview routing. 00ccc33 splits reading and writing and
moves the payload limit to CheckpointBuffer. 167902f updates the guides.
All 31 pending source and test files matched the pre-commit contents.

Verified every code commit in an independent Git archive using Java 25
and offline Gradle test --rerun-tasks. The first two passed 271 tests,
the next seven passed 261 and the final code tree passed 263, with no
skips. No regression observed through the normal serializer and CLI.

Follow-up proposals from direct Java probes, pending authorization:

1. CheckpointWriter selects a layout in its constructor but reads mutable
   session contents later. Adding an enhancement between construction
   and writing violated the documented stability requirement and produced
   an unreadable payload. Immediate serialization worked. Consider moving
   layout selection and session capture into write, or snapshot all fields.
2. CheckpointCommandParser.parse indexed an empty token array and threw
   ArrayIndexOutOfBoundsException. Return INVALID_CHECKPOINT instead.
   CommandNumber.SESSION.parse accepted +1, -1 and Arabic-Indic 1 while
   matches rejected them. Enforce the grammar during parsing while keeping
   checkpoint syntax and overflow errors distinct. Current callers precheck.
3. CommandNumber, FileType and CheckpointLayout constructors are implicitly
   private in the supplied sources. Spell out private to match the convention.

This review supersedes earlier uncommitted state notes. No follow-up code
edits, pushes, PRs or merges were authorized by this review. Personal
closure and archive evaluation remain deferred.

## Refactoring test review

2026-12-20 · Test-only follow-up over d498d5d. The user requested test
review and updates. Compare the extracted writer and reader independently
against v3 and v4 bytes from the merged 28ac698 serializer. Header checks
and a round trip alone could miss a coordinated format change. Generated
the two fixtures in an isolated archive with an inactive preview and then
a fixed approval. Check layout downgrade, trailing bytes and CLI recovery
boundaries. Keep proposed changes to direct helper contracts separate.

All 21 serializer tests passed on Java 25, including exact v3 and v4
payloads, returning to v3 after clearing approval, and trailing data
rejection. Next exercise syntax and integer boundaries through CLI parsing.

All 35 parser tests passed, including missing and signed recovery arguments,
the largest valid integer and its successor, and numeric topic versus choice
handling. Next run the entire suite from source.

Full Java 25 offline Gradle rerun passed all 269 tests, zero skipped.
No production edits. The direct writer stability precondition, raw parser
edge cases and explicit enum constructor style remain review proposals.
No assertions were added to endorse incidental exceptions or enforce an
undecided contract. Tests and checkpoint edits remain local and unstaged.

## Publication handoff

2026-12-20 · The user authorized documentation and PR publication after
a green suite. The Java 25 offline rerun passed 269 tests with no skips.
The CLI boundaries are in caa8969 and the exact checkpoint fixtures in
1f6e45a. That is the tested source boundary. Separate edits to RecapWorkflow
and GuidedRevisionTest appeared during handoff and are excluded.
The review branch is based on implementation #33 at 28ac698. Planning
#23 merged at 7388853. Both default branches remain unchanged. No merge
authorized. The dated development notes above describe intermediate
snapshots. The [committed review](#committed-refactoring-review) records
the direct helper limitations and the [test review](#refactoring-test-review)
records the compatibility checks. The next action is PR review.

## Required input follow-up

2026-12-20 · The branch push to cf4a124 completed before interruption.
No open PR existed on either repository at recovery. The user requested
cohesive commits for the newer null-check removals and revised tests, then
publication after verification. The edited baseline failed six of 269 cases.
NoteReference and RevisionQuestion expected IllegalArgumentException for
null text. Validate null and blank text together in TextChecks so the
exception type is independent of a String dereference. Keep original
whitespace for valid values. Four other failures concern record fields,
a request before an unavailable-mode return, and closing a live session.

The provisional text guard passed focused tests but was superseded by
the user's explicit choice to rely on @NotNull alone and drop runtime null
tests. Remove the provisional guard, the two null text assertions and
the other null-only tests. Preserve blank input checks, question ownership,
unavailable mode isolation and closure behavior for declared outcomes.
The missing user.home test exercises an absent property and stays.

**Accepted for this branch.** The annotation is a caller obligation.
This supersedes the earlier runtime-guard decision. In particular, passing
null to closeActiveSession can replace live work before a later call to
outcomes fails. No guarantee is made for null inputs. The CLI supplies
declared outcome values. Blank text and unavailable modes remain tested.

The final focused run passed 34 tests. Independent Java 25 Gradle builds
passed 268 tests at 76e84e1 and 267 at 4ff0f4a and 1a0a668, with no skips.
Five null-only methods were removed. One question-ownership case and two
closure outcomes replace them. The revision spacing test remains. Two
isolated CLI runs at 1a0a668 restored the same reviewed draft ID and
created only the named save. The prior local edits are now accounted for.
[Implementation PR #34](https://github.com/saharshpoddarorg/personal-digital-platform/pull/34)
and [planning PR #24](https://github.com/saharshpoddarorg/personal-digital-platform-planning/pull/24)
are open against their respective `main` branches.
Verified the published heads at opening against the local commits
`2757bb0` and `89d6558`, respectively. The implementation includes the
local edits and tests through `1a0a668`. Subsequent changes cover documentation only.
Next review writer lifetime and parser inputs before deciding on follow-up work.

## Top-level Java types · 2026-12-20

The requested extraction supersedes the earlier preference for nesting.
For example, a note search returns a NoteMatch and can share it with a
recap result without importing a member of NoteSearch. Give ambiguous
types role names, keep sealed variants in the package of their interface
and declare permitted types explicitly. Java consumers must update imports
and recompile. Keeping aliases would duplicate the closed variants.
Preserve CLI text, wire tags and validation. JUnit @Nested groups rely
on their enclosing fixture. Keep those groups and extract ordinary helpers.

Starting at implementation #34 (1d298e6) and planning #24 (f2eb217),
both open against the unchanged main branches. Next migrate callers and
verify the complete build, including the checkpoint fixtures.

The first compile exposed a misplaced RecapWorkflow and missing imports
for same-package callers of moved types. Correct package mapping and rerun.

After correcting package mappings the offline Gradle build passed all
267 tests with no skips or errors. Next check extracted names in isolation
and verify imports, formatting and a CLI round trip.

The user clarified that names should stand alone after extraction.
Use AnswerQuestion for the activity and RecoverSessionCommand for a
single session, distinct from the RecoveryCommand family. Keep precise
names such as NoteMatch and RecapNote. Next rerun the suite and CLI.

The renamed types compiled and all 267 tests passed again without skips.
Next run pause and restore with a fresh home.

The two-JVM trial restored the same review ID and text from example.study.
All Java string literals matched the starting tree, including test fixtures.
The review found unused static imports on InterruptedLine. Removed them and
made visibility explicit on extracted interface methods. Next verify again.

The final build again passed all 267 tests. A trailing space on a shell
heredoc caused the smoke harness to fail after assertions. Rerun the harness
in a fresh temporary home.

The corrected smoke check passed in a fresh home. Only example.study
was created in the save directory. The build has 88 additional production
source files, one per extracted type. InterruptedLine also moved to its
own test file. Only the Drafts and Suggestions JUnit groups remain nested.
The CLI command, activity and transition families now distinguish
LookupCommand, LookupActivity and LookupTransition. The sealed frame
and view families share study.view because RecapView implements both.
The two formerly private Markdown helpers are public Java types under
storage.markdown. Their implementation role is unchanged.

Local only on top of #34 and #24. Next review the public names and obtain
publication authorization. No change to the deferred writer or parser review.

An external Java client compiled against the built JAR and ran the README
search and study examples. The client selected the first match and received
FocusTransition after resuming session 1. All changed Markdown links and
anchors resolved in both checkouts. No named production types remain nested.

## Package review · 2026-12-20

Both #34 and planning #24 have merged. Their main trees (44d5ebf and
35c25e4) match the previous review tips. The verified top-level extraction
is local only. No named production types remain nested.

The user requested a whole-project review by responsibility after extraction.
Trace a selected note from terminal grammar through a request to a view,
then save it and return in a new process. Keep numbering and slash syntax
at the terminal boundary. Reusable note identities and failures serve direct
reads as well as search. Sample wiring belongs in SampleStudy. Group the
state retained in an exploration separately from operations that navigate
it. Separate interpreting saved bytes from recovery against live notes.
Avoid generic utility packages and splitting a sealed family across packages.
Check the compiled dependency graph for cycles, run the full suite and
compare terminal behavior. External Java clients must recompile.

Package migration passed 267 tests without skips. JDK jdeps showed a
recap/result cycle in the previous build. The migrated graph is acyclic.
Next move the sample storage setup out of RecapCli. Resolve the optional
destination once per sample launch so both writers share one directory.
An invalid home must still allow reading. Keep the read-only workflow
factory independent of the save destination.

The SampleStudy constructor now binds the workflow, checkpoints and
optional copy destination. All 268 tests passed, including a new direct
Java test proving reads still work without a home while both writers
stay unavailable. Next compare packaged CLI runs and verify the final
graph and linked examples.

Compared packaged builds before and after the package changes. Six CLI
cases matched stdout, stderr and exit status, including invalid options,
a rejected mode, missing recovery and revision navigation. Each build
restored a reviewed draft saved by the other. A paused answer produced
identical bytes. Next rerun from a clean copy and validate public examples.

The isolated offline build used a fresh output directory and passed
268 tests with no failures, errors or skips. Its source tree matched the
workspace. An external client compiled against the JAR, selected a match,
started an exercise and received FocusTransition after returning to it.
Preserved the concurrent edit to TemporaryFileCleanup.delete, which is
implicitly public in an interface.

### Ownership and alternatives

- NoteReference and access failures serve direct reads as well as search.
  Keep them in knowledge. Matching and topic rules stay in knowledge.search.
  Recap note contracts carry authored questions. Moving RevisionQuestion
  into the exercise implementation would tie note reading to a running exercise.
- WorkflowEngine and ExecutionMode define the shared execution contract.
  Keeping ExecutionMode beside the dispatcher made recap.result depend
  back on recap. The shared contract and recap.note remove that cycle.
  Recommendation rules depend only on a note.
- Keep RecapInput with the conversation loop because it coordinates
  prompts and retries. Isolate parsing in cli.input and formatting in
  cli.output. NumberedChoices stays with command grammar because rendered
  ASCII numbers must round-trip through the parser. Moving all of
  ExplorationCommands into study would bring terminal confirmation and
  messages along. The study engine, sessions and checkpoints already own
  the operations a second client would need.
- Retained frames, views, visits, review identities and draft values form
  study.model. RecapView implements both sealed frame and view contracts,
  so splitting these hierarchies across packages is invalid in this
  unnamed module. Separate mutable navigation, source access, enhancement
  decisions and checkpoint restoration. The codec can read a payload
  without file access or any terminal dependency. Keep recovery in
  study.checkpoint because it needs the current source.
- The new boundaries expose setDraft and restoreOutcomes to collaborators
  in other packages. These low-level operations assume validated data.
  Clients restoring saves should use StudyCheckpoints. Keep existing
  direct writer and parser preconditions under review.

The compiled JAR has 28 application packages including the entry point.
JDK jdeps with -verbose:package -filter:package and a topological sort of
the internal edges found no cycles. No study code depends on cli or
sample. See the [package map](../../README.md#code-organization).

All 155 production and 24 test Java files matched their declared package
paths. Markdown checks passed for six implementation and seven planning
files. Local branches refactor/study-package-boundaries and
docs/study-package-boundaries are based on the merged mains. Changes
include untracked Java files and unstaged edits. Next review the public
API migration before committing and opening new PRs with authorization.

## Publishing the package review · 2026-12-20

The user requested a final review, cohesive commits, regression checks and
two PRs. The merged bases remain 44d5ebf and 35c25e4. No open PRs or
stashes were found. Include the latest interface edits. Verify each code
tree from a fresh archive before committing it. Compare the final JAR
directly with the current main build, including two-way restore.

Main, the extraction commit and the package migration each passed all
267 tests independently. The tree check initially compared empty folders
that Git omits. Checking every file by relative path and bytes confirmed
the archive matched. Next verify the sample wiring and its new regression test.

Java 25.0.5 and Gradle 9.9.4 passed offline build --rerun-tasks from
fresh Git archives for 44d5ebf, de7839a and 30d96ae (267 tests each)
and 7a747c1 (268 tests). No skips, errors or failures. Matched test
names after removing package prefixes. All original cases remain and
the missing-home sample test is new. Six CLI transcripts, stderr and
exit codes matched main. Each JAR restored a reviewed draft written by
the other. Answer checkpoint bytes matched. The Java caller example
returned FocusTransition. The final 28-package graph remains acyclic.

No blocking regression found. Java names changed and consumers must
recompile. The new public setDraft and restoreOutcomes are intended for
validated state. Preserve the deferred parser and writer reviews. Next
publish the two branches and verify PR bases and heads.

[Implementation #35](https://github.com/saharshpoddarorg/personal-digital-platform/pull/35)
and [planning #25](https://github.com/saharshpoddarorg/personal-digital-platform-planning/pull/25)
are open against their respective `main` branches.
The published code ends at `7a747c1` and the client guide at `386bc8d`.
The planning rationale is in `e64e39c`. These PRs include the earlier
local-only changes described above. Review the import migration and
validated-state methods before any merge decision.

## Dependency boundaries · 2026-12-20

Discussion only after PR #35. Would a separate interfaces source root
let a caller depend on note contracts alone? An additional folder in
the same main compilation changes layout only. A distinct compile
classpath can enforce the intended dependency direction.

In a temporary Java 25 compilation, knowledge, knowledge.search,
recap.note and TextChecks compiled first. RecapWorkflow with requests,
results and ExecutionMode compiled against that output without Markdown.
The Markdown repository compiled separately against the same contracts
with FileType, LineEndings, MarkdownNote and MarkdownRecapInsertion.
The initial adapter compile omitted the insertion helper and failed.
Including it confirmed it belongs with the adapter. This probe used
the compile-only annotation library and separate output directories.
It checked the note-reading path only, without creating modules.

Recommendation pending discussion. Keep one Gradle project for now.
If an independent consumer needs the contracts or a build must forbid
adapter imports, give each package one owner, including shared text
helpers, and keep sealed families together. No build change authorized.

Follow-up after #35 and planning #25 merged. SampleStudy.workflow constructs
one MarkdownNoteRepository and supplies it as NoteSearch and RecapReader.
RecapWorkflow calls the contracts. Only the wiring needs the concrete
adapter. A factory that directly constructs the adapter in a contracts
library would introduce a reverse dependency. Keep the wiring outside
that library. This is a recommendation, with no build edits.

**Proposed hybrid, 2026-12-20.** Keep one Gradle project and organize
by capability. A global API would expose unrelated contracts. Splitting
every capability into API and implementation artifacts would create
maintenance work without a consumer for each artifact. Extract a small
contract only when a consumer needs independent compilation. Keep
concrete assembly in the application. The read-path probe supports this
for note lookup. StudyCheckpoints still constructs StudyFileStore directly.
Revisit that dependency if storage-independent study code becomes a goal.
No build or implementation change was requested.

## Hybrid architecture audit · 2026-12-20

The user chose a hybrid direction and requested a class-by-class review
and module proposal only. The exact boundaries are proposals. Compare
the merged Java sources with compiled dependencies, test candidate
classpaths outside the repository and account for tests and tooling.
No implementation, Gradle, IDE or publication changes authorized.

Fresh archive of 0e6dc70 passed the offline Gradle build with 268 tests.
A temporary Java 25 compilation and JUnit launcher ran all six groups in
isolation. All 268 passed with zero skips. The study and app JVMs printed
a Mockito self-attachment warning. Keep the existing mock-maker resource
on both test classpaths. Next check forbidden dependencies and document
individual owners and the migration cost.

Removing each of 13 direct project classpath entries individually failed
compilation as expected. Five CLI scenarios matched the archived build.
Reviewed drafts restored in both directions with the same ID and text.
Next validate the class inventory and proposed dependency map.

The smaller three-group trial passed the same 268 cases, with 7 in notes,
28 in study and 233 in app. The CLI and restore comparison also passed.
Recommend that boundary first. The optional six-way split keeps Markdown
and checkpoints independent. See the [proposal](../architecture/module-review.md),
[per-class review](../architecture/class-inventory.md) and
[direct references](../architecture/class-dependencies.md). The proposal
supersedes the earlier generic module sketch. The repository remains a
single Gradle project pending a separate implementation decision.

Final check — each inventory links all 179 Java files exactly once.
Test rows total 268 cases. All relative references and anchors in the
14 changed Markdown files resolved, and diff whitespace checks passed.
Production, test, Gradle and script paths match main. Only documentation
is local, including the three new architecture files. No commits or PRs
were created. Next decide whether to authorize the three-project migration.

**Follow-up.** The user subsequently authorized the three-project migration.
See the [build and compatibility checks](2026-12-20-gradle-modules.md).
