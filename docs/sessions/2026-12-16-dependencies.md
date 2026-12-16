# 2026-12-16 · Dependency maintenance

**Accepted** — keep Gradle as the sole build tool and Maven Central as
the artifact repository. A Maven build remains deferred. Use stable
third-party releases with explicit, reviewable updates. Java stays on the
configured major. No changes to system tools or IntelliJ.

[PR #13](https://github.com/saharshpoddarorg/personal-digital-platform/pull/13)
builds on the JUnit migration in #12. It updates Gradle from 9.8.2 to
9.9.4 and adds Mockito Jupiter 5.25.0. JUnit 6.1.3 and JetBrains Annotations
26.1.0 already matched stable releases. Mockito verifies no calls to search
or read on EOF and input failures. The test-wide proxy mock maker supports
interfaces only and requires no JVM agent.

[Update commands](../../README.md#check-and-update-dependencies) use the same
directly pinned modules as the shared catalog. BOM members and transitive
dependencies follow their parent. The update task accepts three numeric
components, including major releases. Review compatibility before applying.
Normal builds never query the release services for upgrades.

Verified Gradle distribution and wrapper JAR checksums, the full offline
build, eight passing tests and no application runtime dependencies.
A disposable upgrade from older versions reproduced the expected registry
and wrapper. A failed Maven Central lookup preserved all original pins.
A repeat update left the current registry unchanged. Temporary fixtures
are outside the repository. See the [checkpoint](../../RESUME.md) for review order.
