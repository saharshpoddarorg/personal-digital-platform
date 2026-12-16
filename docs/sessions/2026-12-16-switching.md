# 2026-12-16 · Independent explorations

A learner who opens Memory while comparing Strategy notes may want to work on
both independently. Back handles a related detour. Sharing one stack would
mix unrelated histories and a reset would discard the original choices.
Try /new, /sessions and /switch N in exploration mode. A process-local number
makes a third session reachable without introducing names or a persistence format.
Keep each path and history together and restore the prompt from the active view.
No extra workflow engine is needed for selecting an existing view.

The trial starts at merged #18 with 25 passing cases. Check that switching never
reads a source again, never creates a visit and cannot leak numbered choices.
Review source freshness, saved drafts and privacy before designing disk recovery.

## Evidence

The CLI owns session selection. Each navigation object retains the current
view label with its snapshot so the session list stays correct after Back.
A visit log alone would show the last visited note after leaving it.
Tests cover three independent paths, blank, malformed, oversized and unknown
numbers, fresh choices and no repeat reads. Both offline builds passed all
33 cases on Java 25. The manual Strategy → Memory → Strategy run showed
only Strategy in session 1 history. Quick lookup stopped after one selection.

The user requested one-word project recovery. Repository instructions now
route Resume through both checkpoints and active PRs without a prior conversation.
This restores development context. The sample still discards sessions on exit.
Next test a changed note while away and compare snapshot return with a fresh read.
