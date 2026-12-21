# Architecture after implementation #39 and planning #29

**Merged baseline** — implementation 04f8be8 and planning 8139fb6.
[Merge receipt and tests](../sessions/2026-12-21-architecture.md) ·
[Work stack](work-stack.md) · [Earlier findings](2026-12-21-review.md)

This document records the original assessment. The
[local implementation record](../sessions/2026-12-21-checkpoints-and-build.md)
tracks the subsequent five steps and validation.

## Review scope and module decisions

The source scan and Java 25 jdeps review covered 168 production files,
25 test files and 28 production packages. Compiled production had 835
direct internal type pairs. The source scan added seven potential pairs
including constants and enum cases. Test classes had 303 pairs. There
were no project or package cycles. This is a static inventory with
targeted reading and runtime probes. It cannot establish every runtime
path or detect every reflective dependency.

| Area | Evidence and recommendation |
|---|---|
| notes | No project dependencies. Keep the note contracts, matching and text rules independent of storage. |
| study | 32 compiled edges to notes, 20 visible in API signatures. Keep the API dependency. Keep session rules here and persistence limits supplied by app. |
| app | 198 compiled edges to study and 52 to notes. Own the CLI, adapters and composition here. The installed runtime contains only the three project JARs. |
| Workflow and presentation | StudyWorkflowEngine, StudyTransitionPresenter and ExplorationCommands reference 53, 41 and 39 project types. Their exhaustive dispatch accounts for much of this. Split when policy changes independently or another client needs it. |
| Checkpoints | The slot guard and operation-local verification work. Encoding failures still lose their cause at the CLI. Address this first. |
| Markdown and storage | Keep publication checks immediately before linking the copy. Measure repeated lookup and inspection costs before caching. Never reuse verified views across operations. |
| Tests and delivery | All 293 tests passed locally. Independent study build, three-project checks, installed sample and hosted Linux passed. Windows and IntelliJ remain unverified. |

## Proposed next increment · Explain why a pause failed

A fresh installed launcher with an isolated home gave the following results.
Each failure was retried under a different valid name. No failed attempt
published a file. A previous valid checkpoint stayed byte-identical.

| Input | Result |
|---|---|
| 65,535 ASCII bytes in an objective | Saved |
| 65,536 ASCII bytes or 21,846 three-byte characters in an objective | Field overflow |
| 1,024 repetitions of a Strategy search followed by Back | Saved |
| 1,025 repetitions of the same pair | History overflow even though the path was empty |
| 17 sessions with 62,000 ASCII bytes per objective | Payload over 1 MiB despite each field fitting |

Every failure advised checking storage and trying another name. Back
removes a frame but retains a visit. The history example isolates that
difference. A naming change cannot repair any of these conditions.

1. Begin with boundary tests for a failed pause, live state, subsequent
   correction, retry and unchanged earlier file. Keep a duplicate-name
   case as a control. Exercise a long path separately from retained history.
2. Let the writer identify field, path and history failures and the bounded
   buffer identify total size. Use typed reasons specific to writing.
   Preserve reader errors for malformed files. Never parse exception messages.
3. Translate those reasons at CheckpointCommands into specific notices.
   Name the affected session or field when known. Omit values, paths and
   raw exceptions. Preserve the existing source-access and storage paths.
   Test non-ASCII input using modified UTF-8 byte counts.
4. Keep v1–v4 bytes and memory-only behavior unchanged. Do not silently
   truncate, prune, reset or raise limits. A later decision can consider
   earlier warnings and non-destructive ways to reduce history.

## Proposed build ownership

Keep build policy next to the code that consumes it. No extra Gradle
project, separate Git repository, binary vendor directory or Maven build
is justified by the current dependency graph.

| Concern | Current owner and recommended treatment |
|---|---|
| Gradle 9.9.4 | Commit gradlew, gradlew.bat, the wrapper JAR and properties including the distribution checksum. Keep downloaded distributions outside Git. |
| Java 25 | Keep the major in gradle.properties. Use installed developer JDKs and CI provisioning. Use the same compiler provider for jdeps. |
| Maven Central | Gradle resolves artifacts here. No Maven executable or pom.xml is needed. Use a managed proxy if rate limits recur or policy requires an approved source. |
| Dependency declarations | Retain gradle/versions.gradle, settings.gradle and the module build files. The generated catalog and explicit update script already share a registry. Avoid a second version list. |
| JetBrains annotations 26.1.0 | Compile-only in all modules. |
| JUnit BOM 6.1.3 | Align JUnit tests in all modules. The launcher belongs on the test runtime classpath. |
| Mockito 5.25.0 | Test-only in app and study. Keep the shared proxy mock maker there. No Mockito in notes. |
| third_party | Add provenance, license or exception records only when needed. For an unavoidable unavailable artifact, record origin, license, digest and update owner before considering vendoring. |
| bld and bin | Use ignored build directories and the generated app/build/install distribution. Keep authored maintenance scripts under scripts. Publish deliverables as release artifacts. |

**Confirmed inconsistency.** The root build and module compilation use the
checked-in registry. [Architecture checks](../../gradle/architecture.gradle)
read an overridable project property instead. Running
`./gradlew --offline -PprojectJavaVersion=24 verifyArchitecture` selected
compiler 25 but requested 24 for jdeps and failed on a machine without 24.
An invalid string failed even earlier. Reuse the root compiler provider.
Test both overrides and the ordinary clean build. Installing 24 would mask
the drift.

**Next build safeguards.** Inspect direct and transitive resolution for
compile, test, test runtime and delivery. Trial reviewed verification
metadata and lockfiles in a separate increment. Verification checks
artifact identity, locking records selected versions, and caching improves
availability. Check wrapper JAR integrity separately from the distribution
checksum. Exercise a clean cache, a warmed offline build and an intentional
version change through the maintenance workflow. Keep the process small
enough to review. The first hosted run hit a Maven Central 429, subsequent
runs passed. One incident does not warrant operating a mirror.

**When to reconsider.** Shared build logic can move to an included build
when scripts need independent tests or reuse. A Java platform can align
constraints for several independently released consumers. Publish a
catalog or convention plugin if multiple repositories must share it.
A managed artifact repository or offline bundle becomes useful for
restricted networks, repeat outages or retention requirements. None
of these responsibilities belongs in the application runtime.

Gradle documents [wrapper ownership](https://docs.gradle.org/current/userguide/gradle_wrapper.html),
[requested versions](https://docs.gradle.org/current/userguide/version_catalogs.html),
[dependency locking](https://docs.gradle.org/current/userguide/dependency_locking.html),
[verification](https://docs.gradle.org/current/userguide/dependency_verification.html),
[caching](https://docs.gradle.org/current/userguide/dependency_caching.html)
and [platform constraints](https://docs.gradle.org/current/userguide/java_platform_plugin.html).
