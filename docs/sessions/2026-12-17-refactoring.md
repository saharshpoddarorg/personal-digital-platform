# Incremental refactoring · 2026-12-17

> Historical snapshot. See the [integrated changes and verification](2026-12-17-integration.md) for current outcomes.

Authorized locally, one small change with explanation and tests at a time.
No publication. Branch `codex/recap-refactoring-review` from main 6fc3e30.
Live tips unchanged, no open PRs. See the [review](2026-12-17-refactoring-review.md)
for alternatives, guided-only failures and deferred decisions. The review's
earlier documentation-only scope is superseded for behavior-preserving work.

## Session ownership

Switching to session 2 selects one exploration. Its draft, objective and
navigation belong to that session. RecapCliSession could also mean the whole
terminal run. Rename it ExplorationSession and then name its owning collection
ExplorationSessions. Keep package access so a rename needs no public API
migration. Leave the guided tree separate. Test each change against the 126
main cases, then compare real command transcripts with the baseline.

1. ExplorationSession and callers renamed. Java 25 offline Gradle rerun passed 126/126 with zero skips.

2. ExplorationSessions, its test, callers and active documentation renamed. All 126 tests passed with zero skips. The next step distinguishes the current view from retained history after Back.

3. Renamed currentVisit, currentVisitsBySession, currentChoices and displaySnapshot. All 126 tests passed without skips. Twelve CLI comparisons matched the original stdout, stderr and status including switching, Back and restart. Next remove the one-entry mode map and private handler. A second implementation would justify revisiting dispatch. Keep the public methods and reject unsupported modes before storage access.

4. RecapWorkflow now uses one immutable set and a direct request switch. All 126 tests passed without skips, including no interactions with storage for unsupported modes. The same 12 CLI comparisons passed.

5. Plan one command loop. The old nextRequest could switch sessions and refresh before returning. Separate lookup, exit and exploration commands so the compiler checks dispatch and exploration operations can be private. Keep malformed /done input retryable, EOF and Done independent of access, and check every other command after input.

   Verification — All 126 tests passed without skips and 12 transcripts matched. Diff review found the pre-dispatch access check in both branches. Pin exit behavior with tests before centralizing it.

6. Added exit cases with a permission callback that fails on invocation. EOF and /done both passed, 128/128 total with zero skips.

7. One pre-dispatch check now covers every non-exit command. Post-read access checks remain in RecapCliSource. All 128 cases and 12 CLI comparisons passed.

8. Renamed RecapCommandLoop and its test to reflect the single loop. All 128 tests passed without skips.

9. ExplorationCommands now owns dispatch and its individual operations are private. All 128 tests passed without skips. The parser tests cover much more than numbered selection.

10. RecapCommandParserTest passed with all 128 cases. Group draft and suggestion scenarios in JUnit nested classes to reuse the same temporary directory setup without duplicating a fixture or adding inheritance.

11. JUnit Drafts and Suggestions groups each contain four scenarios. All 128 tests passed without skips.

Simulated CRLF in the Gradle test JVM with a temporary init script. All 128 passed without skips.

Full offline build passed 128/128 plus all 12 baseline CLI comparisons. Link check found a review reference to the old conversation filename. Pin historical source links to the reviewed main commit.

## Handoff

The review now links to the original sources at 6fc3e30. The active README
and Java conventions follow the new names. All changes are local and
unstaged. Git shows old names deleted and their replacements untracked.
Include both sides and both session records in any authorized publication.

Next compare guided revision callers with the renamed classes before any
integration. In particular the checkpoint uses live sessions and the guided
conversation adds pause and restore. The fourth-question policy and public
package moves remain open. Preserve the personal walkthrough, suggestion
frequency, stale-source and save deletion reviews. No guided changes, commits,
pushes, merges, installations or IDE changes.
