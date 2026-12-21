# Checkpoint failures and build consistency · 2026-12-21

Reconciled both clones, stashes and PRs. Main unchanged at 04f8be8 and
8139fb6. Retained pending documentation. Local implementation authorized
for the five items in the [stack](../architecture/work-stack.md).
Publication remains separate.

## Pause limits

After 1,025 searches and Back operations, a new name cannot reduce
history. Use typed encoding failures and format them at the CLI. Preserve
wire bytes, reader errors, access checks, storage failures and live work.
Avoid string matching or including user text from encoding exceptions.
The four targeted scenarios failed with the old generic notice as expected.

The first full suite passed. Review found a second modified UTF-8
encoding path in the source digest. Cover it separately from user input.

All 297 tests passed after covering source digest overflow and successful
retry. Existing wire fixtures, access and source checks remain green.

## JDK selection

Use the root compiler provider for the architecture tool. An independent
property lookup let -PprojectJavaVersion=24 select a different jdeps.
Use SDKMAN through process-local JAVA_HOME. Keep Linux CI portable and
avoid installing software or changing shell defaults.

Both SDKMAN JDKs (25.0.3 and 25.0.5) passed verifyArchitecture.
Gradle --info showed the same compiler and jdeps installation even with
24 and invalid override values. All 297 tests passed. No local SDKMAN
or IDE settings changed.

## Dependency verification

Keep the version catalog. Baseline SHA-256 metadata for the ordinary
build and compare pinned artifacts with fresh copies. No dependency
upgrades. A generated list by itself only records the original cache.

Offline generation produced 32 entries. A cold Maven Central build
blocked on the missing JUnit BOM POM, which the warm cache did not
read. Regenerate against refreshed metadata, check for mismatches and
retest with another empty Gradle user home.

Refreshed generation added the BOM POM only. A second empty dependency
cache passed the full strict build. All 33 entries matched both independently
downloaded Maven Central caches. These checks establish a baseline for
future drift, not independent publisher authentication.

## Resolution locks

Lock the compile and runtime classpaths for main and test in each
module. Strict mode detects missing lock state. Keep unrelated Gradle
tool configurations independent. Generate the initial locks, rerun
without write flags and exercise failure cases in a disposable copy.

Strict locks generated for all twelve classpaths. Clean and isolated
builds passed. In a disposable copy, a missing notes lock, a conflicting
annotations lock and a false artifact checksum failed independently.

## Wrapper integrity and availability

The official 9.9.4 wrapper JAR checksum matched the local JAR. Use the
pinned Gradle setup action for CI wrapper validation before executing
Gradle and read-only PR cache access. Check a fresh download and an
offline retry. Keep maintenance explicit and exercise it away from
the user's checkout.

A mutated wrapper JAR failed the standalone script. Published checksum
refresh passed in a disposable copy. Changing JetBrains annotations
from 26.1.0 to 26.0.2 there updated all three locks and verification
metadata. An offline clean build of that copy passed. Project pins
and user caches were not replaced.

The pinned update-toolchain helper passed end to end in a disposable
project. Final review added an exact 65,535-byte non-ASCII boundary
test and checked an oversized objective in an inactive session.

With locks enabled, a new empty dependency cache passed the strict
clean build on the installed Gradle distribution. All 33 files matched
the checked metadata. An offline clean rebuild with no build-cache
reuse and a conflicting invalid property passed all 298 tests.

## Final review

The normal wrapper repeated the standalone study build without app and
the clean verifyToolchain build installDist. All 298 cases passed
(7 notes, 39 study, 252 app), zero skipped. The installed launcher
passed Strategy lookup, the three slot guards and exact limit probes.
The custom Java client reported the configured save and copy targets.
Failed writes preserved the old file. Tests retain the v1–v4 fixtures.
The scripts passed Bash syntax checks and the workflow parsed as YAML.
CI now uses the pinned [Gradle setup action](https://github.com/gradle/actions/tree/e8fca55a592a1b6a1217db26eec54c8faaf5aceb/setup-gradle).
Hosted CI was pending at this point. Windows and IntelliJ remain unverified.

The current checkout uses SDKMAN Temurin 25.0.5 for final validation.
The isolated cache tests used the installed Gradle 9.9.4 executable
and newly downloaded dependencies. They did not reinstall the JDK or
download a fresh Gradle distribution. No actual dependency versions
changed. See [maintenance](../../README.md#verify-and-reproduce-a-build)
and the [work stack](../architecture/work-stack.md). Publication details follow below.

Validated 398 local documentation links across 15 changed Markdown
records. Both repositories passed diff whitespace checks. The wrapper
launchers, JAR, distribution settings and version registry are unchanged.

## Publication review

User authorized cohesive commits and both PRs. Verified both bases
remain at 04f8be8 and 8139fb6 with no intervening open PRs or stashes.
Recheck the complete build, negative JDK override and launcher probes
before publishing. Merge requires separate authorization.

The publication run passed all 298 cases (7 notes, 39 study, 252 app)
with no failures, errors or skips. Standalone study, clean distribution,
wrapper checksum, offline rebuild with an invalid override, package
checks, installed sample, separate destinations, slot limits and size
probes all passed. The five implementation steps are ready for review.

## Published review branches (historical)

[Implementation #40](https://github.com/saharshpoddarorg/personal-digital-platform/pull/40)
and [planning #30](https://github.com/saharshpoddarorg/personal-digital-platform-planning/pull/30)
opened against main from `docs/post-merge-architecture-39`. The committed
implementation archive also passed 298 tests. Both PRs were subsequently
reviewed and merged as recorded below.

[Hosted Linux verification](https://github.com/saharshpoddarorg/personal-digital-platform/actions/runs/50755179191) passed on
implementation 0336ac0, including wrapper checks, standalone study,
the full build, offline rebuild and installed launcher. This handoff
update changes documentation only. Windows and IntelliJ remain unverified.

## Merge receipt

[Implementation #40](https://github.com/saharshpoddarorg/personal-digital-platform/pull/40)
and [planning #30](https://github.com/saharshpoddarorg/personal-digital-platform-planning/pull/30)
merged at 0259c01 and bc4b1c2. Both main trees matched their reviewed
heads. No review threads or remaining open PRs. [Linux verification](https://github.com/saharshpoddarorg/personal-digital-platform/actions/runs/50755406391)
passed on e5068f1. Planning had no checks. Repeated the clean and offline
builds on SDKMAN Java 25 with the invalid override, 298 tests passed,
zero skips. Independent study build, wrapper check, 33 artifact digests,
launcher probes and 398 local documentation references passed.

[Main CI](https://github.com/saharshpoddarorg/personal-digital-platform/actions/runs/50756710441)
passed on 0259c01. The [post-merge review](../architecture/after-40.md)
records the dependency inventory and three disposable probes. A title
change escaped publication checks after Back, history overflow blocked
a sibling save and 20 historical searches ran again on each operation.
These are follow-up proposals. No runtime changes were made.

Local handoff verification passed across both repositories. Checked 314
relative links in 13 Markdown files and reviewed whitespace changes.

## Dependency discussion

The [item 4 proposal](../architecture/after-40.md#third-party-ownership-and-repeatable-updates)
compares centralized dependency ownership with a separate infrastructure
module. Static inspection found a retry gap after pin writes. No upgrades,
implementation or tool installations. Rechecked both main revisions and
merged PRs. No open PRs. The first recovery proposal remains next.
