# Iteration 002 · Return from a detour

See the [active checkpoint](../work/current.md) for current status and verification.

Trial for review. The existing single-note behavior remains the default.
The previous [iteration 001](iteration-001.md) is the baseline. Personal review
of the full application is still pending.

## Checkpoint capacity · 2026-12-22

[Implementation #43](https://github.com/saharshpoddarorg/personal-digital-platform/pull/43)
and [planning #33](https://github.com/saharshpoddarorg/personal-digital-platform-planning/pull/33)
merged at 46cf1ee and 7ae6b9e. Both trees matched the reviewed heads.
[Main CI](https://github.com/saharshpoddarorg/personal-digital-platform/actions/runs/50991925400)
passed for the implementation merge. Planning had no configured checks.

[Implementation #44](https://github.com/saharshpoddarorg/personal-digital-platform/pull/44)
and [planning #34](https://github.com/saharshpoddarorg/personal-digital-platform-planning/pull/34)
opened from `fix/checkpoint-capacity` against their respective main branches.

In steps 3 and 4, checkpoint-enabled navigation rejects oversized permanent
fields before changing history. Failed pauses report the largest session
and distinguish history from editable text. All 327 tests passed twice.
Selected-session saving remains a proposal pending numbering, retention
and confirmation decisions. See [Capacity checks](../sessions/2026-12-22-checkpoint-capacity.md).

On main, ordinary lookup errors now leave exploration and drafts available for retry.
Confirmed denial still ends the run. Pause identifies affected sessions
when sources change or cannot be read and distinguishes name and storage errors.
The merged baseline passed 314 tests. See [Recovery review](../sessions/2026-12-22-exploration-recovery.md).

## After #41 and #31 · 2026-12-21

[Implementation #41](https://github.com/saharshpoddarorg/personal-digital-platform/pull/41)
and [planning #31](https://github.com/saharshpoddarorg/personal-digital-platform-planning/pull/31)
merged at 71742ca and c98e9dc. Both reviewed trees match main.
History validation, visit protection and repeatable dependency preparation
are merged. Both clean reruns passed 304 tests. [Main CI](https://github.com/saharshpoddarorg/personal-digital-platform/actions/runs/50761844600)
passed with hosted action deprecation warnings. No open PRs at review time.

[Review](../architecture/after-41.md) · [Inventory](../architecture/inventory-41.md) · [Work stack](../architecture/work-stack.md)

Personal archive evaluation remains open.

The [current checkpoint](../work/current.md) owns the long-break example and pending
work. Read [RESUME](../../RESUME.md) for publication
and permissions. The following sections are historical.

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

## Refactoring review · 2026-12-20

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

The [type extraction](../sessions/2026-12-20-activity-return.md#top-level-java-types--2026-12-20)
and [package review](../sessions/2026-12-20-activity-return.md#package-review--2026-12-20)
passed all 268 tests at `7a747c1`, including the missing-home sample.
See the [migration guide](../../README.md#updating-java-imports) and
[verification record](../sessions/2026-12-20-activity-return.md#publishing-the-package-review--2026-12-20).
Keep the public API review available when assessing module boundaries.

### Merged baseline from implementation #34 and planning #24

The [review branch handoff](../sessions/2026-12-20-activity-return.md#publication-handoff)
covers the CLI parser, Markdown insertion, save discovery and checkpoint
reader and writer. The [test review](../sessions/2026-12-20-activity-return.md#refactoring-test-review)
checks exact v1–v4 payloads and numeric boundaries. The [input contract follow-up](../sessions/2026-12-20-activity-return.md#required-input-follow-up)
replaces runtime null tests with domain checks. All 267 tests passed
at `1a0a668`. Review the
[direct helper cases](../sessions/2026-12-20-activity-return.md#committed-refactoring-review)
before deciding on follow-up work. The personal walkthrough remains open.

## Review the decision lifecycle

Follow the [decision walkthrough](../../README.md#review-and-apply-a-sample-enhancement). Pause after approval, switch activities, return and publish a separate sample copy. Verify an old ID fails after editing. Decide whether to add a guided conflict comparison next.

## Review the enhancement trial

Follow the [preview walkthrough](../../README.md#preview-a-recap-addition). Check the original answer after returning and reopen the latest edit. See the [decision log](../sessions/2026-12-20-activity-return.md) for version compatibility and deferred writes.

## Review after #31

The [merged sample](../sessions/2026-12-20-display-labels.md#merged-baseline)
passed 230 tests. The [pause walkthrough](../../README.md#pause-and-restore-across-runs)
requires an absolute JVM home path. With an unusable setting, the
sample keeps in-memory history and creates no fallback save directory.

The [lifecycle walkthrough](../sessions/2026-12-20-return-to-lifecycle.md#first-unfinished-review)
is the next personal review. The initial in-memory scope below has since
expanded to explicit local saves. An archive and durable learning evidence
remain undecided.

## Study operations outside the terminal

[Package decisions and checks](../sessions/2026-12-19-package-review.md#implementation-on-pr-29)
cover direct recovery, access denial and session snapshots. The
[developer guide](../../README.md#code-organization) traces the command
path. The personal lifecycle walkthrough remains open.

## Checkpoint compatibility

[Final review after #25–27](../sessions/2026-12-19-checkpoint-review.md).
See the [layout examples](../../README.md#how-a-checkpoint-identifies-its-layout) and [naming review](../sessions/2026-12-19-naming.md).
Review decisions select v4. Remaining enhancement visits select v3. Otherwise all-open saves use v1 and a closed slot selects v2. Keep the
saved labels stable when renaming Java types or constants. Test both a
fixed file payload and a full restore across application versions.

## Guided revision

[Try two nested exercises](../../README.md#guided-revision-and-nested-detours).
[Evidence and limits](../sessions/2026-12-17-guided-revision.md) distinguish
[explicit local pauses](../../README.md#pause-and-restore-across-runs)
from lasting learning evidence. Review stale-source handling and deletion next.

## Source isolation and a fresh start

[Walkthrough](../../README.md#restart-under-the-same-objective) and
[trial evidence](../sessions/2026-12-17-source-isolation.md). A source-wide
decision can gate cached actions for one invocation. The sample still uses
filesystem errors. A confirmed restart keeps only the active label and number.
[Try a suggestion](../../README.md#try-an-optional-explanation) after a recap.
Review repeat frequency and dismissal before expanding guided revision.

## Interrupted explanation

[Try a draft](../../README.md#keep-an-explanation-during-a-detour) and
[review the choices](../sessions/2026-12-16-interrupted-draft.md).
The merged IntelliJ refactor passed 80 tests. Eight more cases cover
draft isolation, explicit discard, changed and missing notes and quick lookup.
A ninth case verifies terminal separators and authored line breaks.
The [command and duplication review](../sessions/2026-12-17-command-review.md)
adds eleven cases covering invalid actions, topic boundaries and line handling.
The [access denial trial](../sessions/2026-12-17-access-denial.md) ends the run
on detected denial. Test the trade-off with unrelated drafts before persistence.

## Changed-source follow-up

[Refresh the active view](../../README.md#compare-with-a-changed-source).
[Evidence](../sessions/2026-12-16-refresh.md) covers note edits and reordered choices.
Review this alongside switching before deciding how to store interrupted work.

## Session switching follow-up

[Switch sessions](../../README.md#switch-between-explorations) and compare the
numbered choices and histories. [Evidence and rationale](../sessions/2026-12-16-switching.md).
Multiple in-process sessions extend the original trial below. Named local saves now work across runs.

## Original demonstration

Run the [CLI walkthrough](../../README.md#explore-related-notes). Search for Strategy and choose 2. Open
`ref:strategy-pattern-java.md`. Go back to the general recap, then back to
the same numbered results. Visit history should still include the Java note.
Choose 1 to check the original numbering. Finish and start a fresh process.

## Original trial boundaries and questions (historical)

- A stack preserves the return path. Visit history survives backtracking.
  Back restores the displayed snapshot without running the original request again.
  A new selection resolves the reference against the current source.
- Keep quick lookup available. Test an explicit exploration option before deciding
  defaults. Exploration does not change permissions or enable AI.
- In-memory navigation is one step toward resumable sessions. Durable recovery,
  objectives, recommendations, persistent progress and other
  execution modes are outside this trial. No new storage or framework dependency.
- Review the two detours before adding a new experience. Discuss whether back
  should return to the last screen or jump to a chosen activity, and what should
  be retained when sources change.

## Checkpoint management

[Try listing and selective recovery](../../README.md#manage-checkpoints-and-changed-notes).
[Evidence](../sessions/2026-12-18-checkpoint-management.md) covers the merged
baseline, exact return and fresh lookup. Retention is a reminder only.

## Lifecycle trial

[Example](../../README.md#session-lifecycle-and-returning-to-an-outer-question)
and [verification](../sessions/2026-12-19-session-lifecycle.md). Review closure and archive separately.

[Direct return and stale draft trial](../sessions/2026-12-20-activity-return.md). Closure and archival remain under review.

[Shared engine walkthrough](../../README.md#study-workflow-engine) and [trial results](../sessions/2026-12-20-activity-return.md#engine-verification).
