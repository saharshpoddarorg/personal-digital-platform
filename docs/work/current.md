# Current work · 2026-12-22

[Resume](../../RESUME.md) · [Active iteration](../iterations/iteration-002.md) · [Work stack](../architecture/work-stack.md) · [Verification](../sessions/2026-12-22-checkpoint-capacity.md)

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

## Working baseline

Implementation #41 merged at 71742ca and planning #31 at c98e9dc.
Iteration 002 is still under personal review. The default CLI reads one
recap. Exploration adds nested navigation, guided revision, session switching,
objectives, drafts, optional suggestions, reviewed copies and named saves.
Only NON_AI runs. The sample files are fixtures. No vault is connected.

From the repository root, select the installed Java 25 toolchain and use
the wrapper. The sample needs its relative samples/notes directory.

```sh
./gradlew clean verifyToolchain build installDist
./app/build/install/personal-digital-platform/bin/personal-digital-platform --explore
```

Try these lines in the launcher. This example does not publish a save.

```text
ref:strategy-pattern.md
/draft Explain when to swap an algorithm
/revise
/new
/resume 1
/draft
/done
```

Expect to return to the question in session 1 and find the draft intact.
Use the [closure comparison](../../README.md#compare-completion-and-abandonment)
separately to evaluate whether an explicit save is sufficient. Named saves
are unencrypted. Use fictional text and a unique name.

## What to do next

Verify both PR heads, checks and live defaults. Review any open PRs
before seeking merge approval. For merged PRs, confirm the reviewed changes
reached main. Step 5 proposes updating hosted CI
actions independently. Step 6 would enforce CLI storage boundaries.
Personal review of iteration 002 remains open. Compare a prior named save
with outcome-only closure before choosing archive behavior. Windows,
IntelliJ import and live dependency upgrades remain unverified.

See the [planning checkpoint](https://github.com/saharshpoddarorg/personal-digital-platform-planning/blob/main/reviews/current-checkpoint.md)
and planning PR #34 for product and redesign decisions.

## Evidence

In an isolated run, repeat a 512-byte ASCII topic and Back 1,024 times.
Start a sibling and pause. The first session retains 1,061,888 history
bytes. The launcher reports the excess without writing a file and accepts
another command. See [capacity verification](../sessions/2026-12-22-checkpoint-capacity.md#final-verification).
