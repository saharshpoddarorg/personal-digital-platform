# 2026-12-16 · Helper placement review

The user asked whether regex, string and Markdown operations should move to
utility classes. **Accepted for this increment** — keep each rule with its caller until a coherent
responsibility needs a separate owner. A shared numeric check would obscure
why a displayed choice accepts `+1` while `/switch +1` is invalid. A shared
trim would risk changing exact reference identifiers.

Keep the local early return for quick lookup. Use a private static
parseSwitchSession helper in RecapCommandSyntax, a named ASCII session-number
pattern, and one stripped copy for navigation. Pass the original line to
parseRequest. RecapSessions owns range checks. Keep filename and file access
rules in MarkdownNoteRepository and authored text rules in MarkdownNote.
Revisit a dedicated reader if decoding or file access becomes independently
reusable. No new dependency or product decision.

The initial review covered `f5adc75` on `codex/exploration-restart`. Implementation #19 and
planning #13 merged. The four then-unstaged CLI files (RecapCommandSyntax,
RecapCliMessages, RecapNavigation and RecapOutput) also appear in
[draft #20](https://github.com/saharshpoddarorg/personal-digital-platform/pull/20).
The navigation enum and help both required reconciliation.
[Planning #14](https://github.com/saharshpoddarorg/personal-digital-platform-planning/pull/14)
is also a draft.

## Approved follow-up on draft #20

The user authorized the proposed parser refactor, conventions, verification,
commits, push and PR description update. No merge. Integrated the local
early return and formatting with the refresh command, help, stored request
and snapshot messages at `061e363`. Exploration stays optional and file reading
stays in the existing adapter.

An initial live probe used a filename ending in a space after `.md`.
It did not meet the exact suffix rule. The repeat used a filename with a
leading space and a valid Markdown suffix. An extra trailing space in the
reference caused a miss as expected. The parser test separately checks
that both ends of an identifier are preserved.

The integrated CLI (`fd3d482`) and seven regression cases (`1b37725`) passed
all 43 tests. After extracting session parsing (`519e11a`), the offline
Java 25 Gradle build reran all tasks and passed all 43 without skips.
The CLI accepted `+1` for a note, rejected `/switch +1` and accepted a tab
and `001` for session 1. Refresh found no change and Back restored the list.
After editing the temporary file in session 2, switching to 1 showed Original,
refresh showed Revised and Back showed Original. Project fixtures were unchanged.
The [conventions](../java-conventions.md#where-helpers-belong) record the rule.
Review the draft before any merge.
