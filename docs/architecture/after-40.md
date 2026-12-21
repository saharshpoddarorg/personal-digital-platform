# Architecture review after implementation #40 and planning #30

Reviewed 2026-12-21 at 0259c01 and bc4b1c2. [Verification and merge receipt](../sessions/2026-12-21-checkpoints-and-build.md#merge-receipt) · [Work stack](work-stack.md)

The following is the original assessment. See [local implementation and verification](../sessions/2026-12-21-recovery-and-updates.md) for subsequent work.

## Scope and boundaries

The source inventory covered 170 production files in 28 packages and 25 test
files. Compared source references with class-level jdeps output for production,
tests and public signatures. Followed the save, recovery, navigation, Markdown
and dependency-update paths in detail. This is a dependency inventory with
targeted behavioral checks. It cannot prove every execution path correct.

| Gradle project | Production / test files | Responsibilities reviewed |
| --- | --- | --- |
| notes | 13 / 2 | References, access failures, search contracts, note data and text rules |
| study | 76 / 7 | Workflow and source access, recap, recommendations, revision, typed activities and transitions, enhancement, sessions and navigation |
| app | 81 / 16 | Composition, samples, CLI input and presentation, Markdown and file storage, checkpoint verification and codec |

Of 845 distinct internal production class dependencies, 198 cross from app
to study, 52 from app to notes and 32 from study to notes. Twenty of the
last group appear in study's public API. Source matching added seven possible
references. Neither graph showed a package or project cycle. Tests contributed
305 compiled references. Keep the three projects and the notes API dependency.
A global interface project would collect unrelated contracts without removing
a reverse dependency. A second adapter consumer would justify revisiting this.

StudyWorkflowEngine and StudyTransitionPresenter reference 53 and 41 types
respectively in the combined scan. Their exhaustive dispatch makes changes
visible to the compiler. Keep presentation in app and decisions in study.
CheckpointRestorer calls StudyCheckpoints.newSessions while StudyCheckpoints
creates the restorer. Revisit that small factory cycle with item 2 if the
policy grows. Keep the format constants in app.

## Proposals in order

### 1. Recheck titles retained only in history

A deterministic source returned title First. After opening the note and
going back, the permission callback changed the title to Second immediately
after the pause lookup, while continuing to allow access. Pause published a
file. Immediate restore failed with `Changed visit`. Leaving the note on the
path instead caused pause to reject the change before publication.

[RetainedViews](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/RetainedViews.java)
checks a popped visit once in verifyVisit. Only currentView enrolls requests
for the final check. Track the expected title per distinct history-only note
for the lifetime of one verification. Cover note, revision and enhancement
visits, including inactive sessions. A retained frame or draft still requires
the stronger full-view check. Avoid a second read for overlapping checks.

Test changes between lookup and publication and between rebuild and return.
Reject missing, renamed or denied notes, leave live work and prior files
untouched, and allow body-only edits for history alone. Exercise inspection
and single-session recovery as well. A final read narrows the race. External
edits after it remain possible. Keep the wire format and avoid a global cache.

### 2. Protect the last saveable visit

In a temporary home, repeat a strategy search followed by `/back` 1,024 times
and pause. Restore that save, repeat once, then use `/new`, set an objective
and pause under another name. Session 1 blocks the entire save. The original
bytes and sibling objective survived. The typed notice correctly explains
the failure, but Back removes a frame and keeps the visit.

Pass an optional visit budget from the checkpoint session factory into study.
[RecapNavigation](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/session/RecapNavigation.java)
owns the count. Check before any mutation, including draft creation, revision
start, revisits and refresh. Return a typed refusal for an actual addition.
Preserve no-ops, Back, switching, edits, closing and pause. A warning alone
still lets one session strand its siblings. Silent pruning loses history.

Test 1,023 through 1,025 with deep and empty paths, fresh and restored sessions,
unchanged drafts and revisions on refusal, successful sibling pause and
unbounded memory-only use. Keep writer checks for external callers, field
lengths and aggregate size. This policy needs approval because it changes
which live operations are allowed.

### 3. Separate history validation from search execution

A counting search provider measured 20 lookups on pause and another 20 on
restore for 20 distinct searches followed by Back. Visit already checks that
a search subject matches its topic. The results of these historical searches
are discarded. MarkdownNoteRepository scans the collection per search.

First decide whether inability to perform a past search should block recovery.
If topic and source access suffice, skip history-only searches while preserving
access checks and full verification of retained results. Test denied access,
unreadable files, duplicate queries, active results and inspection across
slots. Compare call counts before considering an index.

### 4. Separate dependency preparation from execution

[The update script](../../scripts/update-toolchain.sh) writes locks and SHA-256
metadata for changed pins, prints a review reminder and proceeds to the build.
A generated digest records what was downloaded. It cannot independently
establish trust in a new dependency. Stop before the full build on changed
pins and provide an explicit verification step after independent review.
Test unchanged pins, changed pins, rejected digests and offline execution in
a disposable copy. Keep the existing wrapper, SDKMAN and CI arrangements.

### 5. Evaluate session closure before changing retention

[Compare completion and abandonment](../../README.md#compare-completion-and-abandonment)
with a real interrupted session. Record whether the user needs to retrieve
closed content or only its outcome. Preserve stable slot numbers and defer
archive semantics until that walkthrough. This evaluation can run independently.

## Third-party ownership and repeatable updates

Proposed refinement of item 4, 2026-12-21. Keep shared policy in Gradle and
declare use at the narrowest scope. The current catalog is generated from
gradle.properties and gradle/versions.gradle. Keep one version source.
Common Java conventions supply compile-only annotations and the JUnit BOM
and tests. Only study and app apply Mockito. A future Markdown parser would
belong to its adapter. Extract a runtime module when it owns actual behavior
and has a consumer. Consider build-logic convention plugins if shared build
rules need independent testing. A separate repository or checked-in binaries
would add release and maintenance costs for this single build.

Static review found a retry gap in scripts/update-toolchain.sh. It compares
library pins at entry and after discovery. If discovery wrote the pins and
the run stopped before lock generation, the retry can see identical pins and
skip preparation. A manual pin edit has the same risk. Wrapper regeneration
also runs twice even on a library-only update.

Keep online discovery read-only. Prepare a fixed target separately so a
retry uses the same versions even if a newer release appears. Check actual
lock, metadata and wrapper state against that target. Repair incomplete
outputs explicitly, preserve unrelated edits and fail on conflicts. Require
independent review of new checksums before the full build. Verification must
consume the reviewed files without rewriting them. Keep major upgrades
explicit and JDK installation outside the updater.

Test with fixed metadata in a disposable checkout. Interrupt after pin writes
and after locks, retry each, and compare with a clean preparation. Include a
manual pin change, a library-only upgrade, invalid checksums, offline build
and a second identical run with no additional tracked diff. These are
acceptance criteria. No updater behavior changed during this review.
