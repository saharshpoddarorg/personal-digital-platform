# Guided refactoring · 2026-12-17

> Historical snapshot. See the [integrated changes and verification](2026-12-17-integration.md) for current outcomes.

Local codex/guided-refactoring based on #24 at 25f8962, same tree as 8059ba2.
Neither #24 nor planning #18 reached main. No open PRs. Preserve the original
review checkout and its staged additions. No merge, commit or push authorized.

Port the tested command loop, session naming, mode dispatch and exit tests
to this tree. Preserve the first-command restore rule and retry on failure.
Keep lookup and nested revision on one path. Avoid merging branches.
The user delegated the fourth-question decision. Prefer the first three in
order for a bounded exercise over refusing an otherwise usable note. Keep
all questions for version checks. Verify cold restore before reorganizing I/O.

1. Port passed 157/157 Java 25 offline tests, no skips. Next reproduce the four-question failure with a real pause and restore using a custom reader.

2. Regression reproduced. One failure in 158 at GuidedRevision.java:33 for four questions. Select a bounded list from the note view for both entry points, preserving strict exercise construction and complete version data.

3. All 158 passed. Restoring question three succeeds and editing only question four blocks restore. Next replace the boolean checkpoint flag with separate pause and restore records. Keep retry after failed restore and prevent replacement of live work.

4. Explicit Pause and Restore records passed 159/159 including retry then refusal. Next move checkpoint copy to RecapCliMessages and distinguish checkpoint notices from stream routing. Keep the same terminal text.

5. CheckpointStatus and RecapCliMessages now own status and wording. All 159 passed. Before splitting the codec, compare real saves across versions with the same source path and isolated temporary homes. Preserve the v1 field order and checksums.

Baseline v1 comparison passed in both directions, including a draft, response, history and switched session. Split paired readers and writers by saved unit. Keep validation off-screen until the whole set is valid.

6. StudyCheckpointCodec has paired session, frame and visit methods. 159 tests and bidirectional v1 comparison passed. Next extract live source comparison from serialization, keeping checks before and after reads and final access verification.

7. CheckpointSource verifies history and complete snapshots. All 159 tests and v1 file comparisons passed. Next enforce the 1 MiB limit before each write. Test boundary sizes using legal fields, plus rejection without replacing live work.

8. The bounded output stream passed 161/161, including 1 MiB minus one, exactly 1 MiB and one byte over. Oversized pause leaves the live objective and publishes nothing. Next separate private file handling from the CLI. Keep the last access check immediately before publication and checksum validation before decoding.

9. StudyFileStore owns private file policy and publication. StudyCheckpoints owns the verified pause and restore sequence. 161 tests and cross-version checks passed. Next test cancellation at the publication boundary and bounded file reads, independently of session encoding.

10. 163/163 passed. Publication denial leaves no temp or published file. Oversized writes and reads fail. Next move the guided-only RevisionQuestion to recap beside the note contract. This changes an import for #24 callers and removes the recap/revision cycle. Keep main API imports and avoid compatibility wrappers.

11. 163/163 and version-1 comparison passed after moving RevisionQuestion. No recap import of revision remains. Next align the revision command owner and reduce duplicate checkpoint failure handling. Keep source denial fatal, ordinary errors retryable and user-visible messages unchanged.

12. Shared checkpoint handling and the same denial policy for refresh passed 163 tests and bidirectional v1 checks. Next align RevisionCommands naming, fix navigation terminology and update the code map.

13. RevisionCommands and its test now match ExplorationCommands. Navigation distinguishes a frame from a recap view. The README maps the checkpoint path. All 163 cases passed. Next verify package dependencies, API and final build.

Diff review found that extracting the store delayed name validation until after snapshot rechecks. Previously invalid names failed before any extra reads. Add a read-count regression and restore early rejection with one shared name policy.

14. One failure in 164. An invalid pause caused three source reads instead of one. Reuse store validation before building a save and keep it at the store boundary for direct callers.

15. Early validation fixed the read count. 164/164 and v1 comparisons passed. Final validation will check simulated CRLF, full build, package graph, links and the original staged work.

Simulated CRLF passed all 164 with no skips. Next verify public API and package graph, then run the build from the durable worktree.

Package import graph is acyclic. Local links and diff checks passed. Remaining validation is the build and a main API comparison.

Full Java 25 offline build passed 164 tests without failures or skips. The
same two-session example produced identical v1 bytes, terminal output and
restored responses in both directions against 25f8962. javap reported six
changed members inside package-private RecapCommand. Filtering nested
types by public enclosing type found no missing signatures among 104 checked
main members. This is a signature check only. RecapNote on the guided branch
has a fourth component, so record patterns, equality and printed form can
differ from main. Direct #24 callers need the new RevisionQuestion import.

## Handoff

Branch codex/guided-refactoring is local and has unstaged changes, including
untracked new files and both sides of renames. No commit, merge, push or PR.
Use git worktree list to find this checkout. The original staged additions
on codex/recap-refactoring-review remain separate. This tree already includes
the earlier pass adapted to guided revision. Avoid applying it a second time.

Next review the two-process pause example, stale-source refusal and explicit
file deletion before choosing a publication base. Keep suggestion frequency,
personal walkthrough and any main API moves deferred. Existing main names
stay available to avoid a gratuitous import migration.

### Final recovery check

In the durable sibling worktree, the version 1 comparison passed again.
A disposable home and copied notes verified that changing an inactive
source refused restore without showing the draft or response. Reverting
the test note reopened both. Removing only the disposable save prevented
subsequent restore. The technical walkthrough is complete. Personal review
of retention, deletion and the publication base remains open.
