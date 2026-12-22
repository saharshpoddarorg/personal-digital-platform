# Exploration recovery · 2026-12-22

PRs #42 and #32 merged at dddbd70 and 4bbf8bd after clean reviews.
Both main trees match their PR heads. Implementation CI passed, planning
had no checks and 1,430 relative links passed. The user authorized local
implementation of [steps 1 and 2](../architecture/after-41.md).

## Ordinary lookup failures

A malformed file can end an exploration before a queued pause. Keep
the existing typed denial distinction. Recover at the interactive
lookup and refresh boundary only. Catching every loop failure would
risk retrying broken input or showing a cached draft after denial.
Three new ordinary lookup cases failed on main as expected. Refresh and revocation controls passed.

Offline rerun passed all 308 tests. Malformed searches and direct reads now
allow a successful retry and pause. Numbered choices survive ordinary failure.
Confirmed denial still ends the run without exposing the previous draft.

## Pause diagnostics

An inactive stale frame can block a fresh pause, yet the old message suggests
another filename. Distinguish stale data, unreadable source, invalid name,
collision and storage at the point where each can be identified. Preserve
typed size limits and fatal denial. During the last check prefer the first
full-view owner when an earlier slot retained only a title. Keep one lookup
per request per pass. Identify collisions at link creation so a directory
failure cannot be mistaken for a duplicate. No overwrite or partial saves.
Seven targeted CLI cases failed on the previous generic message and source path handling.

All 313 tests passed after adding typed pause diagnostics. The final review
will exercise a second writer creating the destination at publication,
confirm the cause and slot on the Java API, and isolate result mapping from
the persistence workflow. Keep the file store's existing collision subtype.

The enhanced suite passed all 314 tests, including the competing writer
and direct exception assertions. The competing file stayed intact and
the abandoned temporary file was removed. Next verify installed behavior.

## Final checks

Both clean offline builds with installDist passed 314 tests each (7 notes,
39 study, 268 app, none skipped), including the invalid project override
run. The independent study build and dependency maintenance fixtures passed.
Installed CLI probes preserved a draft through failed search and direct
lookup, accepted the queued pause and identified the stale session on retry.
Capacity and closure probes passed. No checkpoint format or restore changes.

The user authorized paired PRs. Verify both heads and checks before
requesting merge approval. The next proposed
increment (3) checks encoded history fields before navigation changes state.
Personal review of iteration 002 remains open. Compare a prior named save
with outcome-only closure before choosing archive behavior. Windows,
IntelliJ import and live dependency upgrades remain unverified.

## Publication review

Reviewed the lookup changes in e887bfc and pause handling in ad1a11c.
The CLI renders the problem and session number only. The exclusive link
operation distinguishes another writer from a blocked save directory.
Both clean builds passed again with 314 tests each and no skips. The
independent study build, launcher probes and maintenance checks passed.
See [current work](../work/current.md) for the paired review status.
