# personal-digital-platform

**Resume** restores the [current handoff](RESUME.md). **PDP logout**
runs the [two-repository checkpoint routine](.agents/skills/pdp-logout/SKILL.md). Add “commit, push
and open paired PRs” to request publication. Merge is separate.

Personal Digital Platform — incremental development, starting with PKM and learning.

## Returning after a break

Read [START-HERE.md](START-HERE.md), then [RESUME.md](RESUME.md) and the [iteration checklist](docs/iterations/iteration-002.md). The [continuity protocol](docs/continuity.md) records how to preserve useful discussions and decisions.

## Build and run the recap experiment

One Gradle application project. [gradle.properties](gradle.properties) is the
central version registry for its tools and dependencies. The wrapper pins Gradle;
the Java toolchain selects the configured Java major version. A matching installed
JDK is required; no JDK download resolver is configured.
The wrapper downloads its checksum-verified distribution on first use. Gradle also
downloads JetBrains Annotations from Maven Central on the first compilation.
After the first successful build, the same build can run offline. This compile-only dependency supplies
`@NotNull` for Java contracts. The application needs the JDK and its own three JARs at runtime. JUnit Jupiter and Mockito are test-only. No nullness checker is configured.

From the repository root, with JAVA_HOME pointing to an installed JDK compatible
with the configured Gradle version:

```sh
./gradlew --version
./gradlew --no-daemon --console=plain classes
./gradlew --no-daemon --console=plain run
```

Enter `strategy`, then `2` for the general note. For a repeatable smoke run:

```sh
printf 'strategy\n2\n' | ./gradlew --no-daemon --console=plain run
```

The 2026-11-14 verification used the existing SDKMAN Temurin 25.0.5 installation.
If your shell selects another Java, this command-scoped prefix selects that
installation without editing shell configuration (adjust for your own machine):

```sh
JAVA_HOME="$HOME/.sdkman/candidates/java/25.0.5.0+8-tem" ./gradlew --version
JAVA_HOME="$HOME/.sdkman/candidates/java/25.0.5.0+8-tem" ./gradlew --no-daemon --console=plain classes
JAVA_HOME="$HOME/.sdkman/candidates/java/25.0.5.0+8-tem" ./gradlew --no-daemon --console=plain run
```

Verified on 2026-11-14: wrapper 9.8.2 on Temurin 25.0.5, successful compilation, and `strategy`
returning both Strategy sample notes with source paths. These smoke checks predate
the JUnit suite. Build outputs are under ignored root and module `build/` directories and local
Gradle state under ignored `.gradle/`; the `gradle/wrapper/` files belong in Git.

Enter another topic directly or choose `Other` and type a topic. A displayed
`ref:strategy-pattern.md` also works directly. Numbers refer to the latest list.
`Other` treats a number on the next line as a topic. In exploration, entering
a navigation command on that line consumes the override. For example,
`strategy` → `Other` → `/history` → `2` still opens the second Strategy result.
The CLI prints one existing recap and source or explains missing material.
Numbers use ASCII digits in every locale. Copy references exactly. Every
character after `ref:` belongs to the identifier, including spaces. A blank
identifier is invalid. Topics still ignore surrounding whitespace.

In exploration, try `/back extra` after a search. The CLI rejects the extra
argument and keeps the numbered choices. Commands taking arguments include `/draft`, `/enhance`, `/edit`, `/approve`, `/reject`, `/apply`,
`/switch`, `/objective`, `/suggestions`, `/answer` and `/restart`. Unknown slash-prefixed topics such as `/backlog` remain searchable.
Quick lookup treats exploration commands as topics.

EOF ends input successfully. In exploration, an ordinary search or note read
error reports a diagnostic on stderr and returns to the current prompt.
Choices, history and drafts remain available. Retry after correcting the
source or use another reference. Confirmed access denial ends the entire run.
Broken terminal input and quick lookup read failures still exit with status 1.
Only the [sample fixtures](samples/README.md) are used.

Execution defaults to `NON_AI`. To request it explicitly use
`./gradlew run --args="--mode=NON_AI"`. The other recognized values,
`BOUNDED_AI` and `AGENT_LED`, exit with an unsupported-mode error before reading
notes. No automatic fallback. `RecapWorkflow.availableModes()` reports the modes
with an execution implementation. The CLI calls `workflow.supports(mode)` before prompting
and uses the available modes in its error message.

### Explore related notes

Run `./gradlew --console=plain run --args='--explore'` and enter one line at a time.

```text
strategy
2
ref:strategy-pattern-java.md
/back
/back
/history
1
/done
```

The first `/back` restores the general recap. The second restores the original
numbered choices. Both notes still appear in `/history`. Selecting 1 reads the
Java example again. Back displays a snapshot, so edits made since the visit
appear only on a new lookup. These commands are reserved in exploration only.
Ending without a pause discards the path and history. Only NON_AI is available.

### Switch between explorations

Run `./gradlew --console=plain run --args='--explore'` and enter these lines.

```text
strategy
/new
memory
1
/sessions
/switch 1
2
/history
/done
```

Session 1 keeps the Strategy results while you open the Java memory model
in session 2. The star in `/sessions` marks the active session. Switching back
restores the displayed choices without a search. Selecting 2 opens the general
Strategy recap. Only Strategy visits appear in that history. Use `/switch 2`
before exiting to return to Memory. Each `/new` starts with no choices or visits.
Session numbers last until `/done` or end of input, when all sessions end.

### Guided revision and nested detours

Readers return the three-component `RecapNote` from the `recap.note` package.
To supply questions, implement `StudyReader.readForStudy` and return a
`StudyNote` containing the recap and questions from one read.
`GuidedRevision` uses the first three questions even when a custom reader
supplies more. All questions participate in retained view checks.

Callers upgrading from the #24 trial should import
`io.github.saharshpoddarorg.personaldigitalplatform.recap.note.RevisionQuestion`,
use `RecapWorkflow.prepareForStudy` for questions and recompile.
`RecapCli.runSamples(Path root, String[] args)` derives both the repository
and the save scope from the same sample root.

Run `./gradlew --console=plain run --args='--explore --mode=NON_AI'`.
Try this sequence one line at a time.

```text
strategy
2
/revise
/skip
/answer Add a pricing strategy
ref:strategy-pattern-java.md
/revise
/new
/switch 1
/reveal
/next
/resume
/next
/done
```

You skip the first Strategy question and compare your response to the second
with authored guidance. The Java example opens a nested exercise. Switching
back to session 1 restores that Java question without revealing the answer.
After the Java check ends, `/resume` restores the outer question, response
and comparison. The last `/next` returns to the Strategy note.

