# Architecture after #41 and #31 · 2026-12-21

[Work stack](work-stack.md) · [All 196 Java files](inventory-41.md) · [Verification](../sessions/2026-12-21-recovery-and-updates.md#merged-review)

Implementation 71742ca and planning c98e9dc contain the reviewed changes.
Both clean offline builds passed 304 tests with zero skips. Standalone study,
the launcher, maintenance fixtures and [main CI](https://github.com/saharshpoddarorg/personal-digital-platform/actions/runs/50761844600)
passed. The proposals below come from separate probes with temporary homes
and fictional notes. They extend the current contract. They are not merged fixes.

## Boundaries

Compared all tracked Java sources with JDK 25 class and API dependencies
and examined the control flow around failures, recovery, publication,
workflow transitions and dependency maintenance. Static references cannot
prove runtime behavior. The executable probes below cover specific scenarios.

| Project | Production / tests | Assessment |
| --- | --- | --- |
| notes | 13 / 2 | Reference, search, text, authored content and access contracts have no outgoing project edge. Keep the distinction between missing material, ordinary failure and denial. |
| study | 77 / 7 | Workflow, revision, recommendations, drafts and session state depend only on notes. Twenty of 32 cross-project edges occur in public signatures. Keep the API dependency. |
| app | 81 / 16 | Composition, CLI, Markdown, private files and checkpoint formats depend on study (199 edges) and notes (52). Keep storage and format policy here. |

The production graph has 848 compiled internal references and tests have
316. A source-name scan added seven potential production edges. Neither
graph showed a package cycle across 28 packages. The three Gradle projects
remain appropriate. A shared interface module or a fourth infrastructure
project would add build boundaries without resolving the failures below.

- Keep exhaustive activity and transition routing. Engine and presenter
  touch 54 and 41 internal types in the combined scan. Their switches make
  new cases visible at compile time. Error policy is split between the
  command loop, command handlers and output, which merits focused work.
- Markdown adapter construction is confined to SampleStudy in the app
  entry point and CLI group. RecapCliMessages still imports StudyFileStore
  and CheckpointFormat. Move limits and diagnostic data behind the
  checkpoint boundary as part of items 2–3.
- Preserve explicit enhancement approval, source version checks, exclusive
  publication and the separate copy. Narrow EnhancementTarget's dependency
  on StudySource to an access check if a second publisher needs it.
- Keep single-writer deletion and the documented external replacement
  limitation. No new archival or automatic retention policy is implied.
- Test command interpretation and terminal output through the CLI. Put
  the admission and validation matrix in engine and checkpoint tests so
  those rules can be verified independently of message wording.

## Proposed work in order

### 1. Preserve live exploration after ordinary lookup errors

Create good.md with a recap and broken.md containing invalid UTF-8 in a
temporary samples/notes directory. In exploration, open ref:good.md, enter
a draft, then select ref:broken.md or search for Good. In both runs the
process exited 1 before the queued draft display and pause. Selecting a
missing reference instead kept the draft and allowed pause. Search reads
titles from every Markdown file, so an unrelated malformed file suffices.

This matches the documented exit rule. Change it for interactive exploration
only. [RecapCommandLoop](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/RecapCommandLoop.java)
lets lookup failures reach RecapCli while refresh handles ordinary failures.
Give exploration one recovery policy using the existing typed access reason.
Keep the diagnostic, choices, history, siblings and drafts. Do not turn
a failed read into an empty result or skip unreadable search candidates.

Test both lookup forms followed by retry and successful pause. Preserve
fatal input failures, quick lookup exit 1 and path-free termination on
confirmed denial, including revocation during a read. Ensure a queued
command cannot expose cached content after denial. Update the CLI contract.

### 2. Report the blocker when a pause fails

Open a note, change its recap externally, refresh, start a second session,
set its objective and pause under a new valid name. The retained old view
correctly fails verification. The message advises using a new name. Duplicate
and malformed names produced the same message. Returning to session 1 and
popping both views permitted pause in this body-only example. This is a
diagnostic experiment, not a general instruction to discard work.

Extend typed limit handling with distinct stale-source, invalid-name,
name-in-use and storage outcomes. Have CheckpointRestorer retain the failing
slot during rebuild and final recheck. Preserve the original cause internally.
Expose a session number and safe action without revealing paths, titles or
answers. Test stale drafts, changed inactive frames, races at publication
and duplicate names. Keep fail-closed verification, no overwrite and no
implicit partial save. Keep confirmed denial distinct from all four.

### 3. Check permanent visit fields before appending

A 65,535-byte ASCII search followed by Back and a sibling pause succeeded.
65,536 ASCII bytes or 21,846 copies of the three-byte character 漢 failed
at pause. The topic was already in history. Back could not remove it.
An editable objective can be shortened but the history entry cannot.

Extend the checkpoint session factory with an optional visit admission
policy. Keep codec-specific modified UTF-8 sizing in app. Validate the
prospective request and subject before changing the path, history or draft.
Keep writer checks and memory-only behavior. Include NUL, supplementary
characters, exact boundaries, restored sessions, and title/reference cases.
Avoid serializing every session on each keystroke. Consider extracting the
shared factory here to remove the restorer/facade construction cycle.

### 4. Make aggregate size recovery actionable

1,024 searches of 512 ASCII characters, each followed by Back, blocked
pause even with an empty path. Each search stores the topic as request
and subject, so these strings alone reach 1 MiB before tags and lengths.
The CLI suggests reducing drafts, answers or objectives even when removing
all of those cannot help. This is separate from a single oversized field.

Use a counting output with the existing writer to attribute bytes to slots
and distinguish retained history from editable fields. Start with accurate
diagnostics and boundary tests across layouts. Then evaluate an explicit
save of a selected session under a new name, keeping the live set intact.
That requires a decision on numbering, retention and confirmation.
Defer wire-format changes, silent trimming and automatic splitting.

### 5. Refresh hosted build actions independently

Main CI reported Node 20 deprecation for checkout and setup-java v4 and
a setup-java maintenance warning. Review supported versions and pin reviewed
revisions in a tooling-only change. Verify cold and cached Linux builds,
wrapper validation, JDK selection, the updater fixtures and the installed
launcher. Keep SDKMAN local. The Gradle updater does not manage Actions.

### 6. Enforce the adapter boundary after the diagnostic changes

The current Gradle check detects project direction and package cycles.
A new direct CLI dependency on a concrete Markdown reader could remain
acyclic. After moving the diagnostic dependencies, add a narrow forbidden
edge check for CLI to concrete storage, keeping composition in SampleStudy.
Test with a disposable invalid import and a compiled edge. Retain the
existing project and cycle checks. Avoid a new architecture library solely
for this rule.
