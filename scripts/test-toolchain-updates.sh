#!/usr/bin/env bash
# Run after the regular build has warmed the Gradle cache.
set -euo pipefail
cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.."
root=$PWD
fixture=$(mktemp -d "${TMPDIR:-/tmp}/pdp updates.XXXXXXXX")
trap 'rm -rf -- "$fixture"' EXIT
cp -R gradle gradle.properties settings.gradle build.gradle gradlew gradlew.bat scripts "$fixture"
for project in notes study app; do
    mkdir "$fixture/$project"
    cp "$project/build.gradle" "$project/gradle.lockfile" "$fixture/$project/"
done
cd "$fixture"
run_update() {
    ./scripts/update-toolchain.sh "$@" > update.log 2>&1 || { cat update.log; return 1; }
    if grep -Eq '> Task .*:(test|compileJava|wrapper)( |$)' update.log; then
        echo 'Library preparation unexpectedly ran build or wrapper tasks.' >&2
        return 1
    fi
}
expect_unchanged() {
    for file in gradle.properties gradle/verification-metadata.xml notes/gradle.lockfile study/gradle.lockfile app/gradle.lockfile gradle/wrapper/* gradlew gradlew.bat; do
        cmp "$root/$file" "$file"
    done
}

# Simulate the checkpoint immediately after a pin edit and again after writing locks.
mv notes/gradle.lockfile missing.lock
run_update --prepare --offline
cmp missing.lock notes/gradle.lockfile
metadata=gradle/verification-metadata.xml
annotations=$(sed -n 's/^jetbrainsAnnotationsVersion=//p' gradle.properties)
awk -v version="$annotations" '
    /<component group="org.jetbrains" name="annotations"/ && index($0, "version=\"" version "\"") {skip=1}
    !skip
    /<\/component>/ {skip=0}
' "$root/$metadata" > "$metadata"
if cmp -s "$root/$metadata" "$metadata"; then exit 1; fi
run_update --prepare --offline
expect_unchanged
run_update --prepare --offline
expect_unchanged
if grep -q '^Updating ' update.log; then exit 1; fi

# A second hash for an existing artifact must never become trusted silently.
sed 's/sha256 value="[a-f0-9]*"/sha256 value="0000000000000000000000000000000000000000000000000000000000000000"/' \
    "$root/$metadata" > "$metadata"
cp "$metadata" rejected.xml
if ./scripts/update-toolchain.sh --prepare --offline > update.log 2>&1; then exit 1; fi
cmp rejected.xml "$metadata"
cp "$root/$metadata" "$metadata"

# Substitute only the network reader in this disposable checkout.
install_fixture_reader() {
    awk '/^def fetchMetadata/ {while ((getline line < "releases") > 0) print line; skip=1}
     !skip; /^}/ {skip=0}' "$root/gradle/dependency-updates.gradle" > gradle/dependency-updates.gradle
}
cat > releases <<'FIXTURE'
def fetchMetadata = { String url ->
    assert url.contains('/org/junit/junit-bom/')
    '<metadata><versioning><versions><version>1.1.2</version><version>1.2.0-rc1</version>' +
        '<version>2.0.0</version></versions></versioning></metadata>'
}
FIXTURE
install_fixture_reader
sed 's/^junitVersion=.*/junitVersion=1.1.1/' "$root/gradle.properties" > gradle.properties
./gradlew dependencyUpdates -PupdateTarget=junit
grep -qx 'junitVersion=1.1.1' gradle.properties
./gradlew updateDependencyVersions -PupdateTarget=junit
grep -qx 'junitVersion=1.1.2' gradle.properties
./gradlew updateDependencyVersions -PupdateTarget=junit -PallowMajor=true
grep -qx 'junitVersion=2.0.0' gradle.properties
./gradlew updateDependencyVersions -PupdateTarget=junit
grep -qx 'junitVersion=2.0.0' gradle.properties
# A combined selective upgrade must converge on the project's already cached release.
junit=$(sed -n 's/^junitVersion=//p' "$root/gradle.properties")
sed "s/^junitVersion=.*/junitVersion=${junit%%.*}.0.0/" "$root/gradle.properties" > gradle.properties
sed "s/<version>1.1.2</<version>$junit</" gradle/dependency-updates.gradle > candidate
mv candidate gradle/dependency-updates.gradle
run_update --latest junit
expect_unchanged
# A repeated bulk discovery against the same releases must be a no-op.
cat > releases <<'FIXTURE'
def fetchMetadata = { String url ->
    def value = { key -> requiredVersion(key, releasePattern) }
    if (url.startsWith('https://services.gradle.org/')) {
        return groovy.json.JsonOutput.toJson([current: true, 'final': true, broken: false,
            version: value('projectGradleVersion'), checksum: requiredVersion('projectGradleSha256', sha256Pattern)])
    }
    def dependency = managedLibraries.values().find { url.contains('/' + it.module.split(':')[1] + '/') }
    assert dependency
    "<metadata><versioning><versions><version>${value(dependency.key)}</version></versions></versioning></metadata>"
}
FIXTURE
install_fixture_reader
for pass in 1 2; do
    run_update --latest
    expect_unchanged
    if grep -q '^Updating ' update.log; then exit 1; fi
done
echo 'Dependency maintenance checks passed.'
