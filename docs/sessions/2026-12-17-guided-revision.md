# Guided revision · 2026-12-17

Start from implementation #23 (9bd3977) and planning #17 (e934268), both
open at the start. Branch codex/guided-revision in both repositories.

Try a Strategy note, start a check, answer in your own words and explore a
related example. Returning should show the original question, response and
guidance without another lookup. A note draft and revision response have
different lifetimes. Store each exercise on the return stack. Visit history
and session labels retain only the activity and title. No new progress store.

Use up to three numbered authored pairs, one at a time. Reveal for comparison
without grading. Skip advances without requiring an answer. Keep explicit
mode checks, source access guards, existing quick lookup and dismissal rules.
First verify the revision state and fixture reader, then integrate navigation.

The offline build passed 131 cases. The Markdown reader uses existing section
rules for numbered pairs 1–3, omitting incomplete pairs. The original three-
argument RecapNote constructor remains available. A revision owns its response
and reveal phase. Neither AI mode may start an authored fallback.
Next connect activity frames, direct resume and session switching.

CLI integration passed the existing 131 cases. Use a StudyFrame on the same
return path as lookup results. /resume unwinds to the nearest active check
without adding history. /recap opens the captured note as a detour. Back from
a check leaves it. Next verify nested questions, stale notes and revoked access.

The first integrated build passed 144 cases, including mixed sessions, nested
checks, invalid input, missing pairs, access loss and a question-only change.
Review found that adding questions to RecapNote equality also affected draft
warnings. Keep full equality for refresh while only comparing visible note
fields for the existing draft warning. Add coverage before packaging.

## Verification and next review

Clean offline Java 25 / Gradle 9.9.4 build and simulated CRLF suite each
passed 144 cases, no skips. The packaged README example restored question
two, the submitted text and its comparison after a nested Java exercise and
switching sessions. The sample files stayed byte-identical during execution.
Both unavailable modes returned 2 without a question. Tests also cover
changed guidance on refresh, blank answers, restart, history, draft isolation
and access denial before resume. IntelliJ launch was not tested.

RecapNote now includes immutable question pairs. The original three-argument
constructor supplies an empty list. Equality includes these pairs, but draft
warnings compare the title, source and recap alone. The question limit and
numbered headings are sample conventions. Do not treat guidance as a score.

Review a paused check versus a completed one. Next decide whether to keep
answers from previous questions and what explicit consent, source-version
and access checks would be required for a cross-run checkpoint. Until then
closing the process, leaving a check or restarting cannot recover that state.
