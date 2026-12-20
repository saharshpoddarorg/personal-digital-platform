# Development checkpoint

## Local refactoring review · 2026-12-20

Branch `refactor/recap-study-review` contains the local commits based on
merged #33 (`28ac698`). No push, PR or merge authorized. Both repositories
had no open PRs at reconciliation. Planning #23 merged at `7388853`; its
clean local main remains six commits behind at `a160035`. The separate
guided-refactoring worktree is clean at `a373a42`.

The [committed refactoring review](../sessions/2026-12-20-activity-return.md#committed-refactoring-review)
covers the local series after `f190e79`, including the
[writer extraction](../sessions/2026-12-20-activity-return.md#checkpoint-writer-extraction).
All ten code commits passed independently. The final code at `00ccc33`
passed all 263 tests on Java 25. The remaining commits update documentation.
The series is local only, including the earlier test and access changes.

**Next** — decide whether to address the public writer and parser edge
cases before publication. No further implementation or push authorized.
The following notes describe earlier steps and their test results.

## 2026-12-20 · Activity return

The activity-return trial began on `codex/activity-return` after 8539a45 and
385b473, when main ended at 6146bb5 and a160035. Try `/enhance Idea` from a
note or revision, `/review`, then `/approve ID` or `/reject ID`. Only an
explicit `/apply ID` publishes a private Markdown copy. Editing clears the
decision. Source files stay unchanged.
Use `/pause NAME` and `/restore NAME` across runs, `/resume` for a suspended question and `/enhance` for the proposal. Only NON_AI executes. Java 25 passed 250 tests twice, including simulated CRLF. Six packaged runs checked restart, exact copy bytes and both AI refusals.
The parser CPD refactor now centralizes optional, required and fixed-argument
validation without changing typed commands. The full Gradle suite passes.
`MarkdownNote.withAddition` delegates validation, line-separator selection
and insertion-offset calculation. Its immutable `Pattern` is a static
constant; `Matcher` remains local per invocation. CRLF and no-line-break
fallback tests pass, as do the full Gradle suite and IntelliJ inspections.
Added parser extraction for exploration dispatch and checkpoint
management/recovery. Close-session commands now reject unexpected arguments.
Lifecycle and revision dispatch are separate helpers; optional text parsing
uses one Optional-valued path.
Review parsing is now explicit, and `/resume` remains owned by revision parsing.
Removed the low-value argument-count helper; parser shape checks use direct
`parts.length` comparisons.
Session-number recognition and overflow conversion now share helpers across
navigation and checkpoint recovery; malformed syntax keeps its prior error.
Slash command tokens remain in `RecapCommandSyntax` with one shared prefix.
Token-to-action maps now live with their corresponding action enums.
The full Gradle test suite passes on Java 25.
The `MarkdownNoteRepository` review consolidates regular `.md` entry filtering
for search and lookup and keeps receiver-independent helpers static.
The follow-up review extracts the filename suffix check as `isMarkdownNote`.
The focused repository tests and full Java 25 Gradle suite pass.
`StudyFileStore` now uses private temporary-file constants and filters
candidate saves by the same regular-file, ownership and POSIX-permission
checks as direct reads. The stateless content writer is static; focused
storage tests and the full Java 25 suite pass.
`StudyWorkflowEngine.execute` keeps the shared mode/access boundary and typed
dispatch; lookup, enhancement, revision and session-return workflows now have
focused handlers. Revision-result mapping uses the active session explicitly.
Focused engine and checkpoint/enhancement tests pass. The full suite reports
271 tests with the same two unrelated `ExplorationSessionsTest` failures from
local null-contract edits; resolve those before claiming a green full-suite
baseline.
See the [dated rationale](../sessions/2026-12-20-activity-return.md#studyworkflowengine-srp-follow-up--2026-12-20).
Next review the copy and return flow together. Decide how to reconcile source drift and retain decision history. Archive and personal closure review remain open. No merge requested.

[Implementation #33](https://github.com/saharshpoddarorg/personal-digital-platform/pull/33) · [Planning #23](https://github.com/saharshpoddarorg/personal-digital-platform-planning/pull/23)

[Activity trial](../sessions/2026-12-20-activity-return.md) on codex/activity-return. Implementation through #32 and planning through #22 merged.
Integrated 6146bb5 and repaired four runtime validation failures. 234 tests passed twice.
Try /resume N for direct revision return or /outer NAME N without-draft for a separate branch.
Only NON_AI runs. Personal closure review remains open. Review archive needs before changing retention.

## Earlier review

## 2026-12-20 · Return to iteration 002

[Implementation #31](https://github.com/saharshpoddarorg/personal-digital-platform/pull/31)
merged at `f6270b4`. Planning #21 merged at `a2074e6`. The post-merge
Java 25 clean build passed all 230 tests. See the [merge record](../sessions/2026-12-20-display-labels.md#merged-baseline)
and [Java migration](../../README.md#sample-wiring-and-note-lookup).

**Next** — [compare completion and abandonment](../../README.md#compare-completion-and-abandonment)
after restoring the same named save in separate runs. A successful
pause exits. If the JVM home setting is unusable, the sample stays in
memory and cannot pause or restore. Only NON_AI runs.

The [personal walkthrough](../sessions/2026-12-20-return-to-lifecycle.md#first-unfinished-review)
is pending. Decide whether a prior save is enough before discussing an
archive. Then review a changed nested note and stale draft. Iteration 002
remains open. No archive or new learning history policy was adopted.

## Historical baseline

## 2026-12-19 · Session lifecycle

[Implementation #27](https://github.com/saharshpoddarorg/personal-digital-platform/pull/27) · [Planning #20](https://github.com/saharshpoddarorg/personal-digital-platform-planning/pull/20)

[Lifecycle trial](../sessions/2026-12-19-session-lifecycle.md) on codex/session-lifecycle. Implementation #26 and planning #19 merged.
189 tests passed twice and three JVMs verified exact return and /outer NAME N.
Closing requires confirmation and discards live state. Only NON_AI runs.
Next review archive versus completion, stale drafts and lifecycle UX.
Personal walkthrough, IDE review and the retention reminder remain open.

## 2026-12-18 · Checkpoint management

[Implementation #26](https://github.com/saharshpoddarorg/personal-digital-platform/pull/26) · [Planning #19](https://github.com/saharshpoddarorg/personal-digital-platform-planning/pull/19) · Both target main independently.

Merged #23–25 through f3f752a. [Current trial](../sessions/2026-12-18-checkpoint-management.md) on codex/checkpoint-management.
183 tests passed twice with a four-process sample trial. Start with /saves
and /inspect NAME. Use /restore for exact return, /recover NAME N for one
verified session or /reopen NAME N for fresh material. Only NON_AI runs.
Next review the 30-day reminder and returning to a changed nested activity.
Consider explicit session lifecycle transitions before adding another engine.
Personal walkthrough and IDE review remain open.

## Earlier checkpoints (historical)

## 2026-12-17 · codex/guided-revision

[Guided revision](../sessions/2026-12-17-guided-revision.md) builds on #23 and planning #17.

- [x] 131 cases passed including authored checks and mode boundaries.
- [x] Verified nested return, changed source, denial and modes. 144 cases passed twice.
- [x] Reviewed answer lifetime and navigation. Keep only live question responses.
- [x] Verified explicit pause and cold restore across sessions and changed sources.
- [x] 155 cases passed twice and the packaged two-process example passed.
- [ ] Review stale source behavior, retention and explicit removal of old saves.


## 2026-12-17 · codex/recap-source-isolation

- [x] Verified #22 and planning #16 merged. [Examples](../sessions/2026-12-17-source-isolation.md).
- [x] 111 tests passed. Test independent access decisions with overlapping references.
- [x] Fresh start preserved the objective and another session. Both runs passed 121 cases.
- [x] Reviewed source and session boundaries.
- [x] Verified the optional suggestion and run-wide dismissal. All 126 tests passed twice.
- [x] Added a skippable question trial above. Suggestion frequency remains open.


## 2026-12-17 · codex/recap-access-denial

- [x] Verified merges #21 and planning #15. [Scenario and names](../sessions/2026-12-17-access-denial.md).
- [x] Verified CLI names with 100 passing cases and reproduced the denied-refresh leak.
- [x] Verified denial, ordinary retry and CLI exit with a temporary permission change. All 103 tests passed twice.
- [x] Review loss of unrelated drafts with two independent source scopes before choosing storage.

## Previous draft trial (merged)

2026-12-16 · `codex/interrupted-draft` from merged #20 (3af55cf) and planning #14 (c79e4bb).
[Review and experiment](../sessions/2026-12-16-interrupted-draft.md)

- [x] Reconcile the IntelliJ changes, check the 80-test baseline and record the design.
- [x] Add in-memory draft recovery without changing quick lookup.
- [x] Verify isolation, changed sources and terminal line endings. 88 cases passed in both runs.
- [x] Centralize terminal line composition. All 89 cases passed normally and with simulated CRLF.
- [x] 2026-12-17 · Shared LineEndings passed all 89 tests on both configurations. [Implementation #21](https://github.com/saharshpoddarorg/personal-digital-platform/pull/21) · [Planning #15](https://github.com/saharshpoddarorg/personal-digital-platform-planning/pull/15)
- [x] Access review continued in the dated scenario above.

[Command review](../sessions/2026-12-17-command-review.md) · Authorized follow-up

- [x] Reproduce malformed fixed commands, separate parser and command types, verify no search side effects.
- [x] Centralize line handling, verify native and simulated CRLF rendering and unchanged Markdown.

- [x] Reviewed shared behavior across production, tests and tooling. Both 100-case runs passed.
      See the [verified outcome](../sessions/2026-12-17-command-review.md#verified-outcome-on-the-review-branch).

## Merged refresh history

2026-12-16 · Earlier branch `codex/recap-refresh` from #19 (079d26b).
Planning #13 merged at 2a78d95. [Refresh record](../sessions/2026-12-16-refresh.md).

- [x] Record the changed-source scenario before coding.
- [x] Add explicit refresh and distinguish restored snapshots from fresh reads.
- [x] Verified changed, missing, unreadable and unchanged sources and restored numbering. All 36 tests passed.
- [x] Published [implementation #20](https://github.com/saharshpoddarorg/personal-digital-platform/pull/20) and [planning #14](https://github.com/saharshpoddarorg/personal-digital-platform-planning/pull/14).
- [x] Reconcile all four local CLI edits with the refresh draft. See the
  [helper review](../sessions/2026-12-16-utility-review.md).
- [x] All 43 tests passed before extraction, including seven new parser cases.
- [x] The post-extraction build passed 43 tests with zero skips. CLI selection, switch, refresh and Back passed.
- [x] Verified a changed temporary file across a switch and Back. See the
  [helper conventions](../java-conventions.md#where-helpers-belong).
- [x] [Class review](../sessions/2026-12-16-class-review.md) at `d1a401c`. Planning #14 merged. Implementation #20 subsequently merged.
- [x] Apply the approved one-line Other rule and portable terminal assertions.
- [x] Extract the conversation, typed views and session formatter. All 67 tests passed locally.
- [x] Exported the committed code at `a6d70df`. All 67 tests passed with normal and simulated CRLF output. Four CLI checks passed.
- [x] [Single responsibility review](../sessions/2026-12-16-class-review.md#single-responsibility-review) at `31281ec`. All 74 tests passed twice and 30 command transcripts matched `39a5aef`.
- [x] [NoteReference review](../sessions/2026-12-16-class-review.md#final-local-change-review) at `404f763`. All 80 tests passed with normal and simulated CRLF output.
- [x] Removed the redundant null check at `101d244` and reran both suites. All 80 tests passed twice.
- [x] #20 merged including the class review and exact reference checks.

## Earlier switching trial

2026-12-16 · `codex/exploration-restart` from 4f6937e. Planning #12 merged at c4e8a0c.
[Session record](../sessions/2026-12-16-switching.md) · Personal review deferred.

- [x] Record the switching scenario, alternatives and checkpoint routine.
- [x] Implement independent sessions in exploration mode.
- [x] First offline build passed all 33 tests.
- [x] Verified switching, isolation, invalid inputs and one-shot lookup. All 33 tests passed without skips.
- [x] Added the one-word Resume route in both repositories. Verify [implementation #19](https://github.com/saharshpoddarorg/personal-digital-platform/pull/19) and [planning #13](https://github.com/saharshpoddarorg/personal-digital-platform-planning/pull/13) before continuing.
- [x] Changed-source follow-up above supersedes this trial.
- [ ] Review both demonstrations together later.

## Merged #18 baseline

2026-12-16 · Branch `codex/session-continuity` from #17 at ea69f3a.
Planning [PR #12](https://github.com/saharshpoddarorg/personal-digital-platform-planning/pull/12)
records the discussion and exploration 006 at 26a8504. See [iteration 002](../iterations/iteration-002.md).

## Recovery checklist

- [x] Capture session direction and alternatives in planning before coding.
- [x] Add the opt-in conversation loop, back stack and independent visit history.
- [x] Verify with automated tests and a manual Strategy walkthrough.
- [x] Check snapshot reuse and session isolation, rerun full build.
- [x] Merged [#18](https://github.com/saharshpoddarorg/personal-digital-platform/pull/18) alongside planning #12. Back restores the earlier snapshot. Refresh explicitly reads the source.

The user approved incremental work, checkpoints and draft PRs. Merge is separate.
The prior 19 tests are the #17 baseline. All 25 tests passed with no skips in the offline Gradle build. The Gradle Strategy walkthrough restored the original choices, retained both visits and accepted selection 1. This trial is local to one process.
If interrupted, inspect code and branch state before relying on this checklist.
