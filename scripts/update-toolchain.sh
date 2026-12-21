#!/usr/bin/env bash
set -euo pipefail

cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.."
root=$PWD
usage() {
    echo "Usage: $0 [--latest [TARGET] [--allow-major] | --prepare | --verify] [--offline]" >&2
    exit 2
}

mode=toolchain
target=all
major=false
offline=false
case ${1:-} in
    --latest)
        mode=latest
        shift
        if [[ $# -gt 0 && $1 != --* ]]; then target=$1; shift; fi
        if [[ ${1:-} == --allow-major ]]; then major=true; shift; fi
        ;;
    --prepare|--verify) mode=${1#--}; shift ;;
esac
if [[ ${1:-} == --offline && $mode != latest ]]; then offline=true; shift; fi
[[ $# == 0 ]] || usage

run_gradle() {
    if $offline; then set -- --offline "$@"; fi
    ./gradlew --console=plain -Dorg.gradle.java.installations.auto-download=false "$@"
}

phase='checking the wrapper'
finish() {
    result=$?
    if [[ $result != 0 ]]; then
        echo "Failed while $phase. Inspect the diff before retrying with fixed pins." >&2
    fi
    if [[ -n ${stage:-} ]]; then rm -rf -- "$stage"; fi
}
stage=''
trap finish EXIT
./scripts/verify-wrapper.sh
if [[ ! -s gradle/verification-metadata.xml ]]; then
    echo 'Restore the reviewed dependency verification file before continuing.' >&2
    exit 1
fi
if [[ $mode == verify ]]; then
    phase='verifying reviewed dependencies and running tests'
    run_gradle verifyToolchain build --rerun-tasks
    exit 0
fi
if [[ $mode == latest ]]; then
    phase='discovering eligible releases'
    run_gradle updateDependencyVersions "-PupdateTarget=$target" "-PallowMajor=$major"
fi

phase='checking the installed compiler'
run_gradle checkToolchain
version=$(sed -n 's/^projectGradleVersion=//p' gradle.properties)
checksum=$(sed -n 's/^projectGradleSha256=//p' gradle.properties)
wrapper=gradle/wrapper/gradle-wrapper.properties
refresh=false
if ! grep -Fxq "distributionUrl=https\\://services.gradle.org/distributions/gradle-$version-bin.zip" "$wrapper" ||
        ! grep -Fxq "distributionSha256Sum=$checksum" "$wrapper"; then
    refresh=true
    if $offline; then echo 'Wrapper refresh requires online verification.' >&2; exit 1; fi
fi

# Work against a snapshot. Never run application code while preparing new trust data.
if $refresh || [[ $mode != toolchain ]]; then
    phase='snapshotting build inputs'
    mkdir -p build
    stage=$(mktemp -d "$root/build/prepare.XXXXXXXX")
    inputs=(gradle.properties settings.gradle build.gradle gradle/*.gradle scripts/verify-wrapper.sh)
    libraries=(gradle/verification-metadata.xml)
    for project in notes study app; do
        inputs+=("$project/build.gradle")
        libraries+=("$project/gradle.lockfile")
    done
    wrappers=(gradlew gradlew.bat gradle/wrapper/gradle-wrapper.jar gradle/wrapper/gradle-wrapper.jar.sha256 "$wrapper")
    files=("${inputs[@]}" "${libraries[@]}" "${wrappers[@]}")
    for file in "${files[@]}"; do
        mkdir -p "$stage/base/$(dirname "$file")"
        if [[ -f $file ]]; then cp -p "$file" "$stage/base/$file"; fi
    done
    cp -R "$stage/base" "$stage/work"
    cd "$stage/work"
    if $refresh; then
        phase='refreshing and checking wrapper launchers'
        run_gradle wrapper --rerun-tasks
        # The bootstrap Gradle can still emit its own verified JAR on the first pass.
        ./scripts/verify-wrapper.sh || ./scripts/verify-wrapper.sh --refresh
        run_gradle wrapper --rerun-tasks
        ./scripts/verify-wrapper.sh --refresh
    fi
    if [[ $mode != toolchain ]]; then
        phase='preparing fixed library versions'
        run_gradle --write-locks --write-verification-metadata sha256 resolveLockedLibraries
        if grep -q '<also-trust' gradle/verification-metadata.xml; then
            echo 'Conflicting artifact digests. Review the existing checksums independently.' >&2
            exit 1
        fi
        run_gradle --offline resolveLockedLibraries
    fi
    cd "$root"
    phase='checking for concurrent edits'
    for file in "${files[@]}"; do
        if [[ -e $file || -e $stage/base/$file ]]; then
            cmp -s "$file" "$stage/base/$file" || { echo "Changed during preparation: $file" >&2; exit 1; }
        fi
    done
    phase='publishing prepared build files'
    for file in "${libraries[@]}" "${wrappers[@]}"; do
        if [[ -f $stage/work/$file ]] && ! cmp -s "$file" "$stage/work/$file"; then
            echo "Updating $file"
            mv "$stage/work/$file" "$file"
        fi
    done
fi
if [[ $mode == toolchain ]]; then
    phase='verifying the toolchain and running tests'
    run_gradle verifyToolchain build --rerun-tasks
else
    echo 'Review pins, locks and independently verify new checksums. Then run ./scripts/update-toolchain.sh --verify.'
fi
