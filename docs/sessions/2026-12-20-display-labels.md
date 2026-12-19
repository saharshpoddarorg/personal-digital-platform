# Display labels and constants · 2026-12-20

## Merged baseline

[PR #31](https://github.com/saharshpoddarorg/personal-digital-platform/pull/31)
merged into main at [f6270b4](https://github.com/saharshpoddarorg/personal-digital-platform/commit/f6270b494172514b7647ac6a8c4d95d2fcf47f62).
The post-merge Java 25 clean build passed all 230 tests with zero
skips. The review branch was rebased locally. Planning #21 is on
main at a2074e6. Neither repository had open PRs or drafts at the
2026-12-20 reconciliation.

The final search API keeps `@NotNull` and shares blank-text validation.
The temporary nullable validator discussed below was superseded before
publication. The [Java migration](../../README.md#sample-wiring-and-note-lookup)
covers search exceptions and the replacement for `saveDirectoryLabel()`.
The [lifecycle comparison](../../README.md#compare-completion-and-abandonment)
still needs personal evaluation. This reconciliation covers Markdown only.

## Review history

Implementation #30 merged at 66259ad. Planning #21 merged at a2074e6.
At the initial review no PR was open. Work began on
`refactor/cli-display-labels` from main. The primary checkout had an
independent local topic-validation edit that changes a tested exception.

## Label ownership

The user requested that CLI help and cleanup warnings abbreviate the
home directory in one place. SampleStudy resolves the actual path and
supplies its final directory name. Avoid resolving a personal home
directory to construct help text. A general path formatter would have
only one use. Replace the public sample display helper with a directory
name accessor and document that source change. Check both messages and
the default save location independently of production constants.

Review repeated Java strings and grammar fragments next. Preserve the
distinction between terminal text, Markdown conventions and saved bytes.

All 223 tests passed on the original implementation with the
new display regression. Move the home prefix and shared pause notice
to RecapCliMessages now.

All 223 tests passed after moving the display label. The literal
review also found three ways of printing a closed outcome. Inspection
hard-coded labels and other paths used enum names. Put the English
labels with the session formatter, pass typed outcomes through the CLI,
and keep the serializer's persisted labels independent.

223 passed with assertions for inspection, session listing and
attempted switches. The active marker also appears in the legend.
Derive both from one marker and keep inactive rows aligned.

223 passed with the active marker shared. The Markdown reader
already names the Recap heading. Keep the numbered Question and Answer
prefixes beside it so the sample file grammar is visible together.
The initial review left individual CLI sentences, punctuation, JDK property keys and
single-use temporary file arguments at their point of use.

The clean build passed all 223 tests after grouping headings.
Next compare CLI transcripts, saved bytes and the public signature
difference with 66259ad. Verify CRLF and links before publication.

## Verification

All 223 tests passed with simulated CRLF. Java 25 lint and the package
dependency check passed. Compared with 66259ad, the only removed public
signature is `SampleStudy.saveDirectoryLabel()`. See the
[Java migration](../../README.md#sample-wiring-and-note-lookup).
The sample v1/v2 file bytes and transcripts matched and both versions
restored each other's saves. Separate processes confirmed matching help,
session lists, closure and inspection output. The personal lifecycle
walkthrough remains the next product review.

Published [PR #31](https://github.com/saharshpoddarorg/personal-digital-platform/pull/31)
for review against main. At that stage the request covered publication. All 126 local links and
anchors in the changed Markdown passed verification.

## Final review before merge

The user authorized including local edits, reviewing constants and
merging PR #31 after verification. GitHub showed head 1a5d1da on
66259ad with no review comments or configured check runs. Planning
main was a2074e6. The only local Java change removed the null branch
from NoteSearch.validateTopic. With it, 222 of 223 tests passed. A
missing topic raised NullPointerException instead of the documented
IllegalArgumentException. Mark the validator's input as potentially
missing and keep the public find and SearchNotes contracts non-null.
Cover direct calls independently of the typed request tests.

The new direct search regression failed alongside the existing
request test (222 of 224 passed). Both routes require the same exception.
Keep one conditional and annotate only the validation boundary.

All 224 tests now pass. The only Java system property read by
the application is user.home. It is a standard property key, but its
value determines where potentially private saves go. An empty or relative
value currently resolves under the working directory, which contradicts
the CLI's home-relative label. Keep the key private to SampleStudy,
resolve it on demand and disable checkpoints for an unusable home.
Retain in-memory study. Avoid a global constants class, environment
fallback or cached absolute path. Add regression cases before editing.

The original save resolver failed all five unusable-home cases.
The absolute-home case passed (225 of 230). Require an absolute path,
translate invalid path syntax to an unavailable configuration, and use
the existing no-checkpoint CLI path. The user also clarified that the
non-null annotation must remain on NoteSearch and explicit null
handling should be removed. This supersedes the earlier exception
decision. Update that contract separately after the home tests.

All 230 tests passed with the home resolver. Next apply the
clarified search contract using the existing required-text rule.
Null is outside the annotated API. Keep checks for blank inputs at
both independent entry points, including before directory access.

All 230 passed with the requested non-null search API and the
common blank check. The preliminary nullable change was superseded
before publication. Search requests and direct lookups retain
IllegalArgumentException for blanks. Invalid null calls now reach
String.isBlank and can throw NullPointerException.

Move the filesystem expectation out of the CLI notice test. The new
sample tests already check the actual home and directory name, while
the CLI test needs an independent expectation for the displayed label.
Keep one test owner for changing system properties.

All 230 passed after separating the tests. Four JVM launches in
a disposable working directory confirmed that empty, blank and relative
homes leave history available and create no save directory. An absolute
home wrote the named checkpoint. The scan found no duplicate production
windows of 40 tokens. The independent StudyReader test examples remain.

The literal review covered application startup, CLI grammar and labels,
Markdown parsing, storage, checkpoints, tests and build scripts. Keep
the digest algorithm beside its persisted view width because a change
would invalidate old saves. Keep unrelated 32-byte protocol fields and
the two question limits separately named. Temporary filename fragments
are local arguments to one operation. Grammar arities and array indices
are visible at parsing sites. No global constants holder is needed.

Clean Java 25 build passed 230 after naming the fixed checkpoint
algorithm. Next confirm CRLF, binary signatures, both save versions and
the final source and documentation diff.

The CRLF suite passed 230 with zero skips. Lint, package checks
and two-way save checks passed. The API script referenced the removed
review checkout through a relative parent path and javap received no
classes. Rerun against the direct path to the compiled 66259ad baseline.

The rerun confirmed that saveDirectoryLabel is the only removed
public signature. CLI transcripts and v1/v2 samples match 66259ad,
and the isolated home checks passed again. The user authorized a
merge of PR #31 after final verification. See the PR for the merge
receipt. Next product review remains the lifecycle walkthrough.

## Documentation reconciliation

The local `docs/reconcile-pr-31` review checked 162 local links and
anchors in implementation and 77 in planning. Both Markdown diffs
passed whitespace checks. No code changed or tests ran during this
pass. The test totals above refer to the earlier Java verification.
