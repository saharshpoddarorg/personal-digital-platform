---
name: pdp-logout
description: Prepare a long-break handoff for Personal Digital Platform when the user says PDP logout, asks to wrap up before logging off, or requests an end-of-session checkpoint across implementation and planning.
---

# PDP logout

Finish the authorized request first unless the user wants an immediate stop.
Treat logout as a project checkpoint. Leave accounts and applications alone.

1. Locate both checkouts by Git origin, starting with the current workspace.
   Read both AGENTS, START-HERE and RESUME files, the implementation
   [continuity protocol](../../../docs/continuity.md) and the planning
   reviews/current-checkpoint.md. Compare live default branches, open PRs
   including drafts, recent merges and local state. Check worktrees, stashes,
   untracked files, unpublished commits and branch-only notes. Verify stacked
   changes actually reached main. Preserve unrelated work.
2. Resolve stale or contradictory handoff instructions. Distinguish merged
   behavior, tested branch work, personal review and proposals. Record the
   smallest reproducible example, evidence, failed checks, decisions,
   alternatives, blockers and the first unfinished action with its owner.
   When a request is interrupted, record completed side effects before retrying.
3. Refresh the public work stack, current work, iteration, session and concise
   RESUME. Reconcile the private planning checkpoint and iteration map with
   requirements, design decisions, open questions, capability inventory and
   deferred ideas. Cover product and learning, redesign, refactoring, tooling
   and verification. Update changed owners and link unchanged sources. Keep
   private evidence out of the public repository.
4. Check diffs, links, examples and relevant tests. Verify that a reader can
   start with either RESUME and recover without chat or a temporary checkout.
   Respect the user's current publication scope. If explicitly authorized,
   commit cohesive changes, push review branches and create or update the
   paired PRs. Verify remote heads and checks. Never infer merge authority.
   Otherwise report what remains local and any durability risk.
5. End with the two best restart links, remaining work, authorization gaps,
   and the single prompt **Resume**. A repeated logout should reconcile
   changes and reuse open work without creating duplicate PRs or diary entries.
