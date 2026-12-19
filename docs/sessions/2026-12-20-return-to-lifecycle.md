# Return to iteration 002 · 2026-12-20

Implementation
[#27](https://github.com/saharshpoddarorg/personal-digital-platform/pull/27)
added the lifecycle trial. [#28](https://github.com/saharshpoddarorg/personal-digital-platform/pull/28)
and [#29](https://github.com/saharshpoddarorg/personal-digital-platform/pull/29)
clarified persistence and separated study operations from the CLI.
Verified main at 6ce579f and planning main at 48b4f9a with no open PRs
or drafts. The [final Java review](2026-12-19-validation.md#final-architecture-review)
records the earlier 220-test runs. The post-merge clean build also passed
220 tests. The personal review of the trial remains open.

## First unfinished review

Start with [completion and abandonment](../../README.md#compare-completion-and-abandonment).
Pause exits the process. Restore the same sample save in separate runs
to compare both outcomes. Then try the [nested exercise](../../README.md#try-returning-to-an-outer-question).

| Situation | Current behavior | Question for the walkthrough |
|---|---|---|
| Finish the exercise | The note returns and the session stays open | Is the distinction between finishing and closing clear? |
| Restore a save, then confirm completion or abandonment | Both discard live work, leave an outcome and preserve earlier saves | Is a prior save enough or would a separate read-only archive help? |
| Change only the nested note | Strict restore refuses. Outer recovery can branch at the verified parent | Is it clear what the branch omits? |
| Change the source of a retained draft | Outer recovery refuses to carry a stale draft | Would a separate review or explicit discard option help? |

**Proposed** — keep closing explicit and preserve strict restore while
reviewing the examples. Automatic archiving would retain answers and drafts
without a separate choice. Silent discard during recovery could lose work.
The 30-day reminder, suggestion frequency, IDE launch and personal review
remain open. No archive, learning history or new implementation is approved.

## Java follow-up

**Update after #31** — the [merged review](2026-12-20-display-labels.md#merged-baseline)
supersedes the earlier null-topic exception and inline property-key
decisions below. The lifecycle questions remain open.

**Accepted preference** — keep readable chains on one line through
column 121. This supersedes mandatory line breaks in #29. See the
[layout guide](../java-conventions.md#layout-and-tests).

**Proposed** — use `TextPreconditions.requireNonBlank` for the current
`TextChecks` helper. It enforces an input contract and returns the
unchanged string. A new wrapper type would change public signatures.
The name is undecided. Revisit whether a separate helper is useful if
its callers stop sharing the same exception and whitespace rules.

Reviewed nine explicit null checks. Five in RecapWorkflow protect the
selected reference, stored result, search service, captured reader and
request before unsupported-mode handling. Two in StudySource guard stored
collaborators. The others guard a draft origin and prevent a null closure
outcome from losing work. None duplicates a runtime annotation check.
Avoid extra guards before operations that already reject null.

Search topic checks can run twice through the workflow because the
repository also accepts direct calls. Likewise, decoding and live changes
can each receive untrusted text independently. Removing either boundary
would need a replacement guarantee. Keep the existing exception contracts.
Markdown trimming and skipping an empty suggestion have different purposes.

## Documentation verification

Checked the command sequence against the CLI and checkpoint tests.
Verified 178 local links and anchors in the implementation changes and
107 in planning. Markdown whitespace checks passed. The earlier build
results apply to the merged baseline. The walkthrough still needs personal
evaluation.

## Java review after formatting

The follow-up covers the user's local formatting and control flow, null
handling, enum ownership, duplication and sample constants. On the first
run 219 of 220 passed. Removing the null branch in NoteSearch changed the
documented exception for a missing topic. Preserve IllegalArgumentException
for both missing and blank searches. Keep whitespace-only changes separate
from the early returns. Recheck the suite before storage cleanup.

All 220 tests passed after retaining the topic contract. The remaining
nine explicit reference checks still guard storage, capture, early returns
or mutation. No further null removal is justified by compile-only annotations.

Formatting alone (4cefe3d) also passed 220 in an isolated checkout.
The six control-flow changes are in a2576e4. An exact 40-token scan
found no production copies and four test candidates. Manual review
found shorter repeated rules in StudyFileStore. Share the file mode
between creation and verification, validate size once per operation,
resolve a delete target once, and distinguish a cleanup warning after
publication from a failure before it. Keep separate directory and file
permissions. Test cleanup suppression and no-overwrite behavior.

All 220 passed after sharing the size rule, permission sets and
resolved read path. Try-with-resources cleans up once and automatically
suppresses cleanup errors when publication fails. Next cover changed
content and late denial during deletion as direct storage tests.

222 passed including both new deletion cases. Next share the
malformed checkpoint header and recurring CLI note fixtures. Leave
independent test setup in separate packages when tests check different
contracts.

All 222 passed after sharing fixtures. The scan exposed another
repeated setup in the new storage tests. Share the denial object and
callback per test instance. Keep the two independent StudyReader examples
local because one exercises public record patterns and the other assembles
a four-question source for command-level recovery.

222 passed after sharing denial setup. The final heuristic found
one independent test pair and no production copies. PMD CPD was not
installed. Keep nested public types such as RecapWorkflow.ExecutionMode
and StudyCheckpoints.RecoveryMode to preserve callers. Short names
like Outcome and Result need their owner. Keep CLI notices top-level
because several terminal components share them.

SampleStudy should distinguish the save directory name from a resolved
Path. Share the name across path resolution and display. Resolve the home
directory at call time. Keep the standard property key inline since it
has one unambiguous use. Next check the renamed constant and final build.

The clean Java 25 build passed all 222 with the sample name shared.
Next check CRLF, public signatures, save compatibility and the documented
lifecycle with isolated temporary storage.

The CRLF run passed all 222 tests with no skips. Java 25 lint was
clean. The package graph is acyclic, study remains independent of cli,
and all public signatures from 6ce579f are present. Sample v1/v2 bytes
and transcripts matched, including restore in both directions.

Five isolated processes ran the README example. Pause exited, each
closure started session 2 with a different outcome for session 1, the
save bytes stayed unchanged, restore returned the answer and draft,
and confirmed deletion removed the example. This verifies mechanics.
Personal evaluation of the retention choices remains the next step.
