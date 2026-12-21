#!/usr/bin/env bash
set -euo pipefail
cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.."

jar=gradle/wrapper/gradle-wrapper.jar
if command -v sha256sum >/dev/null; then
    digest=$(sha256sum "$jar")
else
    digest=$(shasum -a 256 "$jar")
fi
digest=${digest%% *}

case "${1:-}" in
    '')
        expected=$(cut -d ' ' -f 1 "$jar.sha256")
        ;;
    --refresh)
        version=$(sed -n 's/^projectGradleVersion=//p' gradle.properties)
        [[ $version =~ ^[0-9]+\.[0-9]+\.[0-9]+$ ]] || { echo 'Invalid Gradle version' >&2; exit 1; }
        url="https://services.gradle.org/distributions/gradle-$version-wrapper.jar.sha256"
        expected=$(curl --proto '=https' --proto-redir '=https' -fsSL --retry 2 --max-time 30 "$url")
        ;;
    *)
        echo 'Usage: ./scripts/verify-wrapper.sh [--refresh]' >&2
        exit 2
        ;;
esac

if [[ $digest != "$expected" ]]; then
    echo 'Gradle wrapper JAR checksum mismatch. Inspect the wrapper before running Gradle.' >&2
    exit 1
fi
if [[ ${1:-} == --refresh ]]; then
    printf '%s  %s\n' "$expected" "$jar" > "$jar.sha256"
fi
echo 'Gradle wrapper JAR verified.'
