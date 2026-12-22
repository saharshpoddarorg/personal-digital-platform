# Current work · 2026-12-21

[Resume](../../RESUME.md) · [Active iteration](../iterations/iteration-002.md) · [Work stack](../architecture/work-stack.md) · [Verification](../sessions/2026-12-21-recovery-and-updates.md#merged-review)

[Implementation #42](https://github.com/saharshpoddarorg/personal-digital-platform/pull/42)
and [planning #32](https://github.com/saharshpoddarorg/personal-digital-platform-planning/pull/32) opened from
`docs/architecture-after-41` against main on 2026-12-21.
Check the live PRs before starting new work.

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

1. Reconcile live heads, PRs and the two handoffs. Avoid replaying completed
   merges or treating an earlier proposal as permission. If no change is
   authorized, recap the options and request only the decision needed.
2. Proposed first example from the [review](../architecture/after-41.md).
   Use an isolated note directory, retain a draft, then search with a
   malformed neighbor. Currently the application exits 1. If approved,
   test keeping the exploration alive while quick lookup, broken input
   and confirmed denial still terminate as documented.
3. Then distinguish a stale retained frame from an invalid or duplicate
   name and storage faults. Preserve prior files and do not expose private
   data. Visit-field limits, aggregate size, CI maintenance and CLI coupling
   follow in the [stack](../architecture/work-stack.md).
4. Product and redesign questions live in the
   [planning checkpoint](https://github.com/saharshpoddarorg/personal-digital-platform-planning/blob/main/reviews/current-checkpoint.md).
   Read its active review branch if newer. Personal review, Windows,
   IntelliJ import and an actual version upgrade remain outstanding.

## Evidence

Both clean offline runs passed all 304 tests with no skips. Independent
study build, architecture checks, installed launcher, updater fixtures and
[main CI](https://github.com/saharshpoddarorg/personal-digital-platform/actions/runs/50761844600)
passed. CI reported action deprecations. See the [196-file inventory](../architecture/inventory-41.md)
and [earlier work record](https://github.com/saharshpoddarorg/personal-digital-platform/blob/71742cad7724203a641c52aa3fdfe7976fe5f675/docs/work/current.md)
for the historical baseline. No new application behavior was added at logout.
