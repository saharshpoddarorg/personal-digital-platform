# Activity return · 2026-12-20

Reconciled main through #32 and planning #22. Prior build passed 230 tests.
Keep the study and CLI separation. Verify cross-session revision return and
explicit draft omission without changing archive or learning policy.
Session selection now changes only on successful revision return. Outer recovery has an explicit draft omission path. Next test the original file and retained source guards.

A concurrent main update 6146bb5 removed runtime null checks. Reproduced
four failures after integration. Gradle does not enforce @NotNull at runtime.
Guard session closure before mutation, draft origin, selection, result and
request before mode dispatch. Keep the other constructor and comparison edits.

Both final Java 25 builds passed 234 tests, native and simulated CRLF.
Before the concurrent commit, seven isolated JVMs exercised the two closure
paths, direct return, stale draft omission, original save recovery and status
2 for both unavailable modes. New tests cover the command transitions.
No schema change. No archive added. Next compare whether a prior pause meets
the learner's needs and review a stale draft alongside an unchanged parent.

## Workflow engine

Before coding, verified #33 and planning #23 still open at the expected
heads and no newer main changes. Extract a shared typed dispatcher for
exploration lookups, revision and navigation. Verify independent Java
callers, exact return after restore, access denial and unavailable modes.
The Java engine now delegates typed requests to existing owners. Next route exploration through it and exercise the public API independently.
The existing 234 tests pass through the new dispatcher. Quick lookup
remains stateless. Next verify independent Java clients and access failures.

## Engine verification

238 tests passed with Java 25 in both the clean build and simulated CRLF run.
An independent Java caller restored the original comparison and visit list,
finished the exercise and returned to its note. Access denial blocked cached
navigation and response changes. Four separate JVMs verified nested return
and rejection of BOUNDED_AI and AGENT_LED with exit 2. Only NON_AI runs.
The checkpoint format and retention policy remain unchanged. The engine
covers lookup, revision, Back, new session, switch and direct resume.
Closure confirmation, refresh, drafts and persistence remain separate.
Next review these boundaries against a draft enhancement activity. Personal
closure comparison is still pending before any archive or retention change.

## Note enhancement • 2026-12-20

Before implementation, choose a reversible recap addition as the first enhancement. Reuse the one session draft so an explanation can become a proposal without copying text. Opening a preview adds a return point. Editing changes the shared draft, so every return to that proposal shows the latest edit. Back and resume retain it. Discard removes its return points and keeps visit history. Separate sessions can hold independent proposals.

Compare against the pinned recap. A preview grants no write permission. Applying changes later requires a fresh version check and explicit approval of the exact change. Defer multiple proposals per session, automatic suggestions and provider calls. Both AI modes must reject unsupported work before access. Verify nested return, changed sources, old saves and a restart with edits before review.

The first build exercised switching, discard and changed-source rejection. The previous unknown-header test reserved v3. Move its unsupported example to v4 and add a v3 guard against a preview with no draft. Explicit outer recovery without a draft drops dependent previews only after locating the enclosing question.

### Verified preview trial

Use `StudyActivity.Enhance` with an addition to start on a note or revision, or empty to reopen the session draft. `EditEnhancement` requires preview focus. The immutable view exposes the original recap and proposed addition separately. The CLI renders both, including a missing recap. A comparison is against the captured version. Use /recap then /refresh to check for drift. Exact restore still rejects a changed source.

Version 3 adds a preview marker pointing to the session draft and a title-only enhancement visit with the note request. The visit survives discard. Older layouts remain in use for histories without enhancement. No new retention policy. Exact return requires a successful pause and unchanged verified sources. Unsaved input and abandoned sessions are outside that guarantee.

Java 25 clean build and simulated CRLF each passed 244 tests. Separate packaged processes verified a question 2 answer across edit, pause, restore, resume and reopen. BOUNDED_AI and AGENT_LED each exited 2 without executing. Next review whether to surface a live difference directly beside the pinned comparison. Any future write needs a separately approved exact version and conflict handling.

## Review and approval trial · 2026-12-20

Implementation #33 at 8539a45 and planning #23 at 385b473 still match the local branches. Main remains 6146bb5 and a160035. No concurrent edits seen. Earlier stash left intact.

Apply only after the user reviews the displayed addition and explicitly approves that version. A second explicit action publishes a private Markdown copy. Overwriting a sample would invalidate other sessions and earlier snapshots. A copy preserves them and avoids conflating approval with a Git operation. Keep whole-note change detection through publication, including source sections outside the recap. Refuse stale versions and existing output names. Editing returns to a draft. Rejection retains text for amendment. Resume must restore the decision without replaying a write. Provider suggestions cannot bypass the same checks. Defer in-place writes, automated merging and a complete decision journal.

Decision state now belongs to the session draft. The v4 reader carries status, review ID and content version even while another activity is focused. Reuse earlier formats when no decisions remain. Next verify the Markdown copy adapter and CLI.

The first compile identified missing handling of the new transition in the CLI switch. Added the decision handler and explicit ID prompts. Approval alone has no file effect.

The CLI transition handler restored the green 244-test baseline. Sample publication uses the existing private no-overwrite store. Bind approval to a digest of source path, full original bytes and generated bytes. Parse the result and verify that only the displayed recap addition changed. Next test interrupted approval, stale IDs, source drift, denied access and no-clobber behavior.

249 tests passed after adding restart, rejection, stale version, missing recap, no-overwrite and malformed input cases. Added a mixed-session check, fixed stable decision identifiers in v4 and reused the CLI save directory label. Next verify both line-ending configurations and packaged runs.

### Trial verification

250 tests passed on Java 25 with normal and simulated CRLF separators. Six isolated JVM invocations exercised review, restore, approve, switch, restore, apply, resume question two, restore the applied state and reject both unavailable modes. Verified the exact copy bytes, 0600 permissions and unchanged original. No real user note or vault was used.

Try rejection then edit. The earlier ID cannot authorize that edit. A previous save is an independent snapshot and can still contain its original decision. No global revocation ledger exists. Copies outlive saves and require separate deletion. Revisit conflict handling, feedback history and copy management before wider use.
