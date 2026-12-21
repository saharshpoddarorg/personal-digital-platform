# Architecture work stack

Process the top item first. Insert prerequisites above their parent.
After each increment, record evidence, reassess open items against the
current design and move completed work to history. Keep user-declined
items closed. The stack records intent and does not grant publication rights.

## Next

[Implementation #39](https://github.com/saharshpoddarorg/personal-digital-platform/pull/39)
and [planning #29](https://github.com/saharshpoddarorg/personal-digital-platform-planning/pull/29)
merged at 04f8be8 and 8139fb6. Main passed [Linux CI](https://github.com/saharshpoddarorg/personal-digital-platform/actions/runs/50735495827).
The [post-merge review](after-39.md) records probes, alternatives and acceptance criteria.
[Follow-up verification](../sessions/2026-12-21-checkpoints-and-build.md)
covers the changes on `docs/post-merge-architecture-39`.
[Implementation #40](https://github.com/saharshpoddarorg/personal-digital-platform/pull/40)
and [planning #30](https://github.com/saharshpoddarorg/personal-digital-platform-planning/pull/30)
are open against main.

1. **Review pending** — inspect both PRs and the latest hosted wrapper,
   caching and offline build checks. Merge needs separate approval.
2. **Personal review pending** — [walk through session closure](../../README.md#compare-completion-and-abandonment)
   and decide whether an explicit archive is needed. Stable slot numbers
   preclude silent pruning.

## In review · 2026-12-21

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
- Consider earlier warnings or explicit history management only after
  reviewing the new notices. No implicit pruning.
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
