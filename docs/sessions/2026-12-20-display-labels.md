# Display labels and constants · 2026-12-20

Implementation #30 merged at 66259ad. Planning #21 merged at a2074e6.
No PR was open at review. Use a separate worktree on
`refactor/cli-display-labels` from main. The primary checkout has an
independent local topic-validation edit that changes a tested exception.

## Label ownership

The user requested that CLI help and cleanup warnings abbreviate the
home directory in one place. SampleStudy resolves the actual path and
supplies its final directory name. Avoid resolving a personal home
directory to construct help text. A general path formatter would have
only one use. Replace the public sample display helper with a directory
name accessor and document that source change. Check both messages and
the default save location independently of production constants.

Review repeated Java strings and grammar fragments next. Preserve the
distinction between terminal text, Markdown conventions and saved bytes.

All 223 tests passed on the original implementation with the
new display regression. Move the home prefix and shared pause notice
to RecapCliMessages now.

All 223 tests passed after moving the display label. The literal
review also found three ways of printing a closed outcome. Inspection
hard-coded labels and other paths used enum names. Put the English
labels with the session formatter, pass typed outcomes through the CLI,
and keep the serializer's persisted labels independent.

223 passed with assertions for inspection, session listing and
attempted switches. The active marker also appears in the legend.
Derive both from one marker and keep inactive rows aligned.

223 passed with the active marker shared. The Markdown reader
already names the Recap heading. Keep the numbered Question and Answer
prefixes beside it so the sample file grammar is visible together.
Leave individual CLI sentences, punctuation, JDK property keys and
single-use temporary file arguments at their point of use.

The clean build passed all 223 tests after grouping headings.
Next compare CLI transcripts, saved bytes and the public signature
difference with 66259ad. Verify CRLF and links before publication.

## Verification

All 223 tests passed with simulated CRLF. Java 25 lint and the package
dependency check passed. Compared with 66259ad, the only removed public
signature is `SampleStudy.saveDirectoryLabel()`. See the
[Java migration](../../README.md#sample-wiring-and-note-lookup).
The sample v1/v2 file bytes and transcripts matched and both versions
restored each other's saves. Separate processes confirmed matching help,
session lists, closure and inspection output. The personal lifecycle
walkthrough remains the next product review.

Published [PR #31](https://github.com/saharshpoddarorg/personal-digital-platform/pull/31)
for review against main. No merge requested. All 126 local links and
anchors in the changed Markdown passed verification.
