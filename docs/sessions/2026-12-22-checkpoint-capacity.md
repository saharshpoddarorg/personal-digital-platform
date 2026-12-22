# Checkpoint capacity · 2026-12-22

The reviewed trees for implementation #43 and planning #33 reached main at
46cf1ee and 7ae6b9e. Both local branches start there. Steps 3 and 4 are
authorized for local implementation and verification.

## Permanent visits

A 65,536-byte topic poisons history even after Back. Keep count and content
admission together in navigation before any mutation. Supply the storage
rule from app so study and memory-only exploration stay format independent.
Use the same factory on fresh starts and recovery. Bound the scan to the
first overflowing code unit. Serializing every session per lookup would
make lookup time depend on unrelated work. Retain the writer's own checks.

All eight new cases failed on the merged implementation and passed with
admission enabled. All 322 tests passed. Coverage includes exact and one-byte
overflows for ASCII, NUL, CJK and surrogate pairs, note references and
titles, restarts, restored drafts, and fresh reopen after a title changed.

## Aggregate recovery

1,024 searches of 512 bytes followed by Back still store each topic twice.
Shortening editable text cannot make that history fit. Measure the writer's
actual bytes, including status tags and headers, without buffering data past
the existing cap. Attribute history entries and editable text separately.
No trimming, automatic splitting or format change. An explicit single-slot
save could preserve a sibling but cannot save an oversized slot. Renumbering
to 1 would lose the original identity while placeholders would invent
outcomes. Defer until numbering, retention and confirmation are agreed.

The two aggregate CLI cases failed on the previous blanket advice. After
metering, all 323 tests passed. The report identifies the largest slot and
a candidate for edits, which may be different. Check each layout at the
exact limit and one byte over before closing the review.

## Final verification

All four layouts retained their frozen bytes and passed tests immediately
below, at and above 1 MiB. Session subtotals plus the header matched the
full over-limit count. Closed slots, approvals, multibyte drafts and
answers were included. Removing one of six frames allowed a retry under
the same name with all six visits intact.

Two clean offline builds on SDKMAN Java 25 passed all 327 tests each
(7 notes, 39 study, 281 app, zero skipped), including an invalid project
override. The independent study build, wrapper, architecture checks,
dependency maintenance fixtures and installed CLI checks passed. The
launcher accepted a 65,535-byte topic, rejected the next byte and a CJK
overflow, and saved a sibling in each run. The 1,024-search example
reported 1,061,888 history bytes in session 1, zero editable bytes and
no save. The next command worked. Closure, source rechecks, revocation
tests and lookup recovery remain green.

The meter retains at most 1 MiB of encoded payload. It continues counting
after overflow, so failed oversized saves can take longer than a fail-fast
write. No extra serialization occurs during navigation. Windows and
IntelliJ remain unverified.

## Publication review

An isolated checkout of the visit changes in 0be0692 passed 322 tests.
With the payload changes in e61aee0, both clean builds again passed all
327 tests. The installed 1,024-search example still refused publication
and left the prompt usable. Wrapper and maintenance checks passed.

[Implementation #44](https://github.com/saharshpoddarorg/personal-digital-platform/pull/44)
and [planning #34](https://github.com/saharshpoddarorg/personal-digital-platform-planning/pull/34)
opened from `fix/checkpoint-capacity` against their respective main branches.
Review both heads before requesting merge approval.
