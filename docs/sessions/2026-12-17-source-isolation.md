# Source isolation and a fresh start · 2026-12-17

Both previous PRs merged unchanged (#22 at e322d47 and planning #16 at adec2e0).
No concurrent edits or open PRs were visible. Keep the earlier stash intact.

Trial A and B in separate CLI invocations with independent access decisions.
Both expose the same note reference. Suspend B with its own draft. Deny A
before a cached action. Only B should continue. A source-wide check after input
prevents a cached switch from bypassing a changed decision. Check after lookup
before rendering too. Preserve existing sample behavior where there is no
external permission signal. No additional file read or implied OS permission
monitor. Keep the access decision separate from mode selection.

Next trial a fresh start under one learning objective. Explicitly confirm
discarding temporary content. Do not disturb other sessions or rewrite notes.

## Independent source check

The clean build passed 111 cases. RecapSourceIsolationTest pauses B mid-input,
revokes A before seven commands and resumes B. Both use one.md. A makes no
second read and B displays its own draft and history. Denial during a read also
suppresses the result. The new RecapCli.run overload accepts a BooleanSupplier.
This synchronous check is caller-supplied. The sample app still relies on
filesystem failures. Restore became restoreSnapshot and the draft comparison
now names the same-note condition. Neither method re-reads the source.

## Fresh-start example to implement

Use /objective Compare strategies, draft a line and open another session.
Switch back. /restart previews the loss. Only /restart confirm replaces the
active session in its numbered slot, retaining its objective label. Clear all
visits, navigation, results and the draft together. /new remains independent.

## Verification

Java 25 and Gradle 9.9.4 offline clean build and simulated CRLF run each
passed all 121 cases. The packaged example retained session 1's objective,
cleared its history and draft and preserved session 2's draft. Sample bytes
were unchanged. Missing or incorrect confirmation preserved choices. Quick
lookup still treats these actions as topics. Revocation tests include the
objective and restart actions. This is logical replacement in memory, with
no promise of secure erasure or recovery after exit.

Next review the independent source and fresh-start examples. Try one optional
deterministic suggestion with a reason and dismissal before adding persistence.

## Optional recap suggestion · 2026-12-17

Both drafts remain open with matching heads. Try selecting an authored recap
in exploration. Offer an explanation exercise only when there is room for a
draft. Display a reason and let the learner use /draft or continue. Lookups,
Back, refresh and switches should not all share a suggestion trigger. Use an
explicit selection as the trigger and keep quick lookup quiet. /suggestions off
dismisses these hints across this invocation, including restarts. /suggestions on
opts back in for the next selection. No saved preference or new note access.
Next test dismissal, no automatic actions, and expiry after navigation.

Initial run passed 125 of 126. An added expectation incorrectly required a
suggestion for the missing/failed refresh fixture. Its note has no authored
recap. Correct the expectation to zero and retain the independent changed-note
test for one suggestion on the original selection.

The clean build and simulated CRLF rerun each passed 126 cases with no skips.
The packaged walkthrough showed two hints around an off/on interval, left
quick lookup quiet and preserved fixture bytes. Review whether a repeat
selection should suggest again. Next compare one skippable authored question
with the free-form exercise. Do not infer a saved attempt from either.