| Command | Behavior in exploration |
|---|---|
| `/revise` | Use the first three available questions in order, one at a time. |
| `/answer <text>` | Enter one line and compare it with the authored answer. Free text is never graded. |
| `/reveal` | Show guidance without submitting text. |
| `/next` or `/skip` | Advance after comparison or skip directly. This drops the current response. |
| `/recap` | Inspect the original note while keeping the exercise on the return path. |
| `/resume` | Unwind detours to the nearest check in the active session. No source reread. |
| `/resume N` | Return directly to the nearest open check in session N. A closed or missing session or absent check leaves both positions unchanged. |
| `/back` | Return one level. From the exercise itself this leaves that check and drops its answer. |

A normal topic or reference also starts a detour. Use `/switch N` to see the exact
focus in another session or `/resume N` to unwind its detours to a check. A changed note can be refreshed separately
from its captured question. A draft stays separate from a revision response.
History and session lists omit responses. Terminal scrollback can still contain
them. Avoid private data in this sample.

**Ordinary exploration stays in memory.** Restarting a session clears its
checks. Exit or detected access denial ends the run. No learning progress is
saved. BOUNDED_AI and AGENT_LED are recognized and return status 2 before
starting a check. Quick lookup keeps treating slash commands as topics.

### Pause and restore across runs

