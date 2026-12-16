# 2026-12-16 · Markdown and CLI constants

The user requested a review of local Java edits, cohesive commits and a PR.
Started on main at `09ef1ea` with 13 unstaged production files and #15 merged.
[PR #17](https://github.com/saharshpoddarorg/personal-digital-platform/pull/17)
opened from `codex/recap-constants-formatting` with code through `171c889`.
The working tree was clean after the code push. This checkpoint follows separately.

## Proposed for iteration 001

- Review the five private instance helpers in `e3abb0b` independently of the
  whitespace-only changes in `db9b182`. Static helpers remain viable because
  these methods currently use only their arguments.
- Keep the lowercase suffix with the repository and the heading syntax with
  MarkdownNote (`5a15d15`). A FileTypes interface would publish the only
  adapter’s rule. Revisit sharing if another caller needs the same behavior.
- Keep Other and the compiled numeric pattern in RecapCommandSyntax (`171c889`).
  The CLI still treats note references as opaque. Product scope is unchanged.

## Verification and next step

All 18 initial tests passed. The offline Gradle build with tasks rerun on Java 25
passed 19 tests with zero skips. The new test checks search and lookup for
`example.md`, `upper.MD`, `backup.md.txt` and `nomd`. Direct CLI checks verified
numbered Strategy selection, mixed-case Other followed by memory and direct
reference lookup. Review #17 alongside the separate open [#16](https://github.com/saharshpoddarorg/personal-digital-platform/pull/16).
Merge requires explicit approval.
