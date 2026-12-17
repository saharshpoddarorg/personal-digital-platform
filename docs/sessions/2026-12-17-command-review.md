# Command parsing and text output review · 2026-12-17

Review only, against 16a4250. The user favors host-driven line endings and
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