In the sample application run `./gradlew --console=plain run --args='--explore'`.
Use fictional data. A successful pause saves **all sessions** in an
unencrypted local file and exits. Check for the `/pause` instructions
at startup. If the [JVM home setting](#sample-wiring-and-note-lookup)
is missing, invalid or relative, exploration stays in memory and the
sample cannot save or restore during that run.

```text
ref:strategy-pattern.md
/draft Explain
/revise
/skip
/answer Add strategy
ref:strategy-pattern-java.md
/revise
/new
/pause demo
```

After the confirmation the process exits. Run the same command again from
the same checkout. Enter these lines starting at the first prompt.

```text
/restore demo
/switch 1
/reveal
/next
/resume
/draft
/history
```

Session 2 was active at pause. Session 1 returns to the Java question.
After finishing it, `/resume` shows the pricing question and your comparison.
The draft still belongs to the original note. Suggestions reset on launch.
A normal launch always starts fresh. No automatic save occurs on EOF or crash.

- Each pause needs a new name of 1–48 ASCII letters, digits, underscores or
  hyphens. Files in `~/.pdp-study/` persist until you manually delete them,
  including after restore, restart or discarding a draft. Use `/delete demo confirm`
  to remove this example. Backups and terminal history may retain copies.
- Saves include the sample directory, references, searches, history labels,
  objectives, drafts and each open question's position and current response.
  Finished answers and authored guidance are omitted. Older saves remain intact.
- The sample requires a private POSIX directory and hard links. Limits are
  1 MiB of data, 1,024 entries per list and 65,535 modified UTF-8 bytes per
  field. Use only your own trusted files. The checksum detects corruption.
- At 1,024 session slots, including closed slots, checkpoint-enabled exploration
  refuses `/new`, `/complete confirm` and `/abandon confirm` without changing
  the active session. Switch, continue or pause. Other payload limits still apply.
  Memory-only runs have no checkpoint slot limit.
- Each checkpoint-enabled session admits up to 1,024 visits. A new visit
  beyond that limit leaves the current view, draft and exercise unchanged.
  Back keeps history. You can still answer, edit, switch sessions or pause.
  Before adding history, the session also checks that the topic, reference
  and note title each fit the 65,535-byte field limit. A supplementary
  character takes six bytes in modified UTF-8. Try a shorter topic or a
  different note after rejection. Memory-only runs have neither limit.
- If a session source changed or disappeared, check the indicated session
  before retrying. For an unreadable source, restore access first. Changing
  the save name only helps with an invalid or already used name. A storage
  failure calls for checking the save directory. Confirmed access denial
  still ends exploration. Java clients can inspect `PauseFailure.problem()`
  and `sessionNumber()` (zero for a run-wide error). Keep the cause private.
- A failed pause identifies an oversized field, navigation path, visit history
  or payload. A different save name cannot fix these limits. For example,
  shorten an objective in the indicated session and retry. Back reduces the
  path but keeps visit history. No failed pause removes visits or publishes
  a partial save. Review the consequences before restarting a session.
  Java clients can catch `CheckpointLimitExceeded` before `IOException` and
  inspect `limit()` and `sessionNumber()` (zero for a run-wide limit).
- If the combined payload exceeds 1 MiB, the diagnostic gives the excess,
  the largest session and its history and editable text sizes. Shortening
  objectives, draft text or current answers can help when the editable
  total covers the gap. Back can free path space. If history alone exceeds
  the limit, neither action is sufficient. Preserve important text before
  restarting. Pause always saves all sessions together.
  Java callers can inspect `payloadBytes()` (header included, checksum
  excluded) and `usage()` for each slot when a complete count is available.
- If cleanup fails after publication, the named save is usable. Check the
  private directory for a temporary copy when deleting sensitive material.
- Pause and restore recheck distinct retained views before completing.
  After Back, historical notes retain only titles. Recovery rechecks that
  each still exists with the same title. Historical searches keep a topic
  and require source access without rerunning the search. A retained search
  still checks its results. External edits can occur after the last read.
- Restore rechecks the sample location, permissions and visible results for
  every retained view, including question text and guidance. A changed view,
  inaccessible source or incompatible save blocks recovery of the whole set.
  The file stays available. No prior commands are replayed. Only NON_AI runs.

### Study workflow engine

The CLI interprets a command as a `StudyActivity`. The shared
`WorkflowEngine<StudyActivity, StudyTransition>` accepts one request at
a time. `StudyWorkflowEngine` checks the mode and access, delegates to
recap, revision, navigation, enhancement or session operations and returns a typed result.
The caller decides when to continue. Recommendations do not execute requests.

For example, given a permitted `StudySource source` and an open note in
session 1, a Java caller can use the same transitions as the CLI.
Import the activity types from `study.activity` and `StudyTransition`
from `study.transition`. Import `WorkflowEngine` and `ExecutionMode` from
`workflow`, `StudyWorkflowEngine` from `study`, `StudySource` from
`study.source` and `ExplorationSessions` from `study.session`.

```java
WorkflowEngine<StudyActivity, StudyTransition> engine =
        new StudyWorkflowEngine(source, ExecutionMode.NON_AI, sessions);
engine.execute(RevisionActivity.START);
engine.execute(NavigationActivity.NEW_SESSION);
StudyTransition result = engine.execute(new ResumeRevision(1));
```

Handle `NoteAccessFailure` and inspect each result before continuing in
an interactive client. See the [round-trip test](app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/study/StudyWorkflowEngineTest.java) for a complete example.
Use one source and one session set per engine on a single thread.
After verified restore, bind a new engine to the returned sessions.
Never reuse cached sessions with a different source. Clients handle previews,
confirmation, presentation and checkpoint storage. Send restart and closure
only after confirmation. The engine executes the following operations.

| Activity | Successful transition | Effect |
|---|---|---|
| `SessionActivity.RESTART` | `SessionRestarted` | Keep the number and objective, clear temporary work |
| `new CloseSession(outcome)` | `SessionClosed` | Record the outcome and append a new active session |
| `new SetObjective(label)` | `ObjectiveChanged` | Replace the active label |
| `new StartDraft(text)` | `DraftStarted` | Start a draft on the open note |
| `SessionActivity.DISCARD_DRAFT` | `DraftDiscarded` | Remove the draft and its previews, returning a view when leaving a preview |
| `SessionActivity.REFRESH` | `RefreshTransition` | Report the lookup status and supply a view only for an update |

Java clients with exhaustive switches on `StudyActivity` or `StudyTransition`
must handle the new cases. See the [in-memory session tests](study/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/study/StudyEngineSessionTest.java).
During reconstruction, `restoreOutcomes` accepts only existing inactive
session numbers. A single invalid number rejects the entire batch.

Only NON_AI executes. BOUNDED_AI and AGENT_LED reject before source access.

### Preview a recap addition

In sample exploration, try the following with a fresh save name.

```text
ref:strategy-pattern.md
/revise
/skip
/answer Try a new pricing algorithm
/enhance Add a pricing example
/edit Show fixed and percentage discounts
/pause preview
```

Restart exploration and enter `/restore preview`. Compare the original recap with the proposed recap. Use `/resume` to recover the question and answer, then `/enhance` to reopen the latest edit. From the preview, `/recap` opens the pinned note and `/back` returns. Use `/refresh` on that note to check the source.

Each session has one draft. An existing `/draft` can be opened with `/enhance`. Only `/edit TEXT` in the preview replaces its single-line addition. Back keeps the draft. Discarding it removes all preview return points in this session and leaves earlier saves intact. The preview never writes the note. Pause stores the draft unencrypted. Use sample text only.

### Review and apply a sample enhancement

From the preview run `/review`. Check the original and proposed recap and the destination. Replace `ID` below with the displayed 16-character identifier.

| Command | Effect |
|---|---|
| `/approve ID` | Approve this version. No file is created. |
| `/reject ID` | Reject a reviewed or approved proposal and retain its text. |
| `/edit TEXT` | Start a fresh draft from any stage. Review again to obtain a new ID. |
| `/apply ID` | Publish an approved full Markdown copy to `~/.pdp-study/ID.md` without overwriting anything. |

Pause after approval with `/pause approved` using a fresh name. In another run, `/restore approved` restores the decision. If you left the preview, use `/enhance`. Restore never publishes a copy. After application, use `/resume` to return to a suspended question. Pause again to save the applied state.

Approval covers the exact source path, bytes and proposed bytes. A changed source blocks publication. Check the current note in a new session and reconcile manually. A changed study view can also block exact restore. Use `/inspect` and the recovery options below. A prior checkpoint remains independent of later edits or rejection.

Only the sample launcher wires this destination by default. Use single-line sample text without controls or section headings. Source and copy are limited to 1 MiB each. Copies are unencrypted owner-only files. They remain separate from the sample search index and from checkpoint listing and deletion. Remove copies separately when finished. A restored applied status records past publication even if the copy was subsequently removed.

### Session lifecycle and returning to an outer question

In `--explore`, `/new` starts another session. `/switch N` resumes that
session and suspends the previous one. `/sessions` marks the active session
with a star. Other open sessions retain their exact position. Finishing
a revision returns to the note and leaves the session open.

Use `/complete` or `/abandon` for a preview. Adding `confirm` closes the
active session, discards its live work including drafts and objective, and
starts a new numbered session. The closed number keeps only its outcome.
Earlier saves remain available. Use `/pause NAME` before closing if you want
to preserve the work. Closing does not record learning progress. Saves
with a review decision use version 4. Other saves with enhancement visits use version 3. Otherwise closed slots select version 2 and open-only saves use version 1.

#### Compare completion and abandonment

Use fictional text and a fresh save name. In a new `--explore` run, enter:

```text
ref:strategy-pattern.md
/draft Compare two pricing rules
/revise
/answer Swap the pricing implementation
/pause lifecycle
```

A successful pause saves all sessions and exits. Start a new run for
each row below, entering the commands in order, one per line.

| Run | Commands | What to look for |
|---|---|---|
| Complete | `/restore lifecycle` → `/complete` → `/complete confirm` → `/sessions` | Preview first. Session 1 is completed and session 2 is active. |
| Abandon | `/restore lifecycle` → `/abandon` → `/abandon confirm` → `/sessions` | Session 1 is abandoned and session 2 is active. |
| Check the save | `/restore lifecycle` → `/draft` | The original response and draft are still available. Neither closure rewrote the save. |

Use `/done` to end each run. Without a prior save, closing releases the
work and leaves only the outcome in that run. When finished, remove
the example with `/delete lifecycle confirm` in a fresh exploration.

#### How a checkpoint identifies its layout

After the checksum, the first field identifies the data type, layout
version and execution mode. The next field contains the resolved sample
directory. The reader checks both fields before reading sessions.

| Header | When written | How to read each session |
|---|---|---|
| `sample-study/1/NON_AI` | All sessions open without enhancement history | Read the session directly |
| `sample-study/2/NON_AI` | Closed slots without enhancement history | Read the status first. Only `OPEN` has a session body. `COMPLETED` and `ABANDONED` preserve just the outcome |
| `sample-study/3/NON_AI` | Enhancement history without a retained decision | Read statuses as in v2. Frame tag 2 references the session draft. History stores the ENHANCEMENT visit even after discard |
| `sample-study/4/NON_AI` | Any retained review decision | As v3 with an optional status, review ID and content version after each draft text |

For example, `/new` followed by `/pause open` uses v1. In a fresh run,
`/complete confirm` followed by `/pause closed` uses v2. Older readers
can still open the first file. All headers are fixed compatibility
identifiers. Changing a Java enum name must leave the stored text intact.

#### Try returning to an outer question

Try these lines in a new exploration with a fresh save name.

```text
ref:strategy-pattern.md
/revise
/skip
/answer Try a different pricing implementation
ref:strategy-pattern-java.md
/revise
/new
/complete confirm
/switch 1
/pause nested
```

Launch again and use `/restore nested` to resume the Java question.
If that note has changed, strict restore refuses. Use `/outer nested 1`
at the start of a run to branch from the nearest revision **below** the
current frame. This opens the pricing comparison as session 1. It verifies
the remaining path and draft, keeps the objective and rebuilds history only
from retained frames. It omits the detour and other sessions. The original
save remains intact. A missing or changed parent, stale draft or invalid
remaining path blocks this operation. It never searches past a failed parent.

If the detour has a draft whose source changed, try
`/outer nested 1 without-draft` at the initial prompt. This creates a branch
without importing any draft, even a valid one. The original file retains
the draft. The enclosing question, response and remaining path must still
verify. Use a new pause name to keep the branch. In a later run, restoring
the original sources lets you retry the original save.

### Manage checkpoints and changed notes

At the start of `--explore`, use these commands with a save such as `demo`.
Listing, inspection and deletion leave your current position alone. You can
still restore after listing or inspection. After beginning work, start a
new run to recover a different save.

| Command | Effect |
|---|---|
| `/saves` | List readable saves for this sample root by name and age. A review reminder appears at 30 days since file modification. No automatic expiry. |
| `/inspect demo` | Check each session and mark the active number. No objectives, answers or drafts are printed. |
| `/restore demo` | Require all sessions to verify. Restore the active session and every nested return path. |
| `/recover demo 2` | Verify only saved session 2 and restore it as session 1 in a fresh run. Other sessions remain in the file. |
| `/reopen demo 1` | Repeat only the focused lookup against today's source. A revision opens the current note. Use `/revise` to start again. No old answers, draft, objective or history are imported. |
| `/delete demo` | Show removal instructions. Only `/delete demo confirm` removes the named file. |

For example, if the Java question changes during a break, inspect the
save first. Recover an unaffected session, reopen the changed material
fresh or restore the original notes and retry full restore. Empty or
missing focuses cannot be reopened. Version 1 omits the old question text.
Keep the original save to retry later. Use a different name to pause again.
Inspection is advisory. Recovery verifies again before showing any work.
Keep a single writer when managing files. External replacements between
the last file check and deletion cannot be ruled out. Backups, terminal
history and any temporary copies remain separate.

### Try an optional explanation

In `--explore`, enter `strategy` and then `2`. After the authored recap,
the CLI suggests explaining it in your own words so you can compare the two.
Enter `/draft My explanation` or keep exploring. No action starts automatically.

- `/suggestions off` hides hints for this run, including after /new and /restart.
- `/suggestions` reports the setting. `/suggestions on` enables future hints.
- Each explicit selection can show the hint again if there is an authored
  recap and no existing draft. Back, switching, refresh and quick lookup stay quiet.
- A draft always targets the currently open note. Suggestions have no saved target.

The [recap recommendation provider](study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/recommendation/RecapRecommendationProvider.java)
returns an action and reason. The CLI controls timing, wording and dismissal.

### Restart under the same objective

In `--explore`, try the following with sample data.

```text
/objective Compare strategies
strategy
2
/draft First
/new
ref:java-memory-model.md
/draft Second
/switch 1
/restart
/restart confirm
/history
/draft
/sessions
/switch 2
/draft
/done
```

`/objective` shows the active label. Supplying text sets or replaces it.
`/new` opens an empty, unlabelled session and leaves earlier work available.
`/restart` previews the effect. **Typing `/restart confirm` immediately discards
the active session's draft, revision checks, history, choices and return path**, even without
a preview. Its number and objective label remain. Session 2 still displays
Second. This example creates no save. Previous terminal output remains visible.

### Compare with a changed source

In `--explore`, open a note, enter `/new`, then `/switch 1`. The restored
snapshot is the screen you left. Use `/refresh` to read the selected reference
or repeat the displayed search. If the result changed, `/back` restores the
previous view and its numbering. The numbers on each screen resolve the
references shown there. To see a revised recap body, refresh the open note.
Search compares only the ordered matches. Note refresh includes changes to authored questions.

An unchanged result adds no visit. A missing reference or ordinary read error
during refresh keeps the snapshot available for retry.

**A confirmed access denial ends the entire run with status 1.** All sessions
in a sample run share one directory. Unsaved drafts in every session expire. The CLI
reports the denial on stderr without the source path. Back and switching
reuse cached views. The sample only detects denial during source operations.
Previously printed text remains in terminal history.

Java callers with an independent source-wide permission signal can use
`RecapCli.run(workflow, accessAllowed, args)`. Supply a current BooleanSupplier
for one source. It is checked after input before dispatch and after a lookup
before displaying its result. Return false when access cannot be established.
Use separate invocations for independent scopes. The public entry point uses
standard streams. [Isolation tests](app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/RecapSourceIsolationTest.java)
use separate streams and overlapping note IDs. No background checks run.

### Keep an explanation during a detour

Run `./gradlew --console=plain run --args='--explore'` and enter these lines.

```text
strategy
2
/draft A strategy lets the caller delegate an algorithm.
/new
/draft
/switch 1
/refresh
/draft
/discard-draft
/done
```

Session 2 starts empty. Session 1 keeps one submitted line and its original
note snapshot, even after Back. Use `/draft` to inspect it from any view.
An existing draft blocks replacement until you explicitly discard it.
When the same reference displays a different title, source or recap, the CLI
warns and keeps the original text. This compares displayed data only.
Drafts stay out of history and note files. Exiting without a pause loses unsaved drafts.
Quick lookup treats these commands as regular topics.

### Check CLI selection and input failures

Run the JUnit Jupiter suite from the repository root. The first run downloads
test dependencies from Maven Central. Gradle also runs the suite during
`check` and `build`.

```sh
./gradlew test
```

[RecapOptionsTest](app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/input/RecapOptionsTest.java)
checks startup defaults, argument order and invalid flags.
[RecapCommandParserTest](app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/input/RecapCommandParserTest.java)
covers copied references, blank identifiers and selectable numbers under
an Arabic locale. With choices on screen, `2147483648` is an overflowing
selection. Without choices, the same input is a topic. Recovery commands
distinguish malformed syntax from a session number that overflows. [RecapCliTest](app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/RecapCliTest.java)
checks clean EOF and failed reads before and during a command.
[RecapCommandLoopTest](app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/RecapCommandLoopTest.java)
uses temporary Markdown files to check selection, changing topics, missing material,
unknown references and read failures. RecapCliTest and
[RecapWorkflowTest](study/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/RecapWorkflowTest.java)
also verify that unavailable modes cannot trigger note access from either entry point.
[RecapNavigationTest](study/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/study/session/RecapNavigationTest.java)
and [ExplorationSessionsTest](study/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/study/session/ExplorationSessionsTest.java)
check state restoration and independent sessions.
[MarkdownNoteTest](app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/markdown/MarkdownNoteTest.java)
covers authored sections and title fallback. [MarkdownNoteRepositoryTest](app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/markdown/MarkdownNoteRepositoryTest.java)
checks directory boundaries, ordering, suffixes and blocked file inspection.
[StudyCheckpointSerializerTest](app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/codec/StudyCheckpointSerializerTest.java)
checks exact bytes for [all four layouts](#how-a-checkpoint-identifies-its-layout).
The v3 and v4 fixtures come from the serializer at `28ac698`. An inactive
review selects v4 for the entire save. Clearing the review while retaining
the preview returns it to v3. The suite also checks trailing data and a
successful retry after an oversized save.

Run `./gradlew test` from the root for all three suites. Each writes
`<module>/build/reports/tests/test/index.html`. Run `./gradlew build` or
`./gradlew testAggregateTestReport` for the combined report at
`build/reports/tests/test/index.html`.

For a single class, select its owning project. For example, run
`./gradlew :study:test --tests '*RecapWorkflowTest'`. An unqualified
filter applies to every suite and fails in projects without a match.
Use `:app:test` for integration tests such as `StudyWorkflowEngineTest`.

## Verify and reproduce a build

Use an existing JDK 25. With SDKMAN, select a compatible installed candidate
for this shell or set JAVA_HOME per invocation. No machine path is stored
in the Gradle configuration. The root compiler provider also selects jdeps.

```sh
./scripts/verify-wrapper.sh
JAVA_HOME="$HOME/.sdkman/candidates/java/current" ./gradlew clean verifyToolchain build installDist
JAVA_HOME="$HOME/.sdkman/candidates/java/current" ./gradlew --offline --no-build-cache clean build installDist
```

The first Gradle run needs access to any missing distribution and Maven
Central artifacts. The second reuses the downloaded files. A cache miss
offline needs an online warm-up. Do not disable verification to resolve it.

- [Wrapper check](scripts/verify-wrapper.sh) compares the JAR with the
  [repository checksum](gradle/wrapper/gradle-wrapper.jar.sha256) before
  running it. The distribution ZIP has its own checksum. CI also validates
  wrapper JARs against Gradle's known checksums and restores dependency
  caches. PRs have read-only cache access.
- [Verification metadata](gradle/verification-metadata.xml) pins SHA-256
  digests for resolved libraries and metadata. Review new digests against
  trusted upstream artifacts. Generation alone cannot establish provenance.
- [Notes](notes/gradle.lockfile), [study](study/gradle.lockfile) and
  [app](app/gradle.lockfile) lock the compile and runtime classpaths for
  production and tests, including transitive libraries. Missing lock state
  fails resolution. No extra runtime project or checked-in library directory
  is required.

## Check and update dependencies

Preview the latest stable releases without editing files.

```sh
./gradlew dependencyUpdates
```

On macOS or Linux, choose **one** preparation command. Preparation stops
before the application build so you can inspect generated files.

```sh
./scripts/update-toolchain.sh --latest
./scripts/update-toolchain.sh --latest junit
./scripts/update-toolchain.sh --latest mockito
./scripts/update-toolchain.sh --latest jetbrainsAnnotations
./scripts/update-toolchain.sh --latest gradle
```

[Discovery](gradle/dependency-updates.gradle) considers stable numeric
`major.minor.patch` versions. Libraries use the newest eligible release
within the current major by default. Gradle checks the current release
endpoint and skips a different major by default. Preview just one target
with `./gradlew dependencyUpdates -PupdateTarget=junit`. For an intentional
major upgrade, preview with `-PallowMajor=true` and explicitly opt in with
`./scripts/update-toolchain.sh --latest junit --allow-major`. Review
compatibility first. Discovery never downgrades or installs a JDK.

### Refresh after an intentional library change

After a manual pin edit, a dependency declaration change or an interrupted
upgrade, use the already selected versions. Running `--latest` again can
discover different releases.

```sh
./scripts/update-toolchain.sh --prepare
git diff -- gradle.properties gradle/ gradlew gradlew.bat notes/gradle.lockfile study/gradle.lockfile app/gradle.lockfile
```

Preparation resolves external artifacts on the four locked classpaths of
each project in a temporary build. It checks resolution offline, rejects
alternate hashes and compares build inputs before replacing changed
outputs. Repeat preparation with unchanged inputs to get the same files.
Inspect any partial changes after interruption. Restore a missing verification
file from a trusted version. Never regenerate trust data to bypass a failure.

Independently check new hashes against trusted publisher information.
Review new transitive libraries and obsolete entries. Check the wrapper
JAR and distribution against [Gradle release checksums](https://gradle.org/release-checksums/).
After review, run the following command to verify the toolchain and rebuild
all projects and tests without updating locks or verification metadata.

```sh
./scripts/update-toolchain.sh --verify
```

Both `--prepare` and `--verify` accept `--offline` with a warm cache and a
matching wrapper. A wrapper upgrade requires online verification. Run
`./scripts/test-toolchain-updates.sh` after a build to exercise repeat runs,
interrupted updates, selected releases and digest conflicts in a disposable
checkout. No automatic staging, commits or changes to shell and IDE settings.

For Windows or individual steps, `gradlew.bat updateDependencyVersions`
updates the registry only. Select a target with `-PupdateTarget=junit`.
After a Gradle change run `gradlew.bat wrapper --rerun-tasks` twice, checking
the JAR before each use and updating its checksum after independent review.
For libraries run `gradlew.bat --write-locks --write-verification-metadata sha256 resolveLockedLibraries`.
Review the diff before `gradlew.bat verifyToolchain build --rerun-tasks`.

## Change Java or Gradle versions

Edit the root [gradle.properties](gradle.properties), then run on macOS/Linux:

```sh
./scripts/update-toolchain.sh
```

- `projectJavaVersion` selects the installed Java **major** version for the
  application toolchain; it does not pin a vendor/patch or change shell Java.
- `projectGradleVersion` selects an exact stable `major.minor.patch` release.
- `projectGradleSha256` must be the SHA-256 for that release's **binary ZIP**,
  obtained from [Gradle release checksums](https://gradle.org/release-checksums/).
  Update the version and checksum together for an upgrade or downgrade.

The build reads these three settings directly from this file. The script uses
the existing `JAVA_HOME` (or Java on `PATH`) to bootstrap Gradle, validates the
settings and locates the installed application JDK, regenerates the wrapper
twice when the distribution URL or checksum changes, verifies the running Gradle version and runs `build --rerun-tasks`,
including the tests. It skips the interactive CLI. It works from
outside the repository too, when invoked by its path.

No JDK is installed automatically. If needed, select an already-installed JDK
with a command-scoped `JAVA_HOME` as shown above. Your bootstrap JDK must run
both the old and target Gradle; the target Gradle must also support the requested
Java toolchain and this build script. Arbitrary version combinations are not
guaranteed. Check [Gradle compatibility](https://docs.gradle.org/current/userguide/compatibility.html)
before changing versions. The script can download the requested Gradle
distribution; its configured checksum verifies a new download.

The wrapper reads `gradle/wrapper/gradle-wrapper.properties` before the build
starts, so editing `gradle.properties` alone does not switch Gradle. The update
script generates that bootstrap configuration from your desired settings.
Normal Java compilation also checks that the running Gradle and generated wrapper
URL/checksum agree with the central settings. If they disagree, run the updater.
Review generated changes to `gradlew`, `gradlew.bat` and `gradle/wrapper/`
alongside `gradle.properties`. On failure, the script reports the failed phase
and leaves any published changes for inspection without automatic rollback,
staging or commit. Correct the error and rerun. IntelliJ
and global shell settings are not modified. Windows users can perform the same
Gradle tasks with `gradlew.bat`; this helper script requires Bash.

## Repository-wide dependency management

| File | Responsibility |
|---|---|
| [gradle.properties](gradle.properties) | Single source of version values for Java, Gradle and libraries |
| [gradle/versions.gradle](gradle/versions.gradle) | Version validation and directly pinned module coordinates shared by the catalog and updater |
| [settings.gradle](settings.gradle) | Maven Central and the shared Gradle `libs` catalog, including BOM-managed modules |
| [build.gradle](build.gradle) | Wrapper and toolchain verification, lifecycle tasks and combined test report |
| [Java conventions](gradle/java-conventions.gradle) and [Mockito](gradle/mockito.gradle) | Shared compiler and JUnit setup, plus proxy mocks for study and app |

The catalog reads library versions from the checked-in registry. Gradle exposes the
same aliases to all projects in this build. Declare dependency repositories only
in settings. Gradle rejects repositories declared by individual projects.
Maven Central needs no local Maven installation.

The JUnit BOM uses `junitVersion` to align Jupiter and the JUnit Platform
launcher. Their catalog entries inherit the version from the BOM. Keep
the launcher on `testRuntimeOnly`.

Mockito Jupiter supplies the JUnit extension and its matching Mockito core.
The [proxy mock maker](shared-test-resources/mockito-extensions/org.mockito.plugins.MockMaker)
mocks interfaces without attaching a Java agent. Tests use it to verify that
failed or empty input never reaches note search or lookup. Class mocks would
require revisiting that test-wide setting.

### Add or update a library

1. Put the version in the root registry. For JetBrains Annotations, edit
   `jetbrainsAnnotationsVersion`. The current validator expects `major.minor.patch`.
2. Register a directly pinned library or BOM in `managedLibraries` in
   `gradle/versions.gradle` with its alias, `group:artifact` and registry key.
   Both the catalog and the updater consume this declaration. For a module
   aligned by a BOM, use `withoutVersion()` in settings and import the BOM
   in the consuming project. Avoid separate pins for transitive dependencies.
3. Use the alias in the consuming project's `dependencies` block. Choose
   `compileOnly` for compile-time tooling such as `libs.jetbrains.annotations`,
   `implementation` for application libraries or `testImplementation` for
   test libraries. A catalog entry alone adds nothing to a classpath.
4. [Refresh and review the locked dependencies](#refresh-after-an-intentional-library-change). Run the affected examples
   or tests.

```sh
./gradlew classes
./gradlew :app:dependencyInsight --dependency org.jetbrains:annotations --configuration compileClasspath
./gradlew :app:dependencies --configuration runtimeClasspath
```

Use the [updater](scripts/update-toolchain.sh) to prepare and verify changes.
The generated wrapper configuration contains resolved bootstrap values.
Historical verification records retain the versions actually checked.

## Import into IntelliJ

1. Open this repository, then right-click `build.gradle` and choose **Link Gradle
   Project**, or accept the **Load Gradle Project** notification.
2. Under **Settings → Build, Execution, Deployment → Build Tools → Gradle**, use
   the **Wrapper** distribution and an installed Gradle JVM compatible with the
   configured Gradle version. Gradle user home may stay at `~/.gradle`.
3. Let Gradle synchronization finish. Verify each of notes, study and app has
   its own `src/main/java` and `src/test/java` roots and app’s `Application` has a runnable `main` method. The project SDK
   should match `projectJavaVersion` in `gradle.properties`. Gradle may expose main/test source-set modules in the
   IDE; these are not separate application/build projects.
4. Use the terminal commands above for the interactive CLI. Its Gradle `run`
   task forwards standard input and uses the repository as working directory.

Project-local IntelliJ configuration remains ignored. Do not mark source roots
manually after a successful Gradle import; the build defines them. See RESUME.md
for the import verification status of the current checkout.
After changing versions and running the updater, reload the Gradle project and
recheck the project SDK and Gradle JVM. These IDE settings are local, not managed
by the central version file or script.

## Code organization

See [Java coding conventions](docs/java-conventions.md) for visibility, static methods, constants, formatting and tests.

One Gradle build produces one application. The root coordinates these three projects.

| Project | Responsibility | Compiles against |
|---|---|---|
| [notes](notes/build.gradle) | Note identity, search and reading contracts, shared text checks | No other project |
| [study](study/build.gradle) | Recap, revision, enhancement and in-memory sessions | notes, exposed through its public API |
| [app](app/build.gradle) | Entry point, CLI, sample wiring, Markdown, files and checkpoint persistence | study and notes |

The Java package names are unchanged by this split. For example, `study.checkpoint`
lives in app because it reads and writes files. See the [module review](docs/architecture/module-review.md#first-structure).

Run `./gradlew installDist`, then `app/build/install/personal-digital-platform/bin/personal-digital-platform`
from the repository root for the sample notes. Keep the launcher's adjacent
`lib` directory with all three JARs. Replace any old single-JAR classpath
with `app/build/install/personal-digital-platform/lib/*`. Distribution
archives are under `app/build/distributions/`.

Packages under `io.github.saharshpoddarorg.personaldigitalplatform` follow the work they own.
Follow `/recover demo 2` from the prompt to the restored session.

1. `cli.input` parses the name and session number into a `RecoverSessionCommand`.
2. `CheckpointCommands` calls `StudyCheckpoints`, which reads the file through
   `storage.study`, checks its checksum
   and delegates decoding to `study.checkpoint.codec`. The restorer verifies
   session 2 against the current source.
3. `ExplorationCommands` binds the returned sessions and engine only after
   successful recovery. `StudyTransitionPresenter` shows the active session
   and its retained view. A fresh `/reopen` skips the snapshot notice.
   Neither recovery offers a lookup suggestion.
   A Java caller can use the [same recovery operation](app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/StudyCheckpointsTest.java)
   without creating a command or terminal.

| Package | Responsibility |
|---|---|
| `text` | [TextChecks](notes/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/text/TextChecks.java) checks required text without trimming it. [LineEndings](notes/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/text/LineEndings.java) joins Markdown lines with LF and normalizes rendered recaps for the host |
| `knowledge` | Share note references and access failures across search and direct reading |
| `knowledge.search` | Validate search topics and return ordered matches |
| `workflow` | Define execution modes and the single-operation engine contract |
| `storage` | [FileType](app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/FileType.java) owns case-sensitive filename suffixes shared by discovery, publication and display |
| `storage.study` | [StudyFileStore](app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/study/StudyFileStore.java) handles private files, bounded reads and no-overwrite publication |
| `storage.markdown` | Read sample notes and insert recap text while preserving line endings |
| `sample` | [SampleStudy](app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/sample/SampleStudy.java) wires the sample Markdown workflow and default save location |
| `cli` | Run the prompt loop, retry input, dispatch commands and choose exit codes |
| `cli.command` | Define terminal commands, shared tokens and one-based choice labels |
| `cli.input` | Parse startup flags and interactive input, including numeric and syntax errors |
| `cli.output` | Format messages, prompts, session summaries and notices for terminal streams |
| `recap` | Check execution mode and dispatch recap requests |
| `recap.note` | Read a note and its authored questions from a single source snapshot |
| `recap.request` | Select a note or search by topic |
| `recap.result` | Return search matches, note outcomes and study questions |
| `recap.recommendation` | Suggest an optional next action for a displayed recap |
| `study` | Coordinate a study operation through `StudyWorkflowEngine` |
| `study.activity` | Express requests such as `LookupActivity` independently of CLI syntax |
| `study.transition` | Return outcomes such as `LookupTransition` for display |
| `study.model` | Represent the return path, visible views, drafts, reviews and visit history |
| `study.session` | Navigate live sessions, refresh lookups and advance a revision |
| `study.source` | Check current access and expose an optional destination for reviewed copies |
| `study.enhancement` | Open and edit previews, check approval and publish through the destination |
| `study.checkpoint` | Save, list, inspect and recover sessions, checking them against live notes |
| `study.checkpoint.codec` | Encode and decode saved data. [CheckpointLayout](app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/codec/CheckpointLayout.java) defines version capabilities and `CheckpointBuffer` bounds writes |
| `revision` | [GuidedRevision](study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/revision/GuidedRevision.java) owns question position, response and comparison state |

### Updating Java imports

Use the package prefix above and recompile clients. For example, an old
`RecapWorkflow.SearchNotes` becomes `new SearchNotes("strategy")` after
importing `recap.request.SearchNotes`. The CLI commands and checkpoint
format are unchanged.

| Previous Java name | New type under the project prefix |
|---|---|
| `NoteSearch.NoteMatch` | `knowledge.search.NoteMatch` |
| `RecapReader.RecapNote` | `recap.note.RecapNote` |
| `RecapWorkflow.ExecutionMode` | `workflow.ExecutionMode` |
| `RecapWorkflow.SearchResults` | `recap.result.SearchResults` |
| `RecapCommandLoop.Outcome` | `cli.CommandLoopOutcome` |
| `ExplorationSessions.Outcome` | `study.model.SessionOutcome` |
| `StudyActivity.Lookup` | `study.activity.LookupActivity` |
| `StudyTransition.Lookup` | `study.transition.LookupTransition` |
| `study.StudyCheckpointSerializer` | `study.checkpoint.codec.StudyCheckpointSerializer` |

### Terminal interaction

The terminal owns syntax, prompts and exit behavior. Changing a command spelling should leave the study package untouched.

| Class | Responsibility |
|---|---|
| [RecapCli](app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/RecapCli.java) | Check mode availability and map outcomes and failures to exit statuses |
| [RecapOptions](app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/input/RecapOptions.java) | Parse startup flags and supply the default execution settings |
| [RecapCommandLoop](app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/RecapCommandLoop.java) | Read a command, check access and route lookup, exploration, checkpoint or exit |
| [ExplorationCommands](app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/ExplorationCommands.java) | Route activities and bind the current sessions and engine together |
| [CheckpointCommands](app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/CheckpointCommands.java) | Handle pause, listing, inspection, deletion and recovery without holding a session set |
| [StudyTransitionPresenter](app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/StudyTransitionPresenter.java) | Present transitions, recovered views, snapshot notices, draft warnings and lookup suggestions |
| [CheckpointNotice](app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/output/CheckpointNotice.java) | Identify checkpoint help, previews and outcomes rendered by RecapCliMessages |
| [RevisionCommands](app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/RevisionCommands.java) | Translate terminal commands into revision operations and render their outcomes |
| [RevisionNotice](app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/output/RevisionNotice.java) | Identify revision feedback for the terminal |
| [RevisionFormatter](app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/output/RevisionFormatter.java) | Render the visible question or comparison |
| [RecapInput](app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/RecapInput.java) | Read lines, retry invalid input and apply Other to one line |
| [RecapCommandSyntax](app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/RecapCommandSyntax.java) | Share spellings and render selectable references |
| [RecapCommand](app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/RecapCommand.java) | Represent lookups, exploration actions, pause, restore and exit |
| [RecapCommandParser](app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/input/RecapCommandParser.java) | Interpret input and report invalid arguments before dispatch |
| [CheckpointCommandParser](app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/input/CheckpointCommandParser.java) | Parse management and recovery arguments using the same session number rules as navigation |
| [NumberedChoices](app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/NumberedChoices.java) | Validate note selections and format ASCII labels for notes and sessions |
| [RecapCliMessages](app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/output/RecapCliMessages.java) | Supply prompts, status messages, usage and diagnostics |
| [RecapSessionFormatter](app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/output/RecapSessionFormatter.java) | Format session lists, history, closed outcomes and checkpoint inspection |
| [RecapResultFormatter](app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/output/RecapResultFormatter.java) | Select the layout for a search or note view and format it as text |
| [RecapOutput](app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/output/RecapOutput.java) | Route output to the right stream, terminate lines and flush prompts |

### Study sessions and checkpoints

Start with `ExplorationSessions` for live work and `StudyCheckpoints` for
saved work. Clients use `active().currentView()` to observe a session.
The navigation stack and mutable exercise frame belong to the live session.
Use `StudyCheckpoints.newSessions()` for checkpoint-enabled Java runs and
`new ExplorationSessions()` for memory-only work. Check `canStartSession()`
before calling `startNewSession()` or `closeActiveSession()`. At capacity
these two mutations throw
`IllegalStateException`. The engine returns `RejectedActivity.SESSION_LIMIT`.

A rejected visit raises `VisitLimitExceeded` for count or `VisitFieldExceeded`
for field size. The engine reports `VISIT_LIMIT` or `VISIT_FIELD_LIMIT`.
The app supplies the encoding rule through `VisitLimits` on both fresh and
restored sessions. The writer still validates all fields independently.

**Java migration** — import `RefreshResult` from `study.transition` and recompile.
Direct `SavedStudy` construction rejects invalid slot selections. Saved records
copy their collections. Each `CheckpointRestorer` operation verifies retained
views before returning. Remove separate calls to `recheckRetainedViews()`.
Use `StudyCheckpoints` for recovery. The newly public `setDraft` and
`restoreOutcomes` methods let collaborators install already validated
state. They do not verify a checkpoint or its source.
Use `StudyCheckpointSerializer` for repeated saves. Each call creates a
single-use writer that selects its layout when writing starts. Keep those
sessions unchanged until writing finishes. The reader decodes the payload
before the restorer verifies the source. The Java API rejects blank
objectives and draft text. An empty optional represents a missing objective.

The checkpoint reader rejects blank draft text, whitespace-only objectives,
drafts or exercises attached to searches, and history entries inconsistent
with their requests. These checks apply before listing or recovering a
save. Inspection verifies each open session using the same path as exact
single-session recovery. A changed note is a separate source check, so a
stale detour can still permit recovery of an unchanged outer exercise.

A client displaying cached content must check
`StudySource.requireAccess()` before each action, just as the command loop does.

| Class | Responsibility |
|---|---|
| [StudySource](study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/source/StudySource.java) | Bind a workflow to its access check |
| [StudyCheckpoints](app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/StudyCheckpoints.java) | Coordinate saving, inspection, deletion and recovery, including file checksums |
| [StudyCheckpointSerializer](app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/codec/StudyCheckpointSerializer.java) | Bind the sample root and create a fresh writer or reader for each payload |
| [CheckpointWriter](app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/codec/CheckpointWriter.java) | Choose the oldest compatible layout and encode one bounded payload |
| [CheckpointReader](app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/codec/CheckpointReader.java) | Decode one bounded payload according to its header and validate saved fields |
| [EnhancementHandler](study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/enhancement/EnhancementHandler.java) | Open and edit the active preview and delegate review decisions to `EnhancementWorkflow` |
| `SavedStudy` | Hold saved sessions and outcomes before checking the live source |
| `CheckpointDigests` | Encode and compare version and integrity digests |
| [CheckpointRestorer](app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/CheckpointRestorer.java) | Rebuild sessions from saved data and verify retained views against the live source |
| [StudyFrame](study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/StudyFrame.java) | Keep lookups and active checks on one return path |
| [RecapView](study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/RecapView.java) | Pair each search or note snapshot with the request used to refresh it |
| [ExplorationSession](study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/session/ExplorationSession.java) | Keep one exploration’s objective, navigation and optional draft together |
| [ExplorationSessions](study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/session/ExplorationSessions.java) | Create, select, close and restart numbered explorations |
| [RecapNavigation](study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/session/RecapNavigation.java) | Derive choices from the current view and keep visit history independent of Back |
| [SessionRevision](study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/session/SessionRevision.java) | Start, resume and advance an exercise on the session return path |
| [StudyView](study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/StudyView.java) | Expose the current lookup or an immutable question snapshot with only visible guidance |
| [Visit](study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/Visit.java) | Retain the subject and request of a past visit after Back |

### Sample wiring and note lookup

Use `SampleStudy.saveDirectory()` for filesystem operations. It resolves
the save directory under the current JVM user's home directory
(`user.home`). The value must be an absolute path. If it is missing,
relative or invalid, `saveDirectory()` throws `IllegalStateException`.
Each `new SampleStudy(root)` resolves the directory once for both
checkpoints and enhanced copies. If resolution fails, the sample keeps
in-memory exploration available and disables both writers and recovery. It never falls back to the working directory.
The CLI displays `~/.pdp-study` in help and cleanup warnings without
printing the user's absolute path. Custom checkpoint and Markdown directories
are reported independently, abbreviated under the home directory and otherwise
shown as configured absolute paths. Control characters become question marks.
A custom publisher can supply `EnhancementTarget.copyDestination(reviewId)`.
Unknown locations and historical applied-copy paths are omitted. Use
`RecapCli` to wire the updated output and presenter APIs.

**Java migration** — callers of the former `SampleStudy.saveDirectoryLabel()`
must recompile after switching to `SampleStudy.saveDirectoryName()` for
the name alone (`.pdp-study`) or `saveDirectory()` for the resolved path.
Apply any display convention in the calling interface.

Java callers must supply non-null values for parameters marked `@NotNull`.
The Gradle build uses compile-only annotations. It does not guarantee
a particular exception or a failure before mutation for null arguments.
For example, supply a valid closure outcome before calling
`closeActiveSession`. A null outcome can discard live work and cause
later checkpoint operations to fail. Blank search topics still raise
`IllegalArgumentException`.

For a fixture change, `MarkdownNote` interprets headings and `MarkdownNoteRepository`
handles file access and lookup. Java callers that previously constructed
`MarkdownNoteSearch` should update the class name in imports and constructors
and recompile. The `NoteSearch` and `RecapReader` contracts are unchanged by this rename.

Gradle launches `Application`. Both `RecapCli.runSamples` and
`Application.createSampleWorkflow` use `SampleStudy.workflow` to configure
the Markdown adapter. Quick lookup and the exploration engine use `StudySource.prepareForStudy`,
which checks access before and after the workflow reads notes. For recap-only callers, use `RecapWorkflow.prepare`.
The workflow takes a `RecapRequest` and an `ExecutionMode` and returns a
`RecapResult`. In `NON_AI`, `SearchNotes` yields `SearchResults` with zero or
more matches. `SelectNote` passes an opaque reference to the adapter and yields
`NoteFound` or `NoteNotFound`. A found note may have no authored recap.
Only the adapter knows that references currently match filenames.
Blank note references raise `IllegalArgumentException`. Nonblank values retain
all whitespace. See [NoteReferenceTest](notes/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/knowledge/NoteReferenceTest.java).
Display paths are never used to open notes. References are local to these fixtures
and have no version or rename guarantees.

## Call the sample workflow from Java

From the repository working directory, call `Application.createSampleWorkflow()`
to use the same fixtures without prompts or terminal output. In a method that
handles or declares `NoteAccessFailure`, import `ExecutionMode` from `workflow`,
`SearchNotes` and `SelectNote` from `recap.request`, and `SearchResults` from
`recap.result`. These packages share the prefix
`io.github.saharshpoddarorg.personaldigitalplatform`. Clients of the previous
nested types must update imports and recompile. Saved checkpoint tags stay the same.

```java
var workflow = Application.createSampleWorkflow();
var mode = ExecutionMode.NON_AI;
var result = workflow.prepare(new SearchNotes("strategy"), mode);
```

When `result` is a `SearchResults`, present its matches to the
caller. Pass the chosen match's `reference()` to `new SelectNote(...)`.
A direct caller supplies a topic or a reference explicitly. CLI tokens such as
`Other`, `2` and `ref:` have no special meaning inside a search topic.

An AI interpreter could propose a typed request for the same deterministic
operation. The calling application chooses the allowed execution mode separately.
Only NON_AI runs today. No AI interpreter or remote endpoint is included.

## Continue development

Read [RESUME.md](RESUME.md) for the current checkpoint, next small increment and working agreements. A link to this repository is an invitation to read that checkpoint before continuing.

The [planning repository](https://github.com/saharshpoddarorg/personal-digital-platform-planning) contains the authoritative requirements and design records (access required).

## Continuous verification

[Verify](.github/workflows/verify.yml) builds study independently, runs
`./gradlew clean verifyToolchain build installDist` and exercises the installed
launcher with an isolated home. The root check includes
`./gradlew verifyArchitecture`. Its [Gradle task](gradle/architecture.gradle)
checks declared project dependencies and production package cycles using
JDK jdeps and explicit imports, including inlined constants. Import scanning
is a heuristic. Reflection and runtime loading are outside this check.

See the [architecture work stack](docs/architecture/work-stack.md).
