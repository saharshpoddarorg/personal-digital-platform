# Integrated refactoring · 2026-12-17

Authorized in one pass with cohesive commits and a single PR to main.
Integrate the primary refactoring and the guided tree based on #24.
[Review](2026-12-17-post-refactoring-review.md). Keep main record patterns
and v1 saves compatible. No merge of the resulting PR is authorized.

First reproduce the changing-reader pause and measure repeated reads. Check
a retained request again at the end of validation. A first-read cache alone
would miss the observed change. Keep results local to one operation.

Initial run failed the repeated-read assertion (31 instead of 12). A draft introduced an extra full-version read and hid the history-only race. Reproduce with a live objective instead.

All three regression tests now fail on the baseline. Use a fresh verification scope on each decode and a final read per distinct retained request. History-only visits still check their own subject.

167 passed. Ten repeated lookups now take two additional verification reads on pause and two on restore. Next normalize bare relative directories, reject roots and distinguish publication from a subsequent cleanup failure. Test cleanup with a package-local deletion callback.

169 passed including bare relative path, root rejection, successful publication with cleanup warning and suppressed cleanup error. Next decode v1 bytes without callbacks. Validate malformed fields before resolving sources. Pin visit wire labels independently of enum names and use a fixed fixture.

169 passed after decoding into SavedStudy and moving live reconstruction to CheckpointSource. Next verify a frozen v1 fixture, short digests and malformed fields without any source.

172 passed, including a fixed v1 search payload, invalid visit and short digest. Original and revised sample executables reopened each other's byte-identical saves. Next bind the sample root and workflow at launch, remove saves from RecapCliSource and replace the shared boolean dispatcher with separate actions. Keep the old exit and retry policies.

An intermediate build failed while updating annotated launch signatures. Finish all launch, harness and loop call sites before running tests again.

172 passed with the sample launcher deriving both lookup and save scope from one root. Source and saves are now separate. Next remove the revision notice cycle, separate heading range from exercise size and keep draft messaging accurate.

172 passed after separating notices and exercise policy. The draft notice now describes explicit disk saves for sample runs. Next preserve the three-component public RecapNote, including its equality and printed form, while reading questions in the same storage call. Keep NoteFound unchanged for existing Java callers.

173 passed including a Java record pattern compiled against the three-field recap. StudyReader supplies optional questions with a single read. Ordinary callers use the original API. View equality includes questions, draft comparison remains recap-only. Next verify old clients and inspect the integrated tree.

The main client compiled and ran both as old bytecode and after recompilation. MarkdownNoteRepository inherits read from StudyReader, so a declared-method listing alone omits that inherited method. Compiled package graph has no cycle. Only the intentional StudyFrame and RecapView owner pair remains. Add tests for failure classification and final denial.

A type-use annotation on a qualified nested type failed compilation. Import Visit explicitly. Keep immutable version values and one shared conversion for v1 digests.

175 passed with the final access denial and faulty reader tests. Proceed to the integrated full build, CRLF and original-version compatibility checks.

## Integrated verification · 2026-12-18

Merged the guided branch into codex/recap-refactoring-review at fc08b7f.
Resolved overlapping command, session and documentation edits against the
tested guided implementation. Preserved both review histories. The tree at
370b800 matches the tested Java sources. The clean Java 25 build and
simulated CRLF run each passed all 175 tests with zero skipped. The old
client ran again. Version 1 bytes and bidirectional restore matched again.

Keep the codec and saved values package-private beside their only caller.
Moving them to storage.study would expose the CLI save schema across
packages. Storage owns private file operations. Revisit if another client
needs the format. The only mutually dependent top-level types in the
compiled graph are RecapView and its StudyFrame hierarchy. No package cycles.
Reviewed the [first pass](2026-12-17-refactoring-review.md) and
[guided findings](2026-12-17-post-refactoring-review.md) against the result.

Published a8c159a on codex/recap-refactoring-review. The connector returned
403, so the CLI checked for duplicates and opened [PR #25](https://github.com/saharshpoddarorg/personal-digital-platform/pull/25) against main.
Verified open. The next step is PR review and a personal trial of stale
recovery and manual deletion. Retention policy remains open.
