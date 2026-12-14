# Historical implementation checkpoints

Archived from RESUME.md on 2026-12-14 to keep the active handoff concise.
These entries preserve earlier implementation evidence and rationale; statements
such as “current”, “next”, “resume here”, and permissions are historical, not
instructions for new work. Use [current RESUME.md](../../RESUME.md) and
[AGENTS.md](../../AGENTS.md) for current state and authorization. Private planning
remains authoritative for requirements, ideas and design history.

## Supersession guide

- Initial “no implementation/build” statements were superseded by the authorized
  search experiment and Gradle setup. These are implemented locally, not published.
- “No linked Gradle project” was superseded by the observed linked project and
  imported modules; exact source roots and effective Gradle JVM still need checking.
- Early permission to continue the feature slice was subsequently paused for
  infrastructure work. The Application refactor did not lift that feature pause.
- RecapCli startup wiring was superseded by Application on 2026-12-14 to separate
  application composition from terminal interaction and use an explicit public main.
- Earlier publication permissions were action-specific. The current instruction
  now authorizes cohesive commits, push and PR creation (superseding the earlier
  no-commit/no-push pause); merges still need explicit approval.
- Historical staged/untracked descriptions are snapshots, not current inventory.
  In particular, the latest observed Application.java is staged.
- The entries below are retained as recorded, including outdated branch links and
  proposed next actions. The current resume file resolves their operational status.

---

# Resume Personal Digital Platform

Updated: 2026-12-14 (Asia/Kolkata).
Status: separate Application entry point implemented and smoke-verified. Search-only behavior unchanged. Exact IDE source-root and Gradle JVM checks remain incomplete; JUnit deferred.

A link-only message pointing to this repository or this file means: read this checkpoint and resume the small-step architecture and pair-programming discussion. Read live remote state and relevant open PRs before acting.

## Latest checkpoint — 2026-12-14

- User authorized separating startup from CLI interaction. Added root-package Application with public static void main(String[] args), constructing MarkdownNoteSearch over samples/notes and calling public RecapCli.run(NoteSearch). Removed startup wiring/main from RecapCli; Gradle now launches Application. README reflects the new entry point. MarkdownNoteSearch and search behavior are unchanged.
- Verified with existing Temurin 25.0.5: offline Gradle classes/run compiled successfully and strategy returned both expected sample notes with source paths. The initial sandbox cache-lock restriction required an approved elevated run using the existing Gradle cache. No JUnit added/run or IDE settings changed; IDE run recognition should now be checked for Application.
- Local HEAD and live remote codex/iteration-1 remain 45abc5f0e10688ed1ed1d298428fc7b14db65bcb; live GitHub check found no open implementation PRs. Earlier staged/unstaged work is preserved. This refactor and checkpoint are uncommitted, with no staging, commit, push or merge performed.
- Next: review this startup separation together. Selection/recap feature work and JUnit remain paused; the earlier tooling/IDE verification follow-up remains pending.

## Earlier checkpoint — 2026-11-14

This section supersedes older setup and next-action statements below.

### Toolchain configuration and update helper — resume here

- User authorized the proposed gradle.properties plus macOS/Linux update script. Added projectJavaVersion=25, projectGradleVersion=9.8.2 and the binary ZIP SHA-256; disabled automatic JDK downloads. build.gradle reads version choices directly from the project file, configures the toolchain/wrapper and supplies checkToolchain/verifyToolchain tasks. Java selection is by major version, not exact patch/vendor.
- Added executable scripts/update-toolchain.sh: resolve repository location, use JAVA_HOME or PATH for bootstrap Java, validate configuration and locate an installed compiler, force two wrapper generations, show Gradle/JVM versions, verify target Gradle and recompile classes. Failure reports the phase and current tooling Git status; partial changes are retained, with no rollback/staging/commit. README documents usage, trusted checksum source, compatibility and bootstrap constraints. No JDK installation, global shell change or IntelliJ configuration performed.
- Verified end-to-end with command-scoped Temurin 25.0.5: both wrapper tasks executed, verifyToolchain passed and compileJava executed successfully. Regenerated wrapper files match their staged contents. Temporary-copy checks passed for malformed checksum, malformed Gradle version, missing requested JDK and invalid JAVA_HOME; the first three stopped before wrapper changes, including invocation from outside the repository. Bash syntax and unstaged diff whitespace checks passed. No JUnit added/run. No real upgrade/downgrade to another release was attempted; compatibility remains a precondition, not a blanket guarantee.
- User's own terminal reports Temurin 25.0.5. The earlier Java 27 observation was from the agent shell, not the user's terminal. Bootstrap JVM and application compiler are reported separately; this helper does not switch terminal Java.
- Branch remains codex/iteration-1 at 45abc5f. Existing staged additions preserved; source/fixtures and wrapper unchanged. New gradle.properties/scripts plus build.gradle/README/RESUME edits are uncommitted and not staged by this work. No commit/push/merge; earlier live remote/PR verification below remains the latest remote check. Next: review this small tooling increment together, then finish IDE Gradle JVM/source-root verification. Features and JUnit remain paused.

