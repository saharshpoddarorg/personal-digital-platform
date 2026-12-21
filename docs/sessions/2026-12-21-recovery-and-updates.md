# Recovery and updates · 2026-12-21

Authorized local follow-up to the [review](../architecture/after-40.md).
Fetched both main branches at 0259c01 and bc4b1c2. No stashes or open
PRs. Continuing on the paired review branches with earlier notes intact.

## History

Reproduce a title change after Back during pause and recovery. Compare
titles for popped notes and keep exact comparisons for retained views.
Requiring full content equality for old titles would reject harmless edits.
The new inactive-session test failed at pause as predicted.
Full offline test rerun passed after rechecking distinct historical notes.

## Visit limits

Use the single navigation append point for every kind of visit. A guard
before command dispatch would block failed lookups and unchanged refreshes.
Set draft state only after admitting its preview. Supply a separate history
budget alongside the existing slot limit. Keep direct writer diagnostics.

The full offline test run passed. Verified full and popped paths through
save, restore and sibling pause. Memory-only writer limits remain tested.

## Search history

Visit already validates the topic. Check source permission for popped
searches without reading unrelated files. Retained searches still need
their original results verified. Test counting and denied providers.

Full offline tests passed. Three popped searches caused zero reads across
pause, inspection and restore. Retained results received both checks.

## Dependency maintenance

Keep the shared catalog and per-module scopes. Support selective discovery
within the current major by default. Prepare fixed pins again after an
interruption, without executing application tests against new metadata
before review. Stage generated files in isolation, compare inputs before
replacing outputs and fail closed on conflicting digests. Verify separately.
Test offline with fixed release fixtures rather than changing real pins.

Strict resolution of all four locked classpaths per project passed offline.
Next check repeated preparation and conflicts in an isolated copy.

Fixture checks passed for missing locks, missing metadata entries, repeated
preparation, conflicting digests and selective stable/major discovery.
Review found the first wrapper pass can still use the original JAR.
Accept its recorded checksum for that pass, then require the target's
published checksum after the second pass. Test the combined CLI as well.

The combined selective JUnit fixture, strict resolution and separate
offline verification build passed. No project versions changed.

## Closure walkthrough

Run the documented scenario in a temporary home. Compare live outcomes,
the original save and a later pause after closure. Avoid introducing a new
retention policy without evidence that prior explicit saves are insufficient.

Installed launcher walkthrough passed. Both commands previewed loss, kept
the correct outcome and created active slot 2. A new save after closure
rejected switching to slot 1 and exposed no draft or response. The original
file stayed byte-identical and restored both. Retain explicit pre-closure
saves. Defer a new archive pending the user's own retrieval preference.

Independent source probe now rejects both title races and reports zero
repeated lookups instead of twenty on both pause and restore.

## Final review

Add coverage for revision revisits and detached previews at capacity.
Restrict major upgrade opt-in to explicit invocation arguments. Keep the
registry and generated lock state untouched by verification.
Additional engine tests and maintenance fixtures passed. Running clean and override builds.

## Final local verification

SDKMAN Java 25 passed the independent study build, two clean offline
builds with tasks rerun and build caching disabled (including a conflicting
Java override), installation and architecture checks across 28 packages.
Both builds passed 304 tests, 7 notes, 39 study and 258 app, with no skips,
failures or errors. Wrapper verification, Bash syntax, the maintenance
fixture suite and installed capacity, history and closure probes passed.
Visit 1,025 was refused and the sibling saved. Actual project pins, locks,
metadata and wrapper remained unchanged. No live upgrade, new hosted run,
Windows or IntelliJ verification. Next, review and publish when authorized.

Two bulk update preparations against identical simulated releases produced
no file changes. All 428 local documentation links across 16 changed files
passed. The test script shares one disposable metadata substitution helper.

## Publication review

Publication authorized for both branches. Fetched unchanged main revisions,
found no open PRs, remote branches for this work or stashes. Group changes
by history verification, visit limits, dependency preparation and handoff.
Recheck the committed implementation and paired records before requesting review.

A fresh archive at 14a5256 passed all 304 tests in each clean build and
again through the offline verification command. The standalone study
build, installed launcher probes and disposable update suite passed.
The review found no blocking regressions. A live wrapper upgrade and
personal archive evaluation remain outside this verification.

## Paired review

[Implementation #41](https://github.com/saharshpoddarorg/personal-digital-platform/pull/41)
and [planning #31](https://github.com/saharshpoddarorg/personal-digital-platform-planning/pull/31)
opened from `docs/architecture-after-40` and were subsequently approved for merge by the user.

## Merged review

Implementation #41 merged at 71742ca and planning #31 at c98e9dc.
Both main trees matched the reviewed heads. No remaining open PRs.
Two clean local runs passed 304 tests each. The installed launcher,
maintenance fixtures, 428 documentation links and implementation CI
passed. Planning had no hosted checks. Reassess the work stack on main.

[Post-merge findings](../architecture/after-41.md) and the
[updated work stack](../architecture/work-stack.md) record the independent
launcher probes. Main CI passed with hosted action deprecation warnings.
No application or build changes were made during this review.

Validated 533 relative links across 15 changed Markdown files. The logout checkpoint supersedes this local snapshot.

## Long-break handoff

The user requested one logout phrase and a return point that works after
months away. The [project skill](../../.agents/skills/pdp-logout/SKILL.md)
and AGENTS fallback cover both repositories. The short RESUME and current
work files link the previous full records at immutable commits, removing
conflicting historical instructions from the live checklist.

Ran the [detour example](../work/current.md) in a temporary home. It returned
to question one in session one and displayed the original draft. Checked
relative links across both repositories and validated the skill and UI
YAML via Ruby because the Python validator lacks PyYAML. Automatic skill
discovery in a new IDE session remains unverified. No changes to runtime
code, configuration or dependencies. Publication covers paired PRs only.

[Implementation #42](https://github.com/saharshpoddarorg/personal-digital-platform/pull/42)
and [planning #32](https://github.com/saharshpoddarorg/personal-digital-platform-planning/pull/32) opened from
`docs/architecture-after-41` against main on 2026-12-21.
The first return action is to reconcile these PRs. Merge requires separate authorization.
