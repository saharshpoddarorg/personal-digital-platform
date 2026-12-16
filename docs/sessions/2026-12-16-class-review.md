# 2026-12-16 · Java class review

Initial review. The working tree was clean at `d1a401c` on `codex/recap-refresh`.
[Implementation #20](https://github.com/saharshpoddarorg/personal-digital-platform/pull/20)
was an open draft. [Planning #14](https://github.com/saharshpoddarorg/personal-digital-platform-planning/pull/14)
had merged. Inspected all 16 production and five test files. The offline
Java 25 build reran all tasks and passed all 43 tests without skips.

## Choice state

In exploration, try `strategy → Other → /refresh → 2 → /history`. With unchanged
results the last entry was Search: 2. Omitting Other opened the general Strategy
note. A temporary two-note source confirmed that a changed refresh re-enabled
numbering, but unchanged and failed refreshes left the topic prompt.

RecapInput clears displayedMatches on Other while RecapNavigation retains the
search. RecapCli only restores choices when a result is displayed again.
**Initial proposal** — treat Other as a one-line override for numeric topics. Keep the
active view authoritative for the next prompt after navigation. First test
all three refresh outcomes plus direct Other → 2 and Other → /history → 2.
The follow-up below records approval and verification.

## Test portability

A CLI probe with the JVM line separator set to CRLF produced CRLF between
history lines. RecapConversationTest expects LF at lines 41 and 43. In an isolated checkout with the test JVM line separator set to CRLF,
16 of 17 conversation cases passed. The three-session case failed at line 41.
**Initial proposal** — compare terminal lines with String.lines() or join expected
lines with System.lineSeparator(). Retain intentional LF in authored content.

## Refactoring order

1. Settle the Other interaction and cover it before changing state ownership.
   Keep quick lookup behavior intact. Avoid separate copies of the current
   view in RecapInput and RecapNavigation.
2. Move snapshot status wording from RecapOutput to RecapCliMessages and
   session/history layout to a formatter. Keep stream routing in RecapOutput.
3. Pair requests with displayable results in RecapNavigation. The current
   visit method permits a SearchNotes request paired with NoteFound. No
   current workflow path produced that pair. Use exhaustive result handling
   to flag new result variants at compile time.
4. Keep the existing workflow contracts, parser and Markdown split. Consider
   direct tests for list copying, blank recap sections and title fallback.
   The repository reads full files for title search. Profile before changing
   the file read policy, which also determines when invalid UTF-8 is detected.

The initial review made no Java changes. The following work supersedes its pending implementation steps.


## Authorized follow-up

The user approved the reviewed refactoring, tests, cohesive commits, push and
draft #20 update. Keep the separate unstaged NoteReference null behavior edit
out of the PR. No merge. The class review above is the pre-change assessment.
Start with portable terminal assertions and reproduce the choice failure.
Use a one-line Other override. Keep the active search authoritative after
navigation. Quick lookup still stops at its first note. Broader runtime
validation and storage optimizations remain separate discussions.

The 17 conversation tests passed with CRLF after changing only the two terminal assertions (`4eabee3`). Authored content retains LF. Next exercise Other with navigation and refresh.

Before the fix, seven of 36 selected CLI cases failed. The old input cleared choices for history, session listing, unchanged or failed refresh, invalid session, unknown reference and blank input. Apply the override only to the next line.

All 52 tests passed after the one-line fix (`f5cf6c1`). Next remove the
duplicate list from RecapInput. Use one conversation per run and a sealed
view with two typed records so a snapshot cannot pair a search with a note.
Keep quick lookup lightweight and avoid retaining previous results there.

The initial conversation extraction passed the 52-test suite. Refine the
shared presentation path and check the snapshot invariants directly before
committing. Keep exit status mapping in RecapCli.

All 55 tests passed with typed views and direct session/navigation coverage (`65c7032`). Next store lightweight visit data, keeping display labels and layout out of navigation and stream handling.

The first presentation compilation failed because a type-use annotation preceded the qualifier on RecapNavigation.Visit. Import the nested type directly and rerun.

Importing Visit directly fixed compilation. The 55 tests passed after moving labels, history layout and status text out of navigation and output (`1d05cdc`). Next exercise workflow ownership and fixture parsing directly.

The workflow and Markdown additions (`a6d70df`) brought the passing suite to
67 tests. Verify the exact committed sources in an isolated export under
both normal and CRLF terminal line endings before publication.

## Verification on the PR sources

An isolated export at `a6d70df` excluded the separate local edit. The Java 25
offline build reran all tasks. All 67 tests passed without skips, then all
67 passed with the test JVM line separator set to CRLF. This simulates line
endings on macOS. No Windows environment was used. The normal lookup,
switching between Strategy and Memory, and both Other → /history → 2 and
Other → /refresh → 2 selected the expected source. See the
[type conventions](../java-conventions.md#choosing-a-java-type).

Review draft #20 before merging. The next product discussion is interrupted
drafts. No persistence decision or runtime null policy change was made.

## Single responsibility review

The user requested a class-level and method-level review and fixes as part
of #20. Startup option parsing currently lives with interaction syntax.
RecapConversation.run nests workflow result handling inside navigation
dispatch. RecapInput mixes prompt handling with retries. Split these where
they have different reasons to change. Preserve the two local CLI layout
edits and keep the pre-existing NoteReference change separate. Check the
transcripts against the reviewed baseline before publication.

All 74 cases passed at `62b53a3`, including seven focused startup checks. Next separate reading one command from retries, and separate processing submitted requests from exploration actions. Keep the result-to-format choice with the formatter.

All 74 cases passed with the navigation loop separated from ordinary
submissions. RecapExploration handles snapshot changes and recovery, while
RecapResultFormatter selects the layout. RecapInput now retries around one
prompt/read attempt. Next narrow the parser and formatter entry points
and compare old and new command transcripts.

All 74 tests passed at `31281ec` with private parser and formatter helpers. Next compare clean exports with the prior PR head `39a5aef` and rerun the full normal and CRLF suites.

The class-level split keeps startup flags in RecapOptions, interactive grammar
in RecapCommandSyntax, ordinary submissions in RecapConversation and session
actions in RecapExploration. At method level, nextRequest consumes navigation
until submission or exit. refresh handles the read and applyRefresh handles
the result. RecapInput and RecapResultFormatter keep their internal steps
private. See the [review checks](../java-conventions.md#single-responsibility).

Keep mode dispatch and unsupported-mode handling together in RecapWorkflow.
Keep Markdown headings in MarkdownNote and directory policy in the repository.
The search and read contracts already separate callers from storage. Further
interfaces or per-command classes would add indirection without a new policy.

On a clean export at `31281ec`, all 74 cases passed with zero skips in the
offline build and again with CRLF simulated on the test JVM. Compared 30
invocations with a clean export of `39a5aef`. Exit status, stdout and stderr
matched byte for byte across startup, quick lookup, invalid input, Other,
session switching, Back, history and refresh. The separate local NoteReference
edit was excluded. Review the updated draft before any merge.

## Final local change review

The user requested review, cohesive commits and a PR update for all remaining
local work. This supersedes the exclusion of the NoteReference edit above.
The local change removed the null branch from the blank check. Make its
NullPointerException explicit using Objects.requireNonNull, consistent with
SelectNote. Preserve IllegalArgumentException for blank text and preserve
nonblank references exactly. The compile-only annotation does not enforce
this at runtime. No project-wide validation change or merge is implied.

At `404f763` the offline build passed all 80 tests with no skips. A blank CLI reference produced a retry and the next valid reference opened the Strategy recap. All 80 cases passed again with CRLF simulated on the test JVM.
This completes the local change review. Review #20 before a separate merge decision.

**Accepted follow-up** at `101d244`. The user flagged the redundant guard
and IntelliJ's warning on an explicit null comparison. This supersedes the
choice of `Objects.requireNonNull` above. Keep `@NotNull` for static analysis.
Calling `value.isBlank()` immediately rejects null with the same exception
type. The JVM supplies the message. Blank input still raises
`IllegalArgumentException`. All 80 tests passed in the offline Java 25 build
and again with simulated CRLF, including all six reference cases.
