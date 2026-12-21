# Architecture review · 2026-12-21

**Merged.** Implementation #38 at 40552c2 and planning #28 at e2f21a1
matched heads e7d0cc9 and 0cba6ed exactly. No open PRs remained. No CI
checks or inline review threads were reported. Before merge, clean build,
installDist and isolated study passed on Java 25 with Gradle 9.9.4.
All 280 tests, 15 launcher comparisons, resulting file sets and two-way
recovery passed. The command loop retains the restore window, the engine
is rebound only after success and the presenter holds no session set.

Next review the merged tree and prioritize proposed improvements.
Authorization covers review and local notes only after these merges.

**Inspection.** Scanned all 167 production and 25 test Java sources.
Java 25 jdeps and source references agree on one package cycle between
study.session and study.transition. The Gradle module graph is acyclic.

**Experiment.** In a temporary home, 1,023 new commands created 1,024
slots. An objective and pause produced an 11,444-byte save. On independent
restores, new, completed closure and abandoned closure each activated
slot 1,025. Both pause attempts per run failed, including one after a
restart. Each run kept the previous file byte-identical. No limits were
changed. Next check the direct Java restore path and dependency alternatives.

**Java caller experiment.** A temporary client passed a two-slot SavedStudy
with active index 3 directly to CheckpointRestorer. It returned active 2.
Reusing the same restorer across operations returned the original title
on reopen before recheck. The recheck caught the change and a new
restorer saw the new title. The CLI uses the validated reader and a fresh
restorer. These are lower-level API hazards. Next verify the cycle model
and compare generated code and tests against the reviewed snapshot.

**Location experiment.** A temporary RecapCli used independent directories
for checkpoint saves and Markdown copies. The source reviewed a sample note,
paused, restored, approved and applied a copy. Both files existed in the
configured directories but both messages named ~/.pdp-study. The sample
launcher uses the default location and is unaffected.

**Cycle model.** The compiled and combined graphs both have zero module
cycles. Relabeling RefreshResult as study.transition in each graph removed
the only package cycle. No source was moved or recompiled for this model.

## Review conclusion

See the [ranked proposals](../architecture/2026-12-21-review.md) and
[dependency inventory](../architecture/2026-12-21-dependencies.md).
Keep the three projects. Seek approval for the slot limit policy before
implementation. Follow-up records remain local and unpublished in both repositories.

The inventory matched all 192 tracked Java paths exactly. Initial link
validation found duplicated directory prefixes. After correction all 510
local references checked across 14 Markdown files passed. Both working
trees passed git diff --check. Windows and IntelliJ remain unverified.

## Authorized follow-up

Rechecked both main branches, local work and PRs. No new remote work.
Implement capacity and destination reporting in sequence, then carry
steps 3–5 and earlier open recommendations into subsequent iterations.
Preserve stable numbers and live work by rejecting growth before mutation.
A bigger format limit only postpones this problem. Silent pruning changes
retention. Exercise new, complete and abandon before and after restore.

All three new boundary cases failed on the original implementation at
the missing refusal. The offline wrapper required access to its cache.

First full run passed after the capacity change, including direct domain
guards and CLI refusals before and after recovery. Next exercise separate
destinations with the same reviewed draft. The default sample must keep
its abbreviated home path and unknown publishers must not imply Markdown.

The separate-directory regression failed at checkpoint help on the
original implementation. The test also checks review, approval, the
applied message and both real files.

The full suite passed with independent destination reporting. Review
found that an applied draft can be reopened with a different adapter.
The checkpoint has no historical path. Report the path on publication
only and avoid attributing an earlier copy to a new destination.

Clean Java 25 verifyToolchain build installDist passed 286 tests
(7 notes, 39 study, 240 app). The installed launcher restored 1,024
slots for each refusal and paused under a fresh name. The original
11,444 bytes were unchanged. The alternate-directory client confirmed
both actual files and neither false default. See the [work stack](../architecture/work-stack.md).

## Iteration 3 · Recovery API

Both live bases unchanged. Direct SavedStudy callers could name slot
3 of 2. Copy and validate collections at construction. Keep the wire
reader's early IOException checks. Use a per-operation verifier so
repeat calls see new source content. Keep the publication callback
immediately before the link. A shared cache with manual resets risks
mixing failed attempts and overlapping operations.

All 289 tests passed. The direct API rejected invalid selections, retained
copies of mutable inputs, refreshed on reuse and rejected a mid-read change.
No additional adapter project is needed. Next move RefreshResult after
checking imports. A new enum beside RevisionResult avoids a second public
type with divergent identity. External users will need to recompile.

## Iteration 4 · Package direction

