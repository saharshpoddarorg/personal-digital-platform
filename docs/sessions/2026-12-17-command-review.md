# Command parsing and text output review · 2026-12-17

Initial review against 16a4250. See the verified outcome below. The user favors host-driven line endings and
focused text components. The following changes are proposed.

## Fixed commands with extra arguments

Run the packaged CLI with --explore and enter strategy, 2, /draft Example,
 /discard-draft now, /history and /draft. The draft survives, but the invalid
command triggers lookup, replaces the screen and appears in history as a search.
RecapCommandSyntax.parseCommand compares the whole line to each fixed command
before defaulting to a lookup. The same risk applies to /back extra.

Recognize a known exploration verb first, then validate its arguments. Reject
extra input for fixed commands without a lookup, navigation or history update.
Keep /draft with optional text and /switch with one unsigned ASCII number.
Preserve normal quick lookup and unrelated slash-prefixed topics. Test that
numbered choices survive invalid commands and that no source is accessed.

## Responsibilities

- RecapCommand would hold the typed outcomes now nested in RecapCommandSyntax.
  RecapConversation should dispatch these without depending on parsing details.
- RecapCommandParser would interpret a line using the current choices and mode.
  Keep invalid input and private numeric rules there. A selection accepts +1,
  while /switch +1 is invalid. RecapSessions still checks session existence.
- Keep shared tokens and reference formatting in a smaller RecapCommandSyntax.
  Protect whitespace after ref: and preserve the one-line Other rule in RecapInput.
  Avoid a shared string normalizer that would trim opaque identifiers.

## Native rendering

A test JVM with CRLF as its line separator produced LF after the authored
heading and between recap lines, then CRLF at the next prompt. This matches
the existing test. For uniform native output, join the heading and each
authored line with the host separator inside RecapResultFormatter. Keep
normalized LF inside MarkdownNote and preserve paragraph breaks. Update
the mixed-ending assertions deliberately and verify identical source bytes.
One output policy requires neither an enum nor formatter injection.

## Implementation follow-up · 2026-12-17

The user authorized the refactor and asked to review common text responsibilities.
The original private constructor prevented meaningless instances of a constants
holder. Two consumers now share real operations. Use immutable LineEndings
instances for native output and LF Markdown assembly. Keep the OS as the sole
CLI default. Support normalization without flattening blank lines or trailing
separators. Do not rewrite source files.

Separate typed commands, input interpretation and shared spellings. Before the
split, reproduce the malformed-action bug in tests. Preserve the deliberately
different number grammars and exact references. Check CLI and Markdown independently.

## Broader duplication review

The requested scope includes production code, test support and build tooling.
Malformed-action tests failed before the fix. After the parser and rendering
changes a clean offline build passed 100 tests. The first local test run also
had duplicate compiled files, so verification uses an isolated tracked export.
The next shared rules are one-based display and range checks for session and
note numbers, and terminal capture in both CLI test suites. Keep error handling
local because the two selections have different failure messages.

## Verified outcome on the review branch

- RecapCommand represents actions, RecapCommandParser checks input and
  RecapCommandSyntax shares spellings with help. All seven fixed actions now
  reject arguments in exploration. Overflow handling is shared. Signed choices,
  unsigned session numbers and opaque references retain separate semantics.
- NumberedChoices owns one-based bounds and ASCII labels. Session activation
  still checks against the live sessions. Selection uses the displayed snapshot.
  Visiting and restoring share display and draft warnings. Only visits append
  history. RecapCliMessages owns the remaining draft status messages.
- LineEndings is an immutable separator value. SYSTEM and LF changed from
  strings to objects during this draft. Callers can use separator() for a raw
  string. Instance operations join lines, create independent joiners and
  normalize CR, LF and CRLF. No mutable global setting or OS detection.
  A record allows the host and LF values to compare equal on Unix. An enum
  would give them distinct identities. There is no request for wrapping or
  configurable output, so neither a wrapper hierarchy nor StringUtils helps.
- Reviewed the workflow, search and storage paths. Preserve early CLI mode
  rejection and direct workflow checks because either caller can enter alone.
  Keep regular-file checks shared, but resolve a reference before inspecting
  its attributes so unrelated inaccessible files cannot block that lookup.
  Topic matching folds case, while references preserve whitespace and case.
- RecapCliHarness captures independent runs against real and mock readers.
  A shared changed-note fixture removes the repeated setup. The version
  registry now owns SHA-256 syntax for pinned and fetched checksums.
  run_project_gradle shares the flags. The two wrapper generations intentionally
  run under the bootstrap and requested versions respectively.

Compared 8e6fdf5 with the staged sources. A local scan counted repeated windows
of four trimmed code lines, skipping blanks, comments, annotations, standalone
braces, imports and packages. One repeated window in RecapCliTest fell to zero.
Scope after changes was 26 production and 12 test Java files, four Gradle
scripts and one Bash script. Generated wrapper launchers were excluded. This
heuristic misses renamed or structurally similar code and is no coverage claim.

Java 25 and Gradle 9.9.4 offline clean build and simulated CRLF test rerun
each passed 100 cases with none skipped. Packaged CLI smoke checks with LF
and CRLF verified uniform output, draft recovery after invalid discard and
unchanged fixture bytes. Bash syntax and a stub launcher verified both script
paths in a directory with spaces. No live upgrades or IntelliJ run.
Next review what may remain visible when access expires before adding storage.
