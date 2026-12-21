# Which code should be allowed to depend on which?

See the [post-merge review](2026-12-21-review.md) for the current dependency inventory.

This review records the migration baseline. For the later session activities,
see the [engine contract](../../README.md#study-workflow-engine) and
[verification](../sessions/2026-12-20-study-activities.md).

**Architecture review · 20 December 2026 · implementation main `0e6dc70`**

**Start with three Gradle projects in one build.** Put shared note contracts in
`notes`, the in-memory behavior in `study`, and the runnable program and local adapters in
`app`. Keep a single executable and one release. The three-project design is
implemented on the migration branch. [Migration checks](../sessions/2026-12-20-gradle-modules.md)
cover the actual build and distribution. The six-project extension remains deferred.

[Every production and test file](class-inventory.md) · [Direct references by file](class-dependencies.md) · [Verification](#verification) · [Migration plan](#migration-plan)

## The rule worth enforcing

A change to how an answer is revealed should compile and run its tests without loading a
terminal, Markdown repository or save directory. A change to Markdown insertion should
have no reason to change session navigation. The first rule can be enforced by the first
three projects. The second can be strengthened later by separating the adapters.

A **package** gives related Java types names. A **Gradle project** gets its own compilation
and dependencies. Keeping a package under one project lets existing imports stay the same.
Here a module means a Gradle subproject with a distinct compile classpath. No Java Platform
Module System descriptors, processes, service deployment or independently versioned
artifacts are needed. See [Gradle multi-project builds](https://docs.gradle.org/current/userguide/multi_project_builds.html).

### Follow a real request

1. A user selects a note. The CLI turns that choice into a `SelectNote`. The study workflow
   sees a reference, never a path supplied by the user.
2. `RecapWorkflow` calls the reader supplied to its constructor. The reader contract and
   the value it returns come from `notes`. This code can run with an in-memory reader.
3. At startup, `SampleStudy.workflow` creates one `MarkdownNoteRepository` and passes it
   twice to the workflow. That one instance supplies both search and reading. At runtime
   the call reaches Markdown even though the workflow compiles without Markdown.
4. When the user requests a pause, `ExplorationCommands` passes the current
   sessions to [CheckpointCommands](../sessions/2026-12-20-cli-presentation.md),
   which delegates to `StudyCheckpoints`.
   The save service reads the live sessions and verifies the source. The study engine
   never opens the save file.

This is the useful part of the shared-interface approach. Construct the concrete objects
at the outside and pass them to code that knows their contracts. A factory in `notes`
that called `new MarkdownNoteRepository(...)` would immediately reverse the dependency.
Keep construction in the existing [SampleStudy](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/sample/SampleStudy.java).
See also [Fowler on separating configuration from use](https://martinfowler.com/articles/injection.html).

## First structure

Arrows mean **can compile against**. They do not describe the direction of every runtime call.

```mermaid
flowchart LR
    app["app · terminal, wiring and local storage"] --> study["study · workflows and sessions"]
    app --> notes["notes · shared reading contracts"]
    study --> notes
```

| Project | Production files | Test files | Cases passed | Project dependencies |
|---|---:|---:|---:|---|
| `notes` | 13 | 2 | 7 | None |
| `study` | 66 | 6 | 28 | `notes` |
| `app` | 76 | 16 | 233 | `study`, `notes` |
| **Total** | **155** | **24** | **268** | **Three direct pairs** |

Keep the root as the build coordinator. Each child uses the conventional
`src/main/java` and `src/test/java` directories. The entries below are **exact packages**
relative to `io.github.saharshpoddarorg.personaldigitalplatform`. No package is shared between
production JARs. The paths below link to the new source roots.

| First home | Java packages and entry points | If isolated later |
|---|---|---|
| `notes` | `knowledge`, `knowledge.search`, `recap.note`, `text` | [notes](class-inventory.md#notes) |
| `study` | `workflow`, `recap`, `recap.request`, `recap.result`, `recap.recommendation`, `revision` | [study](class-inventory.md#study) |
| `study` | `study`, `study.activity`, `study.transition`, `study.model`, `study.session`, `study.source`, `study.enhancement` | [study](class-inventory.md#study) |
| `app` | `storage`, `storage.study` | [files](class-inventory.md#files) |
| `app` | `storage.markdown` | [markdown](class-inventory.md#markdown) |
| `app` | `study.checkpoint`, `study.checkpoint.codec` | [checkpoints](class-inventory.md#checkpoints) |
| `app` | root `Application`, `sample`, `cli`, `cli.command`, `cli.input`, `cli.output` | [app](class-inventory.md#app) |

**Important move detail.** Moving the entire `study/` directory into the study project
would bring `StudyCheckpoints` and its concrete file dependency along. Select the exact
packages above. Likewise `recap.note` goes with note providers while `recap` itself runs
inside study.

### Why these boundaries

- **Notes is a capability contract.** A search provider needs `NoteMatch`, `NoteReference`
  and `NoteAccessFailure` in addition to `NoteSearch`. Readers can supply authored
  questions without importing the exercise engine. `TextChecks` is required by note
  values. Keep the two-class `text` package intact for now. The cost is that consumers
  also see `LineEndings`. Reconsider if distributing the contracts externally.
- **Study owns decisions made in memory.** Requests, results, revision, recommendation
  and enhancement behavior travel together. `WorkflowEngine` declares
  `NoteAccessFailure`. Its generic signature alone does not justify a platform-wide core.
  A published study API would require deliberate design. In the six-group experiment
  other groups refer to 61 of its 66 types. Moving just interfaces would leave a large
  set of missing values, actions and outcomes.
- **App owns composition and the local environment.** The current product has a single
  executable. `RecapCli.runSamples` calls `SampleStudy`, messages read the sample
  directory label and file name limit, and session formatting displays the copy filename.
  Keeping these together initially avoids a bootstrap-to-CLI-to-bootstrap cycle.
  Separate a reusable CLI only if another host appears. Then have the host supply the
  configured source, checkpoint service and display metadata.
- **Enforce contracts where substitutions exist.** Keep `NoteSearch`, `RecapReader`,
  `StudyReader` and `EnhancementTarget`. Retain the concrete `StudyFileStore` in the local
  save service. Extract a checkpoint storage contract if another backend needs the same
  recovery rules. It would have to support bounded reads, publication checks, listing,
  age, conditional removal and cleanup outcomes. A basic read/write interface would lose behavior.
- **Keep closed families intact.** Twelve sealed interfaces express alternatives such as
  `StudyActivity` and `StudyTransition`. `RecapView` belongs to both the frame and view
  hierarchies. Keep each family in one package and compilation. Java 25 requires same-package
  direct variants for a sealed interface in the unnamed module. See
  [JLS §9.1.4](https://docs.oracle.com/javase/specs/jls/se25/html/jls-9.html#jls-9.1.4).

## Alternatives considered

| Approach | What it gives us | Cost in this codebase | Decision |
|---|---|---|---|
| Original single project with package checks | Least build overhead, useful baseline | A study import of a concrete adapter still compiles unless checked separately | Safe fallback if migration cost outweighs the rules |
| Two projects, engine and app | Enforces the most important dependency rule | Note providers must compile against the whole engine | Viable smaller fallback |
| Shared interfaces, framework and logic | Common contracts and replaceable implementations | `EnhancementTarget.publish` exposes `SessionDraft` and `StudySource`. A universal interface library would pull in study behavior or require redesign. `PublicationCheck` and terminal commands do not belong in the same common API | Adopt external construction and narrow contracts |
| One API/implementation pair per capability | Useful for independently released providers | Sealed alternatives, DTOs and shared state would cross many boundaries without independent consumers | Introduce only for a demonstrated consumer |
| **Three-project hybrid** | Prevents the engine importing adapters, and note contracts importing the engine | Local adapters can still import each other | **Implemented** |
| Six-project hybrid | Enforces sibling adapter independence and separates file publication | More build configuration and 13 direct project pairs | Tested extension, use when those extra rules matter |
| Named Java modules or separate services | Strong export or deployment boundaries when required | No current deployment or package export requirement justifies this additional migration | Defer |

## What the class review found

The counts below are historical. The [CLI follow-up](../sessions/2026-12-20-cli-presentation.md)
separates checkpoint commands and presentation and verifies session rebinding.

| Finding | Consequence | Recommendation |
|---|---|---|
| `ExplorationCommands` references 62 project types, `StudyWorkflowEngine` 38 and `RecapCommandParser` 31 | Exhaustive routing explains many references. The first class also manages save dialogue, suggestions, recovery and rebinding | Keep dispatch at the edge. If checkpoint dialogue changes again, separate that responsibility first and test rebinding. Counts alone do not justify more modules |
| `StudySource` and `EnhancementTarget` refer to each other | Putting the interface alone in a lower library creates a reverse dependency through its publication parameter | Keep both in study. A future writer could accept a narrower access-recheck capability if it can preserve the required checks |
| `StudyCheckpoints.pause` returns `SaveResult` from file storage | File operations become part of the public checkpoint signature | Keep files visible to consumers for now. If hiding storage later, preserve the distinction between failure and a successful write with a cleanup warning |
| `MarkdownEnhancements` alone ties the Markdown package to study | The read-only provider has a lighter dependency set than the complete Markdown adapter | Keep both together for this app. Separate publication if a read-only client must exclude study |
| `PublicationCheck` and `StudyFileStore` expose `NoteAccessFailure` | File support is specific to this application even though the operations look generic | Keep it out of a universal framework. Retain permission checks immediately before publication and deletion |
| `setDraft` and `restoreOutcomes` are public for cross-package collaboration | Gradle separation alone does not restrict arbitrary calls to public Java methods | Direct clients to validated recovery. Consider a narrower restoration API before publishing a stable library |
| `StudyWorkflowEngineTest` uses Markdown and checkpoint implementations | Assigning it alongside isolated study tests would require the outer layers on the test classpath | Assign its four integration cases to app tests, preserving the test package for now. Do not add an engine-to-app dependency |

All production types are public today. Treat the module classpath as a dependency
boundary, not an access-control mechanism. Preserve the earlier
[writer lifetime and parser precondition review](../sessions/2026-12-20-activity-return.md#committed-refactoring-review).
No behavior change is included here.

## Optional six-project structure

Move the two local adapters out of app **when a second consumer needs one without
the other**, or when accidental coupling between recovery and Markdown becomes a
real maintenance problem. Both need the same file publication guarantees. Extract
`files` first so neither adapter owns the other's storage dependency.

| Project | Production | Test files | Cases | Gradle dependencies by proposed scope |
|---|---:|---:|---:|---|
| `notes` | 13 | 2 | 7 | No other project |
| `study` | 66 | 6 | 28 | `api` on notes |
| `files` | 5 | 1 | 8 | `api` on notes because access failures cross the boundary |
| `markdown` | 6 | 2 | 17 | `api` on notes and study, `implementation` on files |
| `checkpoints` | 18 | 2 | 23 | `api` on notes, study and files, including the public save result |
| `app` | 47 | 11 | 185 | `implementation` on the five libraries |
| **Total** | **155** | **24** | **268** | **13 direct pairs, no cycles** |

Use the Java Library plugin for libraries and the Application plugin for app.
For the first structure the only library-to-library declaration is study's `api`
dependency on notes. App declares both libraries as `implementation`. A library
uses `api` when a dependency appears in public signatures. Use `implementation`
for private details. Direct declarations make ownership explicit even where a
transitive path also exists. See [Gradle's API separation guidance](https://docs.gradle.org/current/userguide/java_library_plugin.html).

### Dependency matrix

Rows consume columns. A number counts distinct production source-to-target type
pairs across that boundary. A dash means the edge should stay absent. The diagonal
is internal. These numbers describe the six-project layout.

| Consumer ↓ / provider → | notes | study | files | markdown | checkpoints | app |
|---|---:|---:|---:|---:|---:|---:|
| notes | internal | — | — | — | — | — |
| study | 32 | internal | — | — | — | — |
| files | 2 | — | internal | — | — | — |
| markdown | 16 | 9 | 4 | internal | — | — |
| checkpoints | 9 | 61 | 3 | — | internal | — |
| app | 24 | 101 | 3 | 2 | 11 | internal |

Of 755 direct production type pairs, 277 cross the six proposed projects.
The initial three-project structure has 254 cross-project pairs. No library
should ever import the application. Neither storage adapter should need the
other. In the first structure, check that second rule by package, since both
adapters still compile together. Do not allow a blanket dependency on every
other project or an all-project test classpath.

## Verification

These experiments preceded the Gradle migration. See the [actual Gradle results](../sessions/2026-12-20-gradle-modules.md) for the follow-up.

**Measured on unchanged Java sources.** The repository has 42 production classes,
64 records, 30 enums and 19 interfaces across 28 packages. The 24 test files include
two helpers and two JUnit nested groups inside one test file. The
[inventory](class-inventory.md) accounts for each file and each executed case.
The [reference ledger](class-dependencies.md) shows every observed direct project
dependency and the modules appearing in public signatures.

| Experiment | Result |
|---|---|
| Fresh Git archive of `0e6dc70`, Java 25.0.5, Gradle 9.9.4, offline build with tasks rerun | 268 passed, zero skipped |
| Three isolated production compilations and corresponding test runs | 7 + 28 + 233 passed, zero skipped |
| Six isolated production compilations and corresponding test runs | 7 + 28 + 8 + 17 + 23 + 185 passed, zero skipped |
| Six-group omission checks | All 13 attempts failed as expected when a required provider output was removed from a consumer's classpath |
| CLI comparison of each layout with the original JAR | Matching stdout, stderr and exit status for search/selection, answering and revealing, missing restore, invalid session syntax and unsupported mode |
| Cross-layout recovery | Each layout restored a reviewed draft from the original JAR and the original JAR restored its draft. Review ID and proposed text matched in all four directions |

**How to repeat the experiment.** In a clean temporary archive, run
`./gradlew --offline --console=plain build --rerun-tasks` with cached dependencies.
Use Java 25 `jdeps -verbose:class -filter:none` and repeat with `-apionly` on
the production JAR. Analyze compiled tests against production classes. Include
source-only references as described in the ledger. Assign exact packages using
the first structure table. Compile each group with `javac -proc:none` to its own
empty output directory, supplying only JetBrains annotations and the listed
provider outputs. Start with notes and study, then follow the graph. Compile
the listed tests against their group and providers plus JUnit Jupiter 6.1.3.
Include Mockito 5.25.0 and the test resources in study and app. Launch JUnit
Platform against each test output separately. For negative checks, repeat each
consumer compilation in a fresh directory excluding one provider output at a time.
Run Application from the repository root using the combined production outputs and
separate temporary homes for CLI tests.

**Limits.** This validates Java compilation and observed behavior with the
specified classpaths. The omission checks remove the provider entirely. They
do not prove that a Gradle declaration cannot be satisfied transitively.
The experiments did not create Gradle subprojects, publish artifacts, change
IntelliJ settings or validate a future distribution. The isolated Mockito runs
printed a self-attachment warning. Preserve the mock-maker resource and check
the actual test runtime during migration. Do not introduce new runtime flags
based solely on this probe.

## Migration plan

Steps 1–3 passed locally. Step 4 needs a concrete use case and separate approval.

1. **Establish the baseline.** Preserve all test names and fixed v1–v4 fixtures.
   Keep the build root in charge of the wrapper, dependency catalog, toolchain
   and update tasks. Set up the app project with the same entry point, stdin and
   working directory. Check the packaged command and sample lookup before moving libraries.
2. **Extract notes.** Move the four exact packages and their two test files.
   A compile classpath containing only the JDK and existing annotations must suffice.
   App can consume notes immediately. No package renaming or forwarding aliases.
3. **Extract study.** Move its 66 files and six test files. Leave the four-case
   `StudyWorkflowEngineTest` with integration tests in app. Require study to build
   with notes alone and reject imports of `cli`, `sample`, `storage` and
   `study.checkpoint`. Compare the 7/28/233 test distribution, the five CLI
   transcripts and two-way restore to the baseline. Stop here unless the extra
   adapter isolation has a specific consumer.
4. **If justified, separate local storage.** Move files, then Markdown and
   checkpoints independently. Confirm each library can be built without its
   sibling adapter. Recheck every omission case, distribution contents and file
   publication safeguards. If a boundary fails, keep that group together while
   investigating the actual dependency. Avoid widening all classpaths.

### Build and tooling checklist

| Current owner | Migration obligation |
|---|---|
| [settings.gradle](../../settings.gradle) and [gradle/versions.gradle](../../gradle/versions.gradle) | Keep one version registry, repositories policy and catalog. Declare only projects introduced in the current step. |
| [build.gradle](../../build.gradle) and [gradle.properties](../../gradle.properties) | Apply Java 25 and verification consistently to each compilation. Preserve compile-only annotations, JUnit BOM and launcher. Use Mockito only in study and app tests. Retain an aggregate build and test entry point. |
| [Test resource](../../shared-test-resources/mockito-extensions/org.mockito.plugins.MockMaker) | Make the proxy configuration available to both Mockito test suites. Verify it is absent from production artifacts. |
| [Dependency updates](../../gradle/dependency-updates.gradle), [wrapper properties](../../gradle/wrapper/gradle-wrapper.properties) and [toolchain script](../../scripts/update-toolchain.sh) | Keep wrapper generation, checksum checks, release discovery and update tasks rooted once. Confirm root build still runs every suite. No wrapper regeneration is needed for the review. |
| [Launch and working directory](../../app/build.gradle) | The run task uses the repository root so `samples/notes` resolves and existing saves retain their root identity. Keep the documented root run command usable. |
| [README](../../README.md#code-organization) and [Java conventions](../java-conventions.md) | Update source links, test report paths, commands and IDE import guidance only when files actually move. Retain the application main class and one executable distribution. |
