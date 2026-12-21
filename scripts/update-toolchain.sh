#!/usr/bin/env bash
set -euo pipefail

# Resolve paths relative to this script, including repository paths with spaces.
project_root=$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.." && pwd)
cd -- "$project_root"

if [[ $# -gt 1 || ($# -eq 1 && $1 != --latest) ]]; then
    echo 'Usage: ./scripts/update-toolchain.sh [--latest]' >&2
    exit 2
fi

run_project_gradle() {
    ./gradlew --no-daemon --console=plain "$@"
}

phase='checking the bootstrap Java installation'
report_result() {
    result=$?
    if [[ $result -ne 0 ]]; then
        printf '\nToolchain update failed while %s.\n' "$phase" >&2
        echo 'Check the error above and JAVA_HOME/Gradle compatibility.' >&2
        echo 'Files already generated are retained for review; no automatic rollback or commit.' >&2
    fi
    if git rev-parse --is-inside-work-tree >/dev/null 2>&1; then
        echo 'Current tooling file status (includes any pre-existing changes):'
        git status --short -- gradle.properties settings.gradle build.gradle gradle/versions.gradle \
            gradle/dependency-updates.gradle gradle/verification-metadata.xml gradle/wrapper \
            app/gradle.lockfile notes/gradle.lockfile study/gradle.lockfile gradlew gradlew.bat scripts/ || true
    fi
}
trap report_result EXIT

if [[ -n "${JAVA_HOME:-}" ]]; then
    bootstrap_java="$JAVA_HOME/bin/java"
else
    bootstrap_java=$(command -v java) || { echo 'Set JAVA_HOME to an installed JDK.' >&2; exit 1; }
fi
"$bootstrap_java" -version

phase='checking the existing wrapper before running Gradle'
./scripts/verify-wrapper.sh

library_pins() {
    grep -E 'Version=' gradle.properties | grep -vE '^project(Java|Gradle)Version='
}
previous_libraries=$(library_pins)
if [[ ${1:-} == --latest ]]; then
    phase='checking stable Gradle and library releases'
    run_project_gradle updateDependencyVersions
fi

phase='validating settings and locating the installed Java toolchain'
run_project_gradle -Dorg.gradle.java.installations.auto-download=false checkToolchain

phase='generating the requested wrapper configuration with the current Gradle'
run_project_gradle wrapper --rerun-tasks

phase='refreshing wrapper launchers with the requested Gradle'
run_project_gradle wrapper --rerun-tasks

phase='checking the refreshed wrapper'
if ! ./scripts/verify-wrapper.sh >/dev/null 2>&1; then
    ./scripts/verify-wrapper.sh --refresh
fi

if [[ $(library_pins) != "$previous_libraries" ]]; then
    phase='refreshing dependency locks and verification metadata for changed libraries'
    run_project_gradle --refresh-dependencies --write-locks --write-verification-metadata sha256 \
        :notes:dependencies :study:dependencies :app:dependencies
    echo 'Review updated locks and verify new artifact checksums before committing.'
fi

phase='verifying Gradle and running the full build'
./gradlew --version
run_project_gradle -Dorg.gradle.java.installations.auto-download=false verifyToolchain build --rerun-tasks
echo 'Toolchain update verified. Review the changes before committing.'