### Earlier infrastructure review

- Follow-up: user authorized reviewing and proceeding with the build cleanup. Removed the unused, unstaged JetBrains annotations dependency; build.gradle now matches its staged version again. Offline classes/run smoke check with command-scoped Temurin 25.0.5 succeeded (compileJava up-to-date; both Strategy matches). No JUnit run, staging changes, commits or publication.
- Recommended retaining the current root build/settings/wrapper layout and one application project. No infrastructure_src or third_party module created. Shared build logic, development scripts and deployment configuration should get dedicated locations only when concrete needs arise; this recommendation does not approve a future module architecture. Gradle remains the current build tool; no parallel Maven setup added. Remaining infrastructure discussion: effective IDE Gradle JVM/source recognition and project-local JDK selection; no global settings changed.

- The user redirected discussion to infrastructure (Gradle wrapper/version, JDK and tooling) before feature implementation. Selection/recap implementation stays paused; JUnit stays deferred.
- Subsequent live status: build/wrapper, settings, sources and fixtures are staged additions, still uncommitted. build.gradle also has an unstaged implementation dependency on org.jetbrains:annotations:15.0; no current Java source uses it and no repositories block is declared. This was preserved for discussion, then removed and reverified in the follow-up above.
- Shell JAVA_HOME is unset and java resolves to Homebrew 27.0.1.0.3. The build toolchain requests Java 25 without pinning vendor/patch; wrapper properties pin Gradle 9.8.2 plus its distribution checksum. Project SDK, Gradle runtime JVM and application toolchain are separate settings to explain/verify.
- Unstaged diff whitespace check passes. The newly staged Windows wrapper produces CRLF-related trailing-whitespace reports under current Git settings; do not silently rewrite generated scripts. No staging, source/build edits, installations or configuration changes performed during this review.


