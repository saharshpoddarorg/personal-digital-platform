# Required text and Java visibility · 2026-12-19

Review on PR #29 at db7b1d0. Both default branches match the package
review. Preserve the pre-existing local RecapWorkflow formatting edit.

The Java API can accept an empty objective, but the checkpoint format
uses an empty field for no objective. A pause can silently lose the value.
An empty draft can also be created without going through the CLI.
Exercise these cases before changing validation. Reject missing required
content at creation and check saved data during parsing. Preserve spaces
around valid input and absent optional values.

For a required non-null string, share the check for blank text. Keep the
existing null contract for search topics and the parser's diagnostic
mapping. Markdown trimming and suggestion eligibility are separate rules.
Check actual callers before changing visibility. No blanket public access.

All six new cases failed on empty, space-only and Unicode whitespace
objectives and drafts. Add a single required-text precondition returning
the original string. Reuse it at the checkpoint input boundary, where
an invalid field must surface as IOException rather than an unchecked
exception during restoration.

208 passed including malformed saved objectives. Next share the same
required-text rule across identifiers, authored questions and responses.
Use one response validator on both live answers and restored positions.
Keep NoteSearch.validateTopic as the single owner of its null-or-blank
IllegalArgumentException contract.

211 passed across required text and existing nullable search behavior.
The visibility scan found that only ExplorationSessions calls isClosed.
Other apparent omissions included package collaborators, implicit record
constructors and test injection points. Narrow the closure check and fail
before mutating a session if the supplied outcome is null. Draft rendering
also requires a real note, so reject a null origin at construction.

213 passed after narrowing isClosed and verifying null closure cannot
discard work. Exercise both malformed stored fields using explicit bytes
so an offset change cannot make the test pass for a different reason.
Preserve concurrent formatting in ExplorationCommands as well.

Clean build and simulated CRLF passed all 214 tests with zero skips.
Java 25 javac -Xlint:all was clean. Checked compiled member references
and source uses. After narrowing isClosed, the remaining package methods
and constructors without other top-level production callers were the
RecapCli constructor and run overload used by RecapCliHarness, the
StudyFileStore cleanup injection constructor used by tests, and canonical
constructors of package-private records RecapOptions and SavedStudy.View.
Other package members had production callers. No package cycles. Compared
with f31dafd, prior public signatures and valid v1/v2 sample bytes, output
and two-way restore matched. Whitespace-only objectives or drafts from
non-CLI writers are now rejected during decoding. Empty objective fields
still mean absent. At the 214-test checkpoint the follow-up was local
after db7b1d0, alongside manual formatting edits.

## Null contract and chain formatting

The user requested cohesive commits including their manual formatting.
Gradle uses JetBrains annotations as compileOnly. An annotation alone
does not reject a null argument. Keep early guards when retaining a
reference, capturing a reader or preventing state mutation. The mode
passes directly to the immutable available-mode set. Test that null
is rejected before lookup. Keep the request check ahead of unsupported
mode handling. Follow the user's RecapWorkflow chain layout in both
production and test code.

216 passed after removing the duplicate mode guard. Null requests
and missing stored values still fail before use. Next format method
chains with leading dots, keeping the initial invocation on its line.
Compare Java syntax trees and compiled behavior to catch accidental edits.

All 216 tests passed after production formatting. The Java compiler
parsed identical syntax trees before and after breaking chains. Apply
the same rule to tests, then review nested expressions for readability.

216 passed after test formatting. Compiler syntax trees matched for
both source sets. Next name intermediate values where several nested
chains share a line or repeat the same lookup. Isolate these edits from
whitespace-only commits.

The nested expression cleanup passed a clean Java 25 build with all
216 tests. The compiler scan found no inline chain continuations in
either source set. Next verify CRLF output, access and compatibility.

Simulated CRLF also passed 216 tests with no skips. Java 25 lint
was clean. Rechecked compiled callers, package cycles and public API
signatures. Both sample save versions matched main byte for byte,
including two-way restore and transcripts. PR #29 remained open at
db7b1d0. Next separate the tested changes into commits.

## Review handoff

PR #29 includes required text and session validation (f244092), the
mode guard and null contract tests (3944e3b), formatting including
the manual RecapWorkflow and ExplorationCommands changes (3ddcb68)
and simpler nested expressions (b9ed0c2). The formatting commit was
also checked for whitespace-only differences. At that checkpoint, merge
authorization was still pending.

## Final architecture review

The user authorized merging #29 after final checks and updating local
branches from main. The open head was 62fe0de on f31dafd, with no
outstanding review comments or CI runs. Rechecked dependency direction,
the public study API, revision snapshots, storage boundaries and
serializer callers. Keep separate widths for the two persisted digest
fields and fixed headers for compatibility.

A search cannot own a draft or a revision. History must also pair a
search with its topic and a note or revision with a selection. Full
restore checks these relationships after source reads, but listing and
partial recovery can bypass them. Reject impossible shapes at decode
time. Defer checks that need current note contents to the restorer so
a stale detour still permits recovery of a valid outer exercise.

All four new tests failed as expected (216 passed). Require a
note view for drafts and exercises and make Visit enforce the pairing
for both parsed and live history. Keep the source lookup for popped
visits, including searches.

All 220 tests passed with structural checks in place. Next isolate
the remaining nested lookup and navigation expressions in recovery and
session listing. Keep exact restore and partial recovery behavior intact.

The clean Java 25 build passed 220 tests. Inspection now exercises
the exact single-session recovery path. SavedStudy selects an open
session by its original number, avoiding a synthetic one-session save
that two modes immediately unpacked. Full restore still preserves all
session numbers. Next verify CRLF, dependency direction, public APIs
and v1/v2 interoperability against pre-merge main.

The regression fix is e8af1a4 and the recovery simplification is
d9e3f4b. Simulated CRLF passed 220 tests with zero skips. Java 25 lint
was clean. Checked package access, no package cycles, no study dependency
on cli, original public signatures and identical v1/v2 sample files and
transcripts. Both generations restored each other's saves. The accepted
merge scope covers #29 only. The lifecycle walkthrough remains deferred
to the next product discussion.
