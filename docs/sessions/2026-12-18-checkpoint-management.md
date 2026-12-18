# Checkpoint management · 2026-12-18

Implementation #25 integrated the earlier drafts at f3f752a. The previous
[review](2026-12-17-integration.md) verified 175 cases twice. Preserve the
v1 format, separate storage and source verification, and optional study
reader. The trial adds management and explicit alternatives after a changed
source. Keep strict restore intact. Next verify scope and deletion.

Storage enumerates candidate names. The checkpoint service verifies v1 scope
and checksum before listing or deleting. Retention uses last modification
age, with review at 30 days. Next connect per-session inspection and recovery.

The loop keeps inspection and listing available before restore. Recovery
requires fresh entry. Verify exact session return and fresh lookup separately.

The Java 25 clean build passed all 175 pre-existing tests. Next run the
management cases and verify the packaged two-process walkthrough.
The retention test initially omitted the checked access failure. Added the declaration before rerunning.

## Verification and next review

Java 25 clean build and simulated CRLF each passed all 183 tests, none
skipped. In an isolated home four Java processes saved two open responses,
changed one question between runs, recovered the unaffected session,
reopened the updated note without its answer and verified exact return
after reinstating the original source. Confirmed deletion left live work
intact. Foreign scopes, invalid files, symlinks, denial and unsupported modes
were also tested. The v1 codec did not change.

Keep saves until explicit deletion. The 30-day reminder is provisional.
Review recovery of unaffected frames within one changed session next.
External file changes can race verification. No secure erasure, automatic
expiry or reconstruction of missing source text is promised.