- Resumed from local AGENTS.md, README.md and RESUME.md at the user's request: recap, existing setup verification, strategy demonstration and checkpoint update only, before more code. No implementation added, tools installed, or IDE configuration deliberately changed. JUnit remains deferred until discussion. Commit/push/merge still require explicit approval.
- Restored accessible [planning handoff](https://github.com/saharshpoddarorg/personal-digital-platform-planning/blob/main/RESUME.md), README, requirements, decisions 001–004, explorations 001–004, checkpoint and open questions. Requirements and design statuses remain authoritative there; documentation merges do not approve proposals. No private planning evidence copied here; no renewed historical audit.
- Live Git checks: local HEAD and remote codex/iteration-1 both 45abc5f0e10688ed1ed1d298428fc7b14db65bcb; remote implementation main fd0eb7b19ff2804f9f863fe23a6cfe3c963aa1c3; planning main 6505e63b02b3bf82ab377e48f8e5f392800918ae. GitHub search returned no open PRs in either repository. No checkout/reset, commit, push, PR or merge performed.
- Corrected import evidence: .idea/gradle.xml now links $PROJECT_DIR$. Live IntelliJ Project Structure shows the root plus main/test modules, project SDK Eclipse Temurin 25.0.5 and SDK-default language level; root module inherits that SDK. Local misc.xml specifies JDK_25 and compiler.xml targets 25. The old statement that no linked project exists is obsolete.
- Verification limit: gradle.xml has no explicit Gradle JVM/distribution override. Repeated UI state/focus interruptions prevented completion of the main module Sources inspection and Gradle settings inspection. Exact src/main/java marking, RecapCli IDE run recognition, and effective IDE Gradle JVM/Wrapper selection remain to be verified; imported modules alone do not prove all those details. No manual source-root marking or re-import attempted.
- Command-line verification succeeded with command-scoped JAVA_HOME selecting the existing SDKMAN Temurin 25.0.5: ./gradlew --version reports Gradle 9.8.2 / Java 25.0.5. Piped strategy into ./gradlew --no-daemon --console=plain --info classes run: BUILD SUCCESSFUL, compileJava UP-TO-DATE, application process explicitly used Temurin 25.0.5. Initial sandbox cache-lock restriction was resolved by an approved elevated run against the existing cache. This was a smoke run, not a fresh recompilation or JUnit suite.
- Observed result order: 1. Strategy pattern — Java example [samples/notes/strategy-pattern-java.md]; 2. Strategy pattern [samples/notes/strategy-pattern.md]. Order comes from sorted paths, not relevance. The CLI exits after listing; no choice or recap is displayed. Search normalizes case/whitespace and matches title substrings. NoteReference remains an opaque source-local value, not a stable identity or a path for CLI consumers to interpret.
- Still unfinished: selection, Other/free-text clarification and alternative-topic re-search, exact-reference validation, authored recap extraction/display with source, and missing-recap handling. Proposed next small step: add a choice loop mapping a number to an existing Match and Other/free text to another search; discuss explicit exact-reference syntax and source-owned resolution before adding it. Then display only the chosen fixture's authored Recap section and demonstrate the scope limitation and missing-material case. This is a proposal for discussion, not newly implemented behavior or a settled product scope.
- All existing uncommitted work retained: modified .gitignore/README.md/RESUME.md; untracked Gradle build/wrapper, src/ and samples/. This turn edits only RESUME.md; existing source/build/fixture contents were not edited. Local implementation is still absent from GitHub. Next: finish the remaining IDE checks when UI interaction is stable, then discuss the proposed small behavior increment before adding code.

## Earlier checkpoint — 2026-11-01

This section supersedes older setup/publication status below.

### Minimal build setup / log-off handoff — resume here

- The user authorized ONLY the minimal build setup before logging off: one Gradle project, pinned wrapper, existing CLI entry point, required downloads, output ignores, compilation/smoke run, and project-local IntelliJ import configuration. Feature work and iteration-1 design/code review remain explicitly paused. JUnit and additional test development are deferred. No global Java/shell configuration changes or reinstalls are authorized or performed.
- Added settings.gradle naming personal-digital-platform and build.gradle with the application plugin, Java 25 toolchain, existing RecapCli entry point, stdin forwarding and project-root working directory for run. No application dependency declarations, test frameworks, extra modules or unfinished feature behavior were added.
- Generated Gradle 9.8.2 binary wrapper with the existing installed Gradle, pinned distribution checksum 21bd5da2de49b642904077f38c0efdc7778e92b3ed0889392dca61b97e389607. Wrapper scripts/JAR/properties are intended for Git; .gradle/, build/ and out/ are ignored. Downloaded the wrapper distribution successfully; no JDK was downloaded.
- Verified with command-local JAVA_HOME selecting the existing Temurin 25.0.5: ./gradlew --version reported Gradle 9.8.2 and Java 25.0.5; ./gradlew --no-daemon --console=plain classes succeeded; ./gradlew --no-daemon --console=plain --info run with stdin strategy succeeded and displayed both Strategy notes. The run log confirmed the application used Temurin 25.0.5. README gives reproducible commands, a command-scoped local JDK example and IntelliJ import steps. No JUnit tests were added/run.
- Preservation checks: all eight pre-existing src/ and samples/ files are byte-for-byte unchanged; existing documentation changes retained; gradlew executable; output/cache ignore checks and git diff --check passed.
- IntelliJ import is pending verification: build.gradle was opened in the editor and the user was guided to Link/Load Gradle Project, select Wrapper and temurin-25.0.5.0+8, and await sync. At the last inspection, .idea/gradle.xml still had no linked project and the live IDE showed only the original plain Java module. UI automation was unavailable. Do not claim source recognition or IDE Gradle JVM verification until the import completes. Project SDK was previously verified as Temurin 25.0.5; that is separate from the Gradle JVM.
- Branch remains codex/iteration-1, HEAD 45abc5f; live remote tip verified at 45abc5f at this step's start. Existing sources/fixtures and README/RESUME changes plus .gitignore and new Gradle files are LOCAL, uncommitted and unpushed. No new PR or merge. IntelliJ configuration is local/ignored. No scheduled continuation.
- Next: finish/check IntelliJ import if still pending, then log off. On a later resume, read this local checkpoint, restore linked planning context, and ask whether to resume iteration-1 review/feature work. Do not resume features automatically. The public-safe iteration document and JUnit setup remain proposals/deferred work; existing requirements/capability/ideas records stay authoritative in private planning.

### Earlier log-off discussion (superseded by minimal-build scope above)

- The user paused for another day. They intend to review iteration 1 as a complete increment, rather than reviewing each class separately. Continue small explained changes, preserving the earlier implementation authorization; do not treat this review preference as approval of a complete architecture.
- Implemented locally: search-only CLI and the package/contract improvements described below. Selection, Other/free-text clarification, exact-reference validation, recap display and missing-recap handling are unfinished. Last checks passed as recorded below; no tests were rerun merely for this handoff.
- Latest discussion proposed keeping full requirements/capabilities/ideas and substantive design rationale authoritative in private planning, with a short public-safe docs/iteration-1.md for this increment's scope, acceptance examples and limitations. That public document has not been created; do not duplicate private planning evidence.
- Proposed next setup: one Gradle project, pinned wrapper, Java 25 and JUnit Jupiter tests under src/test/java. This would replace temporary checks with repeatable unit, Markdown integration and CLI behavior tests. The user has NOT yet answered the request to authorize this build/test setup and dependency downloads. No build files, wrapper or JUnit tests have been added. Persistent IntelliJ changes and tool installation remain separately gated; no reinstallation is needed.
- Next concrete action: restore local state and linked planning context, briefly confirm the pending Gradle/JUnit setup decision, then complete the authorized sample-only iteration for one combined review. Preserve experimental source scope and provisional identity/version decisions.
- At log-off, branch codex/iteration-1, HEAD 45abc5f. Local status shows README.md and RESUME.md modified, with samples/ and src/ untracked. These files are saved on this machine but NOT committed or pushed. The last verified remote tip was 45abc5f; remote state was not rechecked for this log-off. No new PR/merge, background work or scheduled continuation. Resume from this local RESUME.md; GitHub alone does not contain the implementation checkpoint yet.

### Package and search-contract review preparation

- At the user's request, replaced the temporary pdp package with io.github.saharshpoddarorg.personaldigitalplatform and responsibility packages: knowledge.search, storage.markdown and cli. This is a local implementation refinement, not approval of a multi-module architecture. No empty future-feature packages or shared dependency module were created.
- NoteSearch no longer exposes Path or IOException. Match carries a source-scoped NoteReference, title and human-readable sourceDescription. MarkdownNoteSearch owns file access and translates technical failures into NoteSearch.SearchFailure. CLI startup wires the adapter; terminal interaction accepts the interface.
- NoteReference is opaque to callers, not a durable identity guarantee. The fixture adapter currently uses filenames within its configured source. Stable identity, version checks and future reference resolution remain unsettled; no new product identity/storage policy was selected.
- Retained one existing IntelliJ module. No IDE settings changed; src/main/java source-root configuration remains pending. README explains the layout and updated compilation command. No Gradle build/wrapper or Java module descriptor exists.
- Validation: Java 25 compilation with all compiler lint checks passed; eight checks covered matches, case/whitespace, no matches, blank input, missing directory, end of input, invalid file encoding and filename fallback. A separate contract-only consumer compiled and ran without the Markdown adapter. Fixture hashes were unchanged. Checks used temporary files, not a committed automated suite.
- Local HEAD and live origin/codex/iteration-1 were verified at 45abc5f before editing. Java sources, fixtures and README/RESUME updates remain uncommitted; no new commit, push, PR or merge. Next: user review of NoteSearch, NoteReference, MarkdownNoteSearch and RecapCli before adding selection/free-text and recap behavior.

### First runnable search step

- The user gave the go-ahead for the small Java increment, then requested tooling clarification before proceeding. Java familiarity and small executable reviews guide implementation; other languages remain possible when concrete benefits justify them. Full architecture/API approval is not implied.
- Tooling inspection found no Gradle build, wrapper or linked IntelliJ Gradle project. IntelliJ has a plain Java module with Temurin 25.0.5 and Java 25 language level; its Gradle user home is the normal local cache directory. Shells inspected used Homebrew Java 27 because JAVA_HOME was unset. SDKMAN's current symlink pointed to an older Java 25 patch than the IDE selection.
- A process-local environment check verified installed Temurin java/javac 25.0.5 and Gradle 9.8.2 running on that JDK. No persistent shell/IDE settings or installations changed. This experiment compiles with --release 25; permanent runtime/build policy remains revisable. No repository environment-path configuration is needed.
- Implemented locally: NoteSearch Java interface, MarkdownNoteSearch title matching, and RecapCli input/output, plus three clearly labelled synthetic sample notes. Search uses case-insensitive title substrings, filename fallback and sorted paths, limited to the fixture directory. These are experiment conventions, not approved vault schema or search-quality defaults.
- Validated with Temurin 25.0.5: compilation, two Strategy matches, case/whitespace handling, no matches, blank input, end of input, and technical failure for missing sample directory. Sample hashes remained unchanged; git diff --check passed. These were temporary scripted checks, not a committed automated test suite. Run instructions are in README.md.
- Pending: match selection AND Other/free-text clarification, re-searching alternative topics, validating exact references, authored recap display/source, missing recap handling and demonstrating selected-note scope consequences. No AI execution or canonical vault access exists. The CLI explicitly identifies itself as search-only.
- Branch codex/iteration-1; local HEAD and live remote tip verified at 45abc5f before this step. That documentation commit was pushed; the current Java/fixture changes and README/RESUME updates are uncommitted. No new PR or merge. Further commits/pushes need explicit authorization.
- Next: review the small NoteSearch contract and the running search example together, then add selection/free-text handling within the already-authorized increment. Pause here for the pair-programming review, not another implementation-permission gate.

### IntelliJ context restoration

- Fetched origin and verified live main and codex/iteration-1 at fd0eb7b19ff2804f9f863fe23a6cfe3c963aa1c3. The local checkout was already clean on codex/iteration-1 with origin/codex/iteration-1 as its upstream; no switch or reset was needed. Local main remains older; use the fetched origin/main when comparing.
- Live PR checks confirm implementation PRs #1/#2 and planning PRs #6/#7/#8 are merged, with no open PRs in either repository at this check.
- Read current implementation main README/RESUME and the authoritative planning main handoff, requirements, decisions 001–004, explorations 001–004, checkpoint and open questions. Planning origin/main was fetched and verified at 6505e63b02b3bf82ab377e48f8e5f392800918ae; its older local working branch was left untouched. This was context restoration, not a renewed historical audit.
- No applicable AGENTS.md files were found during initial inspection. Subsequently added root AGENTS.md at the user's request, linking to existing records and recording lasting working instructions.
- Environment reports OpenJDK/java/javac 27.0.1.0.3 and Gradle 9.8.2. Maven is not on PATH. Gradle's initial sandbox native-library failure did not recur outside the sandbox. No tools were installed or IntelliJ configuration changed.
- Pending recommendation: use the installed JDK directly for a dependency-free CLI experiment, deferring a build tool and permanent Java baseline. A small explicit fixture convention (title heading plus authored recap section), title matching, and selected-note-only display are proposed experiment choices, not approved product formats or defaults.
- No Java implementation or runnable tests exist; no behavior tests were run. Next: obtain the user's go-ahead for the concrete sample-only CLI increment, then explain and implement small steps, run the success/clarification/failure examples, and discuss scope limitations.
- The user authorized committing and pushing the root AGENTS.md and restoration checkpoint together on codex/iteration-1. These documentation changes form this commit; verify its publication with git status and the remote branch tip when resuming. Documentation diff checks passed; no implementation was started and no unrelated local work was present. No new PR or merge is included in this step. Implementation approval remains pending.

- The user cloned this repository in IntelliJ and committed/pushed the root .gitignore on codex/first-recap-slice. It excludes .idea/, *.iml and .DS_Store. The remote diff was reviewed: only those ignore rules were added before this checkpoint update.
- Implementation PR #1 and planning PRs #6/#7 are merged. The user explicitly authorized creating and merging the setup/checkpoint PRs and creating a new working branch.
- The next working branch is codex/iteration-1, to be created from updated main after the setup PR merges. Verify its existence and current state remotely; fetch and switch locally without discarding changes.
- No platform Java code or runnable tests exist from this work. Java version, build tool and implementation structure remain undecided. IDE-generated files are local and ignored; no automated platform scaffolding has occurred.
- Next: read the planning records, inspect installed Java/build tools, explain the proposed first run, then agree the minimum setup and work through one small increment together. Do not treat branch/setup approval as authorization for a large autonomous implementation.
- Update this checkpoint after meaningful outcomes and before breaks; keep detailed design rationale in the private planning repository. Future implementation commits/pushes/merges require their applicable user authorization.

## Start here

1. Read this file and README.md, check current branches/PRs and local changes/instructions.
2. Read the [planning handoff](https://github.com/saharshpoddarorg/personal-digital-platform-planning/blob/main/RESUME.md) and its authoritative records. That repository is private; disclose access limitations rather than inventing its contents.
3. Briefly report what is implemented, what is only proposed, and the next small step. Do not restart the historical audit or require a finalized architecture.
4. If implementation is still unstarted, ask for the still-needed authorization to begin the first increment; then inspect existing Java/tools and explain the minimum setup before a small change.

## Current checkpoint

- The user created this PUBLIC repository on 2026-10-31, intending to showcase it on a résumé. Public visibility is intentional.
- The initial main README was verified. No platform implementation or runnable tests were produced in this session.
- The user requested durable resume checkpoints here and an update to the existing planning handoff.
- This request authorizes these documentation updates/publication through branches and PRs. It does not authorize implementation, tool installation, IntelliJ configuration or PR merges.
- Planning PR #6 was verified merged. Earlier design proposals remain proposals regardless of merge status.
- The separate canonical vault has not been created by this work and is not needed for sample-only experimentation.
- Keep public checkpoints limited to project context. Do not copy private knowledge, credentials or private planning evidence into this repository.

## Next proposed increment

A small local Java command-line experiment:

    Topic: strategy
    Execution: NON_AI
    1. Strategy pattern
    2. Strategy pattern — Java example
    Other: enter another topic or note reference

    Choice: 1
    Recap: [existing authored recap from the selected sample note]
    Source: samples/strategy-pattern.md

This is illustrative, not executed output. Search a few clearly labelled sample Markdown notes, allow match selection OR free text, then return existing authored recap material and its source. Samples are fixtures, not canonical vault knowledge. Alternative topics are searched again; exact references are validated; neither creates a note. Missing material and technical failures must be distinguished; no silent AI generation.

Selected-note-only scope is an experiment proposal, not an approved product default. Demonstrate its limitations before revisiting scope. Java is the first recommended candidate because the user understands it; version, build tool, dependencies and interfaces remain open. Inspect installed tooling before proposing installation. Do not generate a large scaffold or empty implementations for every mode.

## Working agreement

- PKM and Learning first; other domains remain future candidates.
- Pair program and explain one small behavior at a time: input, observable output, and relevant Java code together, roughly one screen where practical.
- Demonstrate -> discuss minimum design -> implement an authorized small increment -> run -> review -> record outcome.
- Distinguish accepted requirements, provisional choices, assistant proposals and unresolved questions.
- Interpretation and execution vary independently. Non-AI, bounded-AI and agent-led options are desired where useful; no requirement for three copies of every workflow. Mode is visible and is not permission.
- Authored knowledge differs from generated content and derived views. The vault must remain independently useful.
- Stable identity and exact reviewed-version checks are provisional defaults, not selected storage mechanics.
- Use branches and PRs, never direct main pushes. Commit/push and merge require their applicable explicit authorization; permission to edit is not blanket publication permission.
- Keep changes small and explained. Do not copy the experimental learning-assistant architecture.

## Checkpoint maintenance

Update this file after each meaningful completed step, design decision or change in direction, and before a planned break/handoff. Do not create a new resume file per session. Preserve detailed rationale in the authoritative planning records; keep this file a compact implementation checkpoint.

Record:
- branch, commit and PR links with live status checked at the time;
- implemented behavior versus proposed work, validation run and its result;
- outstanding local/uncommitted/unpushed work and where it lives;
- decisions and their status, authorization boundaries, blockers and next concrete action.

Publish authorized checkpoints through branches/PRs. An unmerged PR is not on main: provide its working resume URL and retain that branch while it is used as a handoff. After merge, README and main RESUME become the repository-root entry point. Check for newer branches/PRs on resume.

A checkpoint preserves recorded outcomes and pointers, not every chat sentence or unsaved action. No automatic background saving is configured. When an abrupt interruption happens, inspect Git/local state and open PRs before trusting the last checkpoint.

## Publication and resume entry point

Use main RESUME.md after verifying live publication state:
https://github.com/saharshpoddarorg/personal-digital-platform/blob/main/RESUME.md

The setup/checkpoint PR uses codex/first-recap-slice. Check its merge status before treating this checkpoint as published on main. The user authorized its merge. The next implementation branch is codex/iteration-1.

Planning remains authoritative for requirements, evidence and design history:
https://github.com/saharshpoddarorg/personal-digital-platform-planning
