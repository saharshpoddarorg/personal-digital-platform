# Interrupted explanation · 2026-12-16

Reviewed #20 after merge. The IntelliJ changes already reconciled the overlapping
parser and help edits. The active view owns numbering, Other applies to one line,
and startup, input, lookup, exploration and formatting have separate owners.
NoteReference preserves exact text, rejects blank values and lets isBlank fail
on null. The merged baseline at 3af55cf passed all 80 cases locally.

Try writing a short explanation for Strategy, switching away and returning
after a revision. A draft belongs to one CLI session. Tying it to the top
view would lose it on Back. Putting it in visit history would expose text in
a listing. Keep the original typed note snapshot for comparison and require
explicit discard before starting a replacement. No note write or durable save.

The user requested names that distinguish implementation from proposed architecture.
RecapSessions selects by number. Introduce RecapSession for the selected
exploration's state. RecapNavigation still owns only the path and visits.
Keep RecapExploration for coordination and RecapWorkflow for a single lookup.
No generic engine or platform-wide session API is justified by this example.
