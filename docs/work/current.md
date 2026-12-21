# Development checkpoint

## Recovery and dependency maintenance · 2026-12-21

[Implementation #41](https://github.com/saharshpoddarorg/personal-digital-platform/pull/41)
and [planning #31](https://github.com/saharshpoddarorg/personal-digital-platform-planning/pull/31)
are open against main from `docs/architecture-after-40`.
Review the latest diffs and implementation CI before a separately authorized
merge. These changes are on the review branches. The merged baseline follows.

[Session and verification](../sessions/2026-12-21-recovery-and-updates.md) · [Work stack](../architecture/work-stack.md)

History checks, visit protection and dependency maintenance passed 304
tests in each of three runs from the committed implementation archive.
Existing pins and save formats remain unchanged. Both closure outcomes
passed the walkthrough. Archive support awaits personal evaluation.

## After #40 and #30 · 2026-12-21

[Implementation #40](https://github.com/saharshpoddarorg/personal-digital-platform/pull/40)
and [planning #30](https://github.com/saharshpoddarorg/personal-digital-platform-planning/pull/30)
merged at 0259c01 and bc4b1c2. All 298 local tests and
[main CI](https://github.com/saharshpoddarorg/personal-digital-platform/actions/runs/50756710441) passed.
Typed pause limits, SDKMAN selection, dependency checksums, locks and
wrapper checks are on main. Windows and IntelliJ remain unverified.

[Review](../architecture/after-40.md) · [Work stack](../architecture/work-stack.md) · [Verification](../sessions/2026-12-21-checkpoints-and-build.md#merge-receipt)

## Architecture review · 2026-12-21

[Review and alternatives](../architecture/2026-12-21-review.md) · [Verification](../sessions/2026-12-21-architecture.md)

**Merged** — capacity, destination labels, recovery validation,
package direction, CI configuration and earlier writer and parser fixes.
The clean build passed all 293 tests. The standalone study build and
installed launcher passed separately. See the [Work stack](../architecture/work-stack.md).
[Implementation #39](https://github.com/saharshpoddarorg/personal-digital-platform/pull/39)
and [planning #29](https://github.com/saharshpoddarorg/personal-digital-platform-planning/pull/29)
merged at 04f8be8 and 8139fb6. Both main trees matched the reviewed
heads. Linux CI passed on implementation main.

## CLI separation · 2026-12-20

**Merged** — [checkpoint commands and transition presentation](../sessions/2026-12-20-cli-presentation.md).
CheckpointCommands receives the current sessions on pause.
ExplorationCommands binds the engine after verified restore.
StudyTransitionPresenter handles transition and recovery display.
All 280 tests passed twice, including two additional regression cases.
Fifteen CLI comparisons and two-way recovery matched the merged code.

[Implementation #38](https://github.com/saharshpoddarorg/personal-digital-platform/pull/38)
and [planning #28](https://github.com/saharshpoddarorg/personal-digital-platform-planning/pull/28)
merged on 2026-12-21 at `40552c2` and `e2f21a1`. Both main trees match
the reviewed heads. No open PRs remained. The merge review passed 280
tests, 15 CLI comparisons, two-way recovery and an isolated study build.
IntelliJ and Windows remain unverified.

## Session activities · 2026-12-20

**Merged** — [session validation and engine separation](../sessions/2026-12-20-study-activities.md).
Invalid slot numbers now reject the whole outcome batch. Confirmed
restart and closure, objectives, draft changes and refresh use the
engine. All 278 tests passed twice, along with isolated study, ten
CLI comparisons and two-way restore. Exhaustive Java switches need
new cases. The earlier module review below is the merged baseline.

[Implementation #37](https://github.com/saharshpoddarorg/personal-digital-platform/pull/37)
and [planning #27](https://github.com/saharshpoddarorg/personal-digital-platform-planning/pull/27)
merged at `7b906dd` and `701fed0`. The main trees matched the reviewed
heads. No PRs remained open at verification.

## Refactoring handoff · 2026-12-20

**Three Gradle projects** — [design](../architecture/module-review.md) ·
[179 Java files](../architecture/class-inventory.md) ·
[dependencies](../architecture/class-dependencies.md).
The [migration](../sessions/2026-12-20-gradle-modules.md) on
`refactor/gradle-modules` separates notes, study and app. A clean
build matched all 268 tests, five CLI scenarios and two-way draft
restore. The migration preserved the Java files. Further adapter splits are deferred.

[Implementation #36](https://github.com/saharshpoddarorg/personal-digital-platform/pull/36)
and [planning #26](https://github.com/saharshpoddarorg/personal-digital-platform-planning/pull/26)
merged into main at `7794868` and `d472292`. Both trees matched
the reviewed heads. No open PRs remained at verification. The clean build
and independent test run matched all 268 cases without skips. Study built
without app. Five CLI comparisons and two-way recovery passed. GitHub
reported no CI checks. IntelliJ import and Windows launch remain unverified.

[Type extraction](../sessions/2026-12-20-activity-return.md#top-level-java-types--2026-12-20) ·
[Package review](../sessions/2026-12-20-activity-return.md#package-review--2026-12-20) ·
[Verification and PRs](../sessions/2026-12-20-activity-return.md#publishing-the-package-review--2026-12-20) ·
[Iteration 002](../iterations/iteration-002.md)

**Verified** — Java 25 and Gradle 9.9.4 passed all 268 tests at `7a747c1`
without skips. Six CLI scenarios matched main. Reviewed drafts restored
in both directions. No compiled package cycles were found. Reproduce
with `./gradlew --offline --console=plain build --rerun-tasks` using cached dependencies.

The [input contract](../sessions/2026-12-20-activity-return.md#required-input-follow-up)
supersedes earlier null-guard notes. Callers must respect `@NotNull`.
Null arguments can reach mutable state. Blank input checks remain.

**Deferred** — review the [writer and parser preconditions](../sessions/2026-12-20-activity-return.md#committed-refactoring-review)
and the implicit FileType enum constructor. Recheck
live PR status and local edits on resume.

[Try the copy and return flow](../../README.md#review-and-apply-a-sample-enhancement)
with fictional notes. Only NON_AI runs. Source drift handling, decision
history and the personal closure versus archive review remain open.

## Historical context

Earlier instructions below describe their original checkpoints.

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