Both main branches unchanged. Updated all repository imports and moved
RefreshResult beside RevisionResult. All 289 tests passed again. The
reopen test now triggers the change explicitly instead of counting reads.
Recheck dependency graphs and automate the build in iteration 5. Use
the installed JDK and Gradle model to avoid another plugin or test-count
constant. GitHub execution will require separately authorized publication.

## Iteration 5 · Continuous checks

Main unchanged in both repositories. Fresh class and source scans after
the move showed no package cycles across 168 production and 25 test files.
The local verifyArchitecture task passed for 3 projects and 28 packages.
Next inject an unused reverse Gradle dependency and a reverse source
import in a disposable copy to ensure each fails independently.

Both negative controls failed with the expected messages, an unused
notes → app test dependency and an explicit reverse import from transition
to session. The standalone study build ran without app. Clean build,
289 tests, package checks and both sample references passed locally.
No hosted run yet.

## Earlier review follow-through

The writer still selected a layout at construction. Select it and
capture the session list when write starts. Keep the documented
single-threaded requirement during writing and the one-use guard.
Empty token arrays and direct number parsing still bypassed normal
grammar checks. Protect the direct API while retaining the CLI's
distinction between syntax and overflow. CommandNumber and
CheckpointLayout already have explicit private constructors. FileType
is the remaining enum from the earlier list.

The recovered writer case passed against frozen v4 bytes and all direct
parser cases passed. Clean build and smoke checks passed 293 tests.
Final review extends the boundary scenario to include a live draft and
compare checkpoint bytes, and consolidates defensive copies in the
records so direct callers and the reader share one implementation.

## Final local verification

Java 25 and Gradle 9.9.4 passed the isolated study build without app,
then clean verifyToolchain build installDist with tasks rerun offline.
All 293 tests passed (notes 7, study 39, app 247), zero skipped.
The three full-capacity scenarios retained draft text and identical
checkpoint bytes. The package gate reported 3 projects and 28 packages.
The installed launcher returned both Strategy references. The workflow
YAML parsed locally. GitHub-hosted Linux, Windows and IntelliJ remain
unverified. No commits or remote changes in this increment. See the
[work stack](../architecture/work-stack.md) for next actions.

## Publication review

User authorized cohesive commits and pull requests for both repositories.
Rechecked main at 40552c2 and e2f21a1, no open PRs or newer remote
branches. Preserve the earlier review as baseline. Check clean builds,
the installed launcher and the resulting branch comparisons before handoff.
Merge and further architecture work are outside this increment.

The clean publication build repeated all 293 tests with zero skips,
failures or errors. Independent study build, installed sample, 1,024-slot
recovery probes and separate-destination Java client passed. Each of
the eight code and build commits from 56e5a21 through fa828dc passed
the test suite independently from a clean git archive.

[Implementation #39](https://github.com/saharshpoddarorg/personal-digital-platform/pull/39)
and [planning #29](https://github.com/saharshpoddarorg/personal-digital-platform-planning/pull/29)
opened against main. The Verify workflow runs on implementation pull
requests. Check the latest run on #39 before merge. Planning changes
are Markdown only. Neither PR has been merged at handoff.

The [initial hosted run](https://github.com/saharshpoddarorg/personal-digital-platform/actions/runs/50734726845)
stopped before compilation when Maven Central returned HTTP 429 for the
JetBrains annotations POM. The follow-up handoff commit triggers a
fresh run. Check the latest PR head for the outcome.

[Linux verification](https://github.com/saharshpoddarorg/personal-digital-platform/actions/runs/50734897196) passed on 4f36e87 without changes to dependencies or build settings.
The 429 cleared on the next run. The follow-up documentation changes
only record this result. Verify the current head before merging.

## Merge review and next assessment

Both reviewed heads were clean against their respective main branches.
No review threads. [Linux CI](https://github.com/saharshpoddarorg/personal-digital-platform/actions/runs/50735057241)
passed for d0025ca. Planning reported no checks. Local clean build
passed 293 tests without skips, independent study build, installed
launcher, all three slot refusals and separate destination probes.
Validated 991 local Markdown references. Implementation #39 merged at
04f8be8 and planning #29 at 8139fb6. Both main trees matched the
reviewed heads byte for byte. No open PRs remained. Next reassess
architecture and ownership of build tools, third-party artifacts and
generated outputs. Follow-up notes are local on docs/post-merge-architecture-39.

The [main Linux run](https://github.com/saharshpoddarorg/personal-digital-platform/actions/runs/50735495827)
passed at 04f8be8. The installed launcher reproduced three misleading
pause failures in a temporary home. Overriding projectJavaVersion to 24
made only the architecture check request 24 while the compiler used 25.
A nonnumeric override broke configuration. The normal architecture task
passed again. See the [post-merge review](../architecture/after-39.md).

The local follow-up checked 299 relative Markdown references across
13 records and both diffs passed whitespace checks. Only documentation
changed after the merges. Next seek authorization for typed pause failures.
