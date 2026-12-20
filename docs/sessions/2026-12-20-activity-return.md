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
