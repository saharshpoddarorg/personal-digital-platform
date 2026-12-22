# Architecture work stack

Process the top item first. Insert prerequisites above their parent.
After each increment, record evidence, reassess open items against the
current design and move completed work to history. Keep user-declined
items closed. The stack records intent and does not grant publication rights.

## In review · 2026-12-22

[Implementation #42](https://github.com/saharshpoddarorg/personal-digital-platform/pull/42)
and [planning #32](https://github.com/saharshpoddarorg/personal-digital-platform-planning/pull/32)
merged at dddbd70 and 4bbf8bd. Both main trees matched their reviewed heads.
[Implementation CI](https://github.com/saharshpoddarorg/personal-digital-platform/actions/runs/50988706398) passed for the merge. Planning had no configured checks.

[Original review](after-41.md) · [Implementation and checks](../sessions/2026-12-22-exploration-recovery.md)

1. Preserved live exploration on ordinary lookup errors. Confirmed denial stays fatal.
2. Distinguished stale and unavailable sources, invalid names, collisions and storage failures on pause.

Both steps passed two clean 314-test runs on `fix/exploration-recovery`.
[Implementation #43](https://github.com/saharshpoddarorg/personal-digital-platform/pull/43)
and [planning #33](https://github.com/saharshpoddarorg/personal-digital-platform-planning/pull/33)
opened from `fix/exploration-recovery` against the respective main branches.
Check live PR status and CI before seeking merge approval.

## Next proposals awaiting approval

The next case is a visit that fits the count limit but exceeds an encoded
field limit. Reject it before changing the current view or history.

3. Refuse unencodable history entries before mutating navigation.
4. Explain aggregate payload usage and evaluate explicit selected-session saves.
5. Refresh deprecated hosted actions independently of library upgrades.
6. Guard the CLI against direct storage dependencies after item 2.

## Merged recovery and dependency maintenance · 2026-12-21

The following work shipped in #41 and #31. Personal evaluation of the
need for an archive remains open.

[Original findings](after-40.md) · [Evidence and limits](../sessions/2026-12-21-recovery-and-updates.md#final-local-verification)

1. Rechecked historical note titles before publication and recovery.
2. Limited new visits in checkpoint-enabled sessions before state changes.
3. Retained permission checks for old searches. Only retained results are
   fetched again. Twenty popped queries now cause zero searches.
4. [Dependency maintenance](../../README.md#check-and-update-dependencies)
   separates discovery, repeatable preparation and verification after review.
   No dependency upgrade was applied to this project.
5. [Closure comparison](../../README.md#compare-completion-and-abandonment)
   passed for both outcomes. An earlier explicit save preserves content.
   Consider archival only if that workflow proves insufficient.

## Merged checkpoint and build work · 2026-12-21

[Implementation #40](https://github.com/saharshpoddarorg/personal-digital-platform/pull/40)
and [planning #30](https://github.com/saharshpoddarorg/personal-digital-platform-planning/pull/30)
merged at 0259c01 and bc4b1c2. [Main CI](https://github.com/saharshpoddarorg/personal-digital-platform/actions/runs/50756710441)
passed for that baseline.

The [previous review](after-39.md) followed #39 and #29.
[Verification](../sessions/2026-12-21-checkpoints-and-build.md#merge-receipt)
covers all five items in #40 and #30.

1. Typed checkpoint diagnostics for oversized fields, paths, history,
   sessions and payloads. Retained live state and existing saves.
2. Shared compiler selection for jdeps. Verified both SDKMAN JDKs and
   conflicting overrides without changing shell or IDE settings.
3. SHA-256 metadata for 33 files, compared against fresh downloads.
4. Strict dependency locks for four classpaths in each Gradle project.
   A deliberate library version change was tested in a disposable copy.
5. Repository and published wrapper JAR checks, isolated cache and
   offline builds passed. [Hosted Linux verification](https://github.com/saharshpoddarorg/personal-digital-platform/actions/runs/50755179191) passed on 0336ac0.

## Conditional

- Revisit a managed artifact proxy for recurring rate limits or restricted
  networks. Keep generated artifacts and libraries out of Git.
- The visit count guard shipped in #41. Byte limits remain in items 3–4.
  Explicit history management remains deferred. No implicit pruning.
- [Module alternatives](module-review.md) need another consumer. Consider
  a narrower access callback when adding another publisher. Profile repeated
  reads before indexing. Keep the three Gradle projects for now.
- Keep annotation-only null contracts and earlier declined findings closed.
  These records reconcile the available conversation and repository history.
  Add newly recovered proposals with their original context.

## Merged · 2026-12-21

1. New and recovered checkpoint collections enforce the format's slot
   capacity. Memory-only exploration stays independent.
2. Checkpoint and copy labels follow their adapters. Replayed applied
   drafts omit the unrecorded historical location.
3. Saved data owns immutable collections. Each recovery owns its verification.
4. RefreshResult moved beside RevisionResult. Neither the source nor the
   compiled graph has a package cycle.
5. The isolated study build, architecture checks and installed launcher
   passed locally and in [Linux verification](https://github.com/saharshpoddarorg/personal-digital-platform/actions/runs/50734897196) on 4f36e87.
   Both deliberately invalid local graphs were rejected.
6. [Earlier API review](../sessions/2026-12-20-activity-return.md#committed-refactoring-review)
   covered writer capture timing, direct parser grammar and explicit private
   enum constructors. All addressed. The delayed writer emits frozen v4 bytes.
7. [Earlier Gradle review](../sessions/2026-12-20-gradle-modules.md#post-merge-architecture-review)
   steps 1–3 shipped in #37 and #38. Its remaining CI work is item 5 above.

[Verification](../sessions/2026-12-21-architecture.md) · [Original review](2026-12-21-review.md)
