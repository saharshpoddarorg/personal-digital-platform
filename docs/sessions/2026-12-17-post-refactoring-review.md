# Java architecture review after guided refactoring · 2026-12-17

> Historical snapshot. See the [integrated changes and verification](2026-12-17-integration.md) for current outcomes.

**Recommendation — fix checkpoint consistency before relying on pause to end a run.**
The single command loop and typed session state improved navigation. Recovery still
mixes byte decoding, live reads and user-visible decisions. The next useful change
is to make one recovery attempt consistent. A broad package reshuffle can wait.

Reviewed the working files, including untracked replacements, on local
`codex/guided-refactoring` based on 25f8962. [Implementation #24](https://github.com/saharshpoddarorg/personal-digital-platform/pull/24)
and [planning #18](https://github.com/saharshpoddarorg/personal-digital-platform-planning/pull/18)
merged into their parent branches. Main remains at 6fc3e30 and planning main
at 39924c1. No open PRs at verification. The [implementation log](2026-12-17-guided-refactoring.md)
covers the preceding changes. This pass is review only. All remedies below are proposed.

## Findings in priority order

### 1. High · Pause can report success after observing a changed source

[StudyCheckpoints](https://github.com/saharshpoddarorg/personal-digital-platform/blob/a373a42/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/StudyCheckpoints.java#L27)
verifies a save by decoding it. The [original codec](https://github.com/saharshpoddarorg/personal-digital-platform/blob/a373a42/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/StudyCheckpointCodec.java#L114)
resolves each draft, frame and visit separately. [CheckpointSource](https://github.com/saharshpoddarorg/personal-digital-platform/blob/a373a42/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/CheckpointSource.java#L20)
compares a full digest for a frame and just a label for history.

Reproduced through the public CLI with a deterministic reader. Use one reference
and a fixed title and source. Return recap A on calls 1 and 2 and B thereafter.

| Event | Read | Observed |
|---|---|---|
| Open `ref:one` | 1 | Displays A |
| `/pause changed` verifies the open frame | 2 | A matches |
| Same pause verifies history | 3 | B is already visible to the verifier. The title still matches, so it publishes and exits successfully. |
| Fresh `/restore changed` | 4 | B differs from saved A. Restore fails. |

The save remains on disk, but the live session has ended. This example uses a
changing reader. Ordinary stable fixtures passed. The problem is accepting
conflicting observations **within** an attempt. No filesystem check can guarantee
the source stays unchanged after publication.

**First increment.** Add the four-read regression. During a single verification
track the expected full version of any request with a retained snapshot. Reject
conflicting observations from the same request, even on a later history read.
Consider checking all retained versions last after reading history, including
across sessions. Keep history-only entries subject to their existing label rule.
Assert no published file, continued access to the live draft, and an all-or-nothing
failure on restore. Keep permission checks before and after reads and before publication.

**Separate performance concern.** Ten identical lookups and one draft produced
31 reads through pause, including 21 verification reads. Restore added 21 more.
Markdown selection lists the directory each time. First establish consistency
tests. Then group checks by request within one attempt, using a final verification
or a source revision token where supported. A first-read cache alone would mask
the example above. Never share cached results or permissions across runs.

### 2. Medium · A valid relative save directory throws after creation

[StudyFileStore.java:45–56](https://github.com/saharshpoddarorg/personal-digital-platform/blob/79e0c98/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/study/StudyFileStore.java#L45)
assumes a parent exists. In a disposable working directory this call created
`saves` and then threw NullPointerException at line 54.

```java
new StudyFileStore(Path.of("saves"), 10).save("one", new byte[]{42}, () -> {});
```

The default launcher uses a home directory, so this affects direct callers.
Resolve a relative directory against the working directory once, validate the
parent before side effects and reject a filesystem root explicitly. Retain
no-follow, owner-only and no-overwrite checks. Test a bare relative directory,
absolute directory, root rejection and a failed write with no published file.

### 3. Medium · Public signatures passed, a Java source client failed

[RecapReader.RecapNote](https://github.com/saharshpoddarorg/personal-digital-platform/blob/79e0c98/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/RecapReader.java#L19)
still has the three-argument constructor. The following compiled against main
and failed against the guided code with “incorrect number of nested patterns”.

```java
return value instanceof RecapNote(var title, var source, var recap) ? title : "";
```

The fourth component came from #24. This pass also moved RevisionQuestion
from revision to recap. These are distinct migration concerns. The previous
104-member check covered signatures only. Equality, hash and printed form
now include questions. Prefer a documented migration to accessors for this
sample. If strict main source compatibility is required, preserve the old
record shape and expose revision material separately. Check actual callers
before adding a parallel data model.

### 4. Medium · Source identity and save configuration can diverge

[RecapCli.runSamples](https://github.com/saharshpoddarorg/personal-digital-platform/blob/79e0c98/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/RecapCli.java#L47)
takes an arbitrary workflow plus a separate root and supplies an always-true
access decision. The sample launcher passes matching inputs. Other callers can
pair a reader with an unrelated directory. The stored scope then describes
that directory, independent of the reader. This is a contract risk identified
by inspection. No access bypass is claimed.

Provide one sample factory that derives reader, search and checkpoint scope
from one root. Keep the general Java entry point for injected workflows.
Make save support explicit there only if a caller can supply matching scope and
access. Avoid creating additional public constructors that repeat the mismatch.

### 5. Medium · File publication and cleanup have different outcomes

[StudyFileStore.java:67–82](https://github.com/saharshpoddarorg/personal-digital-platform/blob/79e0c98/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/study/StudyFileStore.java#L67)
creates the final link before deleting the temporary file. If cleanup alone
throws, the caller can report a failed pause although a named save exists.
This is a code-path finding, not a reproduced filesystem failure. Treat link
creation as the publication point. Preserve the original error on a failed
write, distinguish cleanup warnings after success, and test both paths
before promising callers that a failed operation never published a file.

## What the dependency graph says

Java 25 `jdeps` found eight application packages with no package cycle.
Grouping nested types by top-level owner revealed three mutually dependent groups.

| Group | Recommendation |
|---|---|
| RecapCliSource → StudyCheckpoints → StudyCheckpointCodec → CheckpointSource → RecapCliSource | Move optional saves out of the source. Wire them beside the source once at launch. The source should own lookup and access. A codec should be able to decode a small fixture without a live workflow. First remove the back-reference, then separate decoding from validation if tests still require live reads. |
| RevisionCommands → RecapOutput → RevisionFormatter → RevisionCommands | RevisionNotice is nested in the command handler, yet the formatter and output depend on it. Move it to a package-private enum beside CheckpointStatus. Keep the typed notice and existing stream routing. |
| RecapView ↔ StudyFrame | Keep. The sealed hierarchy describes the two kinds of position. A revision refers to its originating note. No new interface is justified by this cycle alone. |

### Package boundaries and naming

- **Keep** one Gradle project, the application wiring point, NoteSearch and
  RecapReader as narrow interfaces, and the shared Markdown adapter. Keep
  knowledge.search and the public recommendation provider stable for now.
  Earlier suggestions to move or rename these public types offer little benefit
  relative to migration cost. Avoid a general-purpose common package.
- **Separate two different limits.** MarkdownNote.java:42–50 reads heading slots
  1–3 by importing GuidedRevision.MAX_QUESTIONS. RecapView.java:32–35 selects
  the first three questions from a reader. Changing exercise length would
  silently change the Markdown format. Give the fixture parser its own heading
  range and let GuidedRevision own exercise selection for both start and restore.
  Keep the existing out-of-range Markdown test and the four-question reader test.
- **Keep CLI collaborators package-private.** There are 25 CLI files. The
  number is less important than which types need to be public if split.
  Move a pure format reader to storage.study only once it can use saved data
  without exposing mutable navigation or depending on terminal output.
- **Clarify names by example.** In ExplorationCommands, `displaySnapshot`
  also displays a live revision. Prefer `displayReturningFrame` or
  `showCurrentFrame` when reading the active frame. In RecapNavigation,
  `frames()` is ordered current-first. Name it `framesFromCurrent()` or
  document that order beside the v1 reader. A future reversal changes Back.
  Use `commandLoop` for the local variable in RecapCli.java:72.
- **Reconsider the earlier boolean cleanup.** Pause and Restore records read
  well, but [applyCheckpoint](https://github.com/saharshpoddarorg/personal-digital-platform/blob/79e0c98/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/ExplorationCommands.java#L69)
  repeatedly tests which command it received. Its true result means exit
  for pause and continue with replaced sessions for restore. Prefer distinct
  `pause` and `restore` operations with a shared failure policy. Keep lifecycle
  decisions in RecapCommandLoop. Preserve retry before the first successful
  restore and never replace live work.
- **Keep** final classes for mutable sessions and exercises, records for
  values, sealed commands for alternatives and enums for fixed states.
  StudyFrame.Revision holds a live exercise. Save the immutable Position.
  Preserve required public constructors and overrides. No abstract base
  class or redundant public interface member is needed.

## Smaller changes worth making

1. The previous bulk rename accidentally changed README line 158 to “Lookup
   one line” for `/answer`. Use “Enter one line and compare it with the
   authored answer.” RecapCliMessages.java:92 also says a draft stays in this
   session only. Explain that explicit pause includes the draft in a local save.
2. StudyCheckpointCodec.java:163 persists `Visit.Kind.name()`. A source rename
   could invalidate saves. Give v1 stable wire names and a fixed compatibility
   fixture before changing any enum spelling. Keep the two-way compatibility check.
3. Replace the magic 32 in StudyCheckpointCodec.java:220 with the digest
   length owned by the version format. Fail on a short digest before performing
   a live read. Keep the envelope checksum and source version conceptually distinct.
4. Avoid catching broad IllegalArgumentException across lookup, decoding and
   saving. Convert malformed fields to a format error at the read boundary.
   A faulty reader should not look like a bad save name. Keep user-facing
   diagnostics free of saved content.
5. Keep the explicit permission checks at different times. Do not combine
   signed note choices with unsigned session numbers, draft comparisons with
   full version checks, or LF storage with native terminal rendering. These
   similar-looking rules serve different contracts.

## Evidence and handoff

The offline build passed all 164 guided tests across 18 suites without skips.
An initial totals helper referenced the pre-move location and showed the
original checkout’s 128 tests. The guided XML reports were checked directly.
Production compiled with Java 25 `-Xlint:all` without diagnostics. The two-way
version 1 example matched file bytes and terminal output. A lightweight exact
60-token scan found no repeated blocks in production or tests separately.
This is a heuristic, not PMD CPD. The findings above concern repeated decisions.
No production, test, dependency or IDE changes were made during this review.

Start with the changing-reader test in StudyCheckpointTest, then the relative
path test in StudyFileStoreTest. Review the Java compatibility decision before
publication. Personal review of retention, deletion and suggestion frequency
remains open. Keep the two local worktrees separate until publication is agreed.
