# Iteration 001 — sample-note search to authored recap

The single-note sample flow is implemented through [#15](https://github.com/saharshpoddarorg/personal-digital-platform/pull/15).
Iteration 001 remains active for user review. The next discussion concerns what happens after a recap.

Current publication/session state belongs in [RESUME](../../RESUME.md).

## Goal and boundaries

Enter a topic, find sample Markdown notes, select one or provide another topic/reference,
and display existing authored recap material with its source. Use non-AI, read-only execution.
Sample fixtures are not a canonical vault. This experiment does not choose the product-wide source scope, metadata schema, ID format or future architecture.

## Behavior checklist

| Item | State | Observable evidence / next work |
|---|---|---|
| Search sample titles | Implemented and merged | `strategy` returns two notes; title matching ignores case and trims whitespace |
| Explain no matches vs invalid input vs technical failure | Implemented | Empty results, blank-input message and NoteAccessFailure paths exist; blocked file inspection reports a technical failure in #15 |
| Separate startup from terminal interaction | Implemented and merged | Application.createSampleWorkflow() wires the Markdown adapter into RecapWorkflow. The adapter is named MarkdownNoteRepository |
| Reproducible local build/run | Implemented and merged | Wrapper, version registry, toolchain checks and update helper; recorded smoke checks passed |
| Verify IDE source recognition/JVM/Application launch | Pending verification | Check current IntelliJ state; no duplicate modules needed merely to satisfy this checklist |
| Choose a numbered result | Merged, checked | Resolve the selected source-scoped reference; do not parse a display path |
| Other/free-text alternative | Merged, checked | Re-search another topic; do not force a numbered suggestion |
| Exact-reference validation | Merged, provisional ref: syntax | Validate an explicit reference; neither clarification route creates a note |
| Show authored recap and source | Merged, checked | Preserve authored content; missing material gets an explanation, never silent generation |
| Automated JUnit suite | Implemented and verified | [CLI regression tests](../../README.md#check-cli-selection-and-input-failures) cover selection, input termination, conversation retries, read errors and unavailable modes. [Validation](../sessions/2026-12-16-sync.md) |

## Acceptance examples for the completed slice

Checked locally in the [recap session](../sessions/2026-12-14-recap.md). IDE checks remain separate.

- `strategy` → two results → select one → its authored recap and source.
- Instead of selecting, enter another topic → a fresh search and new choices.
- Provide an exact reference → validate it; invalid/absent reference gets an explanation.
- No matches → explain and permit another topic.
- Matching note without recap → say what is missing and keep the note accessible.
- Unreadable source → technical failure, distinguish from no matches; do not silently use AI.
- Before/after fixture contents remain unchanged.

## Compare the two Strategy results

1. Enter `strategy` and choose `2`. The recap explains interchangeable algorithms.
   The Related material link sits outside the authored recap and is excluded.
2. Start again with `ref:strategy-pattern-java.md`. This is also choice `1` for
   the same search. Its source and recap are separate.
3. Compare stopping after step 1 with showing a reference or offering step 2
   interactively. Decide how to finish, what to do at EOF and what happens if
   the target disappears. Keep the current source visible in every option.

These are discussion prompts. No automatic link traversal, question generation,
AI executor, vault access or saved learning history was added.

## Decisions and reasons

| Status | Choice | Why / limits |
|---|---|---|
| Accepted for this increment | Java CLI and sample Markdown | Small executable behavior the user can understand; not a permanent Java-only product policy |
| Accepted for current setup | One Gradle project; versions in gradle.properties | Reproducible build with an installed JDK; no extra modules or placeholder tools |
| Accepted | Application owns explicit public main and wiring | Keeps startup separate from interaction; supersedes RecapCli owning main |
| Accepted | Search interface separates storage from CLI | RecapWorkflow uses NoteSearch; Markdown adapter owns files and translates I/O failures |
| Provisional | Source-scoped filename references | Opaque to callers; not durable note identity or a selected vault schema |
| Proposed | Selected-note-only recap for experiment | Exposes scope consequences cheaply; product default remains unresolved |
| Accepted | JUnit Jupiter via Gradle | Replaces the standalone CLI regression runner |
| Deferred | Additional modes, real vault and integrations | Require a concrete next increment/authorization, not empty frameworks |

## Evidence and review order

[Combined review](../sessions/2026-12-16-review.md) records the merged 17-case baseline and the 18th case merged in #15 for blocked file inspection.

Source: [RecapWorkflow](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/RecapWorkflow.java), [Application](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/Application.java),
[RecapCli](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/RecapCli.java),
[NoteSearch](../../notes/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/knowledge/search/NoteSearch.java),
[MarkdownNoteRepository](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/markdown/MarkdownNoteRepository.java).

Demonstrate the program first, then explain wiring → interaction → search/storage.
Review the increment together; do not require disconnected class-by-class approvals.
2026-12-16 checks: eight merged tests and nine additional cases passed in the [offline build](../sessions/2026-12-16-sync.md).

Historical 2026-12-14 publication checks: offline Gradle classes/run freshly compiled and returned both Strategy matches using Temurin 25.0.5. No JUnit tests ran. See [history](../history/implementation-checkpoints.md).

Planning traceability (private, access required): U03/U05/U24–U28, K10, L04, E06;
Decision 004; unresolved O12–O15. The requirement register carries detailed meaning.
No migration disposition is implied by this implementation overlap with old capabilities.
