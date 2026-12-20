# Three Gradle projects · 2026-12-20

**Authorized locally.** Implement the [first structure](../architecture/module-review.md#first-structure)
and review for regressions. Baselines are implementation 0e6dc70 and
planning c7cb540 after #35 and #25. No open reviews or intervening tree
changes. Keep prior uncommitted architecture notes. Local branches are
refactor/gradle-modules and docs/gradle-modules.

The engine must compile and test without the CLI, Markdown or checkpoint
classes. The read contracts must compile without the engine. A single
global interfaces project would pull in study state. The six-way split
would impose extra adapter boundaries without a second client. Keep
one root build, three conventional source trees and one executable.
Preserve Java packages, the original test cases and the repository
working directory used to identify sample saves. Keep the real-storage
StudyWorkflowEngineTest in app. First exercise app alone, then extract
notes and study, checking the build after each move.

**App step.** The source comparison found two empty legacy folders
only. No tracked source differences. The root build ran all 268 baseline
test identities from app. Both the installed personal-digital-platform
launcher and Gradle run accepted strategy followed by 2 and displayed
the original sample recap. Next isolate the four note contract packages.

**Notes step.** Seven notes tests and 261 app tests matched every
baseline case. Gradle aggregated both result sets in the root report.
Next extract the study packages and share the Mockito test resource.

**Study step.** The full build and installDist passed. All names matched
the 268-case baseline, distributed as notes 7, study 28 and app 233.
The installed lib folder contains app.jar, study.jar and notes.jar.
Next verify classpaths, filtered tests, launch paths and two-way saves.

**Focused test check.** An isolated study test run passed without app.
Root test with a RecapWorkflowTest filter failed on app because that
suite has no match. Preserve failure on misspelled names and verify
the owning project's filter. Avoid assigning a shared IDE source root
twice by copying the Mockito resource during Gradle test processing.

**Gradle verification.** The scoped :study:test filter passed. Both
test and clean build installDist with --rerun-tasks matched the same
268 test identities without skips, errors or failures. Notes compiles
with only annotations, study adds notes and its test runtime has no app.
App runtime contains only notes and study as dependencies. Root run
with --explore and ref:strategy-pattern.md located the sample. Next
check installed command parity and cross-version recovery.

**Compatibility.** Compared every production and test Java file with a
fresh archive of 0e6dc70. All 179 match byte for byte. Both test resource
outputs match the original proxy configuration. No production JAR includes
Mockito. With temporary homes, the installed launcher and baseline JAR gave
identical status, stdout and stderr for revision and reveal, missing restore,
unavailable mode, invalid switch and numbered search. Each restored the
other's paused enhancement with its original review ID and text. Next
check moved source links and the complete file diff.

**Final review.** With Java 25.0.5 and Gradle 9.9.4, run from the root:

```sh
./gradlew --offline clean verifyToolchain build installDist --rerun-tasks --warning-mode all
./gradlew --offline :study:test --tests '*RecapWorkflowTest' --rerun-tasks
./gradlew --offline test --rerun-tasks
./gradlew --offline testAggregateTestReport
```

Each passed using cached dependencies. Both full runs matched the
baseline. The combined HTML shows 233, 28 and 7 cases. The ZIP contains
both launch scripts and only the three project JARs. The diff accounts
for all 180 original source and resource paths, with no production
package split across projects. Both architecture tables link all 179
Java files once each. Local Markdown links and whitespace checks passed
in both repositories. No application regression found.

**Handoff.** Use the installed distribution for external launchers and
qualify focused test commands by project. IntelliJ import and Windows
execution remain unverified. Keep further
adapter isolation deferred until another consumer needs it.

## Publication review

The user authorized commits, pushes and two PRs for this migration.
Merge remains separate. Both main branches still match the baselines
above and the prior PR heads have identical trees to their merges.
The diff shows 180 exact moves. Recheck the clean build, baseline test
identities and launcher compatibility before publishing.

The publication rerun passed the clean build and independent test run
with all 268 baseline identities and no skips. The scoped test and
combined report passed. The installed command matched all five scenarios
and restored reviewed drafts both ways. Root run found the Strategy
sample. No Java content or behavior differences found. Keep the source
moves and build wiring together so the first commit builds on its own.

[Implementation #36](https://github.com/saharshpoddarorg/personal-digital-platform/pull/36)
and [planning #26](https://github.com/saharshpoddarorg/personal-digital-platform-planning/pull/26)
were opened against main. Commit `9d084be` contains the build and moves,
`0386549` the implementation guides and `697e99c` the planning rationale.
Review both branches before any separately authorized merge. Reconcile
the main trees and restart records after a change in PR status.

## Post-merge architecture review

On 2026-12-20, implementation #36 merged at `7794868` and planning #26
at `d472292`. The fetched main trees exactly matched the reviewed heads
`8331ca2` and `c9d29ff`. No open PRs remained. Both diffs passed whitespace
and relative link checks. No CI checks were reported. Before merging, the
clean build and separate full test run each matched all 268 baseline cases
without skips. The isolated study build ran no app tasks. Five launcher
comparisons and two-way restore passed. Windows and IDE checks remain open.

**Finding reproduced outside the suite.** With the merged notes and study
JARs, a temporary Java caller produced the following state.

```java
var sessions = new ExplorationSessions();
sessions.restoreOutcomes(Map.of(2, SessionOutcome.COMPLETED));
sessions.startNewSession();
// activeNumber() == 2, closedOutcome(2) == Optional[COMPLETED], switchTo(2) == false
```

[ExplorationSessions](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/session/ExplorationSessions.java#L38)
only rejects an outcome for the current active number. A future number can
therefore become both active and closed. This API predates the move.
[CheckpointReader](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/codec/CheckpointReader.java#L54)
derives numbers from the saved slots and rejects a closed active slot.
The ordinary restore path did not reproduce this problem.

**Proposed order, pending authorization**

1. Add a study regression test for the example. Validate the complete map
   against existing session numbers and the active number before mutation.
   Exercise zero, a future number, a mixed valid and invalid map with no
   partial update, and a valid closed session. Keep file format checks.
2. Make [StudyWorkflowEngine](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/StudyWorkflowEngine.java#L61)
   the entry point for confirmed lifecycle mutations. Start with restart.
   The CLI owns preview, confirmation and output. Study preserves the
   objective, clears temporary work and returns the result. Test denial,
   unsupported mode and unchanged sibling sessions with in-memory readers
   in study. Retain the real-file round trip in app. Extend to closing
   only after proving the first change.
3. Separate pause, management and recovery dialogue from
   [ExplorationCommands](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/ExplorationCommands.java#L141)
   into an app collaborator. Pass current sessions per operation. Return
   restored sessions to the single owner of bind. Test failed retry,
   successful restore followed by an answer and pause, access denial,
   and the successful save with a cleanup warning.
4. Add continuous verification of clean build, isolated study build and
   installed launcher sample lookup. Check the actual project dependency
   graph to catch a new reverse dependency. Avoid hard-coding test totals.

Keep the three projects. Additional adapter projects would leave the
session invariant and command ownership issues untouched. Revisit a
narrower publication access check when another target needs one. Further
adapter isolation still needs a concrete consumer. No code changed.
