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
