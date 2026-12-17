# Iteration 002 · Explicit access denial · 2026-12-17

Merged #21 (091b9b7) and planning #15 (37fcb6f) have the same trees as their
review heads. Both active checkouts and the separate IntelliJ checkout were
clean. The older stash was left intact.

Try a note, /draft Example, /new, the same note, then /refresh after permission
is withdrawn. The existing refresh recovery lets /switch 1 restore the cached
note and /draft print text. For this sample, propagate explicit denial to the
existing fatal CLI boundary. End the invocation with a path-free message and
exit 1. Keep ordinary failed refresh and missing-note behavior. Test both search
and lookup. This does not revalidate cached views before each display.

Use RecapCliSession for temporary state and RecapSessionSwitcher for numbered
selection. Keep RecapWorkflow for one operation. No general workflow engine,
persistent lifecycle or authorization provider is introduced.

## Baseline

The rename-only clean build passed all 100 tests. With two sessions on a
temporary note, removing read permission before /refresh produced a path-bearing
error and exit 0 after /switch 1, /draft and /history displayed retained data.
Next verify that explicit denial ends both search and note refresh safely.
