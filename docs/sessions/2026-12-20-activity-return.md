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
