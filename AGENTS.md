# Working instructions

## Before every increment, including ongoing chats

Reconcile both repositories before coding, even when the prompt only says
proceed. Fetch both default branches, inspect local clones, stashes, active
branches, merged and open PRs and compare code and tests with both handoffs.
For stacked PRs check the base and actual contents on main. A merged child
can still be absent there. Preserve concurrent edits. Record unresolved
access gaps and recover missing records on a review branch.
Update affected architecture discussions, decisions and alternatives,
iteration map, open questions, current work and RESUME links before moving
on. Distinguish proposals, experiments, merged behavior and unfinished work.
Capture verification and the next action after each meaningful step.

## Resume without prior chat

Treat “Resume”, “retry”, “continue” or a project link alone as a request to
restore this project. Use the repositories as the durable source of truth.
Work as an architecture partner and pair-programming mentor. Explain one
small example, implement the next authorized step, verify it and checkpoint.
Keep deferred reviews visible. A resume request grants no new permissions.

1. Inspect local work, untracked files, stashes, upstream and recent commits.
   Verify both live default branches and open PRs, including drafts. Compare
   the last checkpoint with merged PRs. Read relevant in-progress records from
   the PR head even when the editor is on main. Check for pushed branches
   awaiting a PR after an interruption. Do not treat every old branch as active.
   If offline, state what is unverified. Preserve concurrent work.
2. Read AGENTS.md, START-HERE.md and RESUME.md in both repositories. In
   [implementation](https://github.com/saharshpoddarorg/personal-digital-platform)
   also read README.md, docs/work/current.md, docs/continuity.md and the linked
   active iteration and session. In [planning](https://github.com/saharshpoddarorg/personal-digital-platform-planning)
   read reviews/current-checkpoint.md, design/discussions/README.md, the relevant
   discussions, design/explorations/006-session-memory.md, reviews/iteration-map.md
   and reviews/open-questions.md. Verify access before drawing conclusions.
3. Give a short recap of what works, what changed, unfinished work, decisions,
   alternatives and the recommended next action. Distinguish main, review
   branches and local work. Confirm side effects before retrying. If no action
   is authorized, identify the decision needed. Never require a chat transcript.
4. Update the owning records at each meaningful step. Before stopping, check
   that someone with only these repositories can locate the current example,
   rationale, verification, unresolved decisions and first unfinished action.
   Include links to any work still on a branch and disclose local-only changes.

- Read [README.md](README.md) and [RESUME.md](RESUME.md) when starting or resuming work. Follow their links to the authoritative planning records; disclose access gaps rather than inventing missing context.
- Preserve accepted, provisional and proposed distinctions. A documentation merge does not approve every design proposal it contains.
- Pair program through small changes: explain the behavior and relevant code before each meaningful change, run it where applicable, and discuss what was learned.
- Respect the approval boundaries recorded in RESUME.md and planning: obtain authorization for implementation increments, tool installation and IntelliJ configuration. Within an agreed increment, proceed with routine reversible steps without repeatedly asking. Commits/pushes and merges require explicit authorization; use branches and PRs.
- This repository is public. Keep private knowledge, credentials and private planning evidence out; link to authoritative records instead of copying their contents.
- Inspect applicable instructions, local changes and live Git state before acting. Never discard, reset or overwrite unrelated work.

## Durable continuity agreement

- Keep [RESUME.md](RESUME.md) current after meaningful discussions, decisions,
  implementation steps and validation, and before pauses or handoffs. Capture
  useful outcomes even when no code changes. Checkpoint edits are authorized as
  part of ongoing work; existing commit/push/merge approval rules still apply.
- Record the user's requirements, preferences, constraints and corrections;
  decisions marked **accepted**, **provisional**, **proposed**, **deferred** or
  **superseded**; important alternatives and why they were chosen or deferred;
  unresolved questions, useful ideas and backlog candidates; what actually works,
  what remains incomplete and validation results; current authorization boundaries;
  branch, commit/PR status and staged, unstaged or untracked work; and the next
  concrete step with any input needed from the user. Never promote suggestions
  to agreements.
- Keep RESUME.md concise, with current state and next actions first. Move detailed
  rationale/history into appropriate durable records and link to them. Keep
  private planning authoritative for requirements, ideas and design history;
  keep this public repository public-safe. Do not duplicate the entire conversation
  or discard useful rationale. Maintain one current RESUME.md, not one per session.
- Reconcile outdated statements so current instructions are distinguishable from
  history. Preserve superseded decisions and the reasons for superseding them.
- On resume, read AGENTS.md, RESUME.md, README.md and relevant linked records, then
  verify actual local/Git state, live remote state and relevant PRs. Record newer
  instructions that exist only in the conversation. Surface conflicts and access
  gaps rather than guessing; never overwrite unrelated work.
- Before a handoff, report what was saved and where, what remains only local,
  and any context that could not be persisted. Include a short ready-to-paste
  resume message. Local records do not reach another checkout until explicitly
  authorized publication or transfer; distinguish local state from GitHub state.
- Do not claim automatic background saving or guaranteed preservation of every
  chat sentence. Checkpoints preserve useful outcomes and pointers, not a transcript.

## Restart and iteration records

- On a long-break resume, read START-HERE.md and the active docs/iterations record as well as RESUME.md. Follow docs/continuity.md for session start/close, discussion-only capture, templates and publication reconciliation.
- Keep RESUME.md a current checkpoint, not an accumulating diary. Use dated docs/sessions records for meaningful outcomes and docs/history for superseded snapshots.
- After a PR state change, verify live status and correct stale publication instructions through the authorized branch/PR workflow. Do not infer that a merged PR completes an iteration or approves every proposal.

## Recovering interrupted work

A short “retry” or “resume” in this project means first read [the current work
record](docs/work/current.md) and [continuity protocol](docs/continuity.md).
Check local edits, branches, stashes and live PRs before continuing the first
unfinished authorized action. Preserve unrelated edits. Save intent and discussion
before implementation, then refresh the work record at each meaningful boundary.
Record failed checks and unpushed work immediately. Respect publication scope.

## At every meaningful step, without a reminder

Before changing behavior, write a short dated Markdown entry in `docs/sessions/`
or extend the relevant one. Describe the concrete problem and example, what
prompted the choice, alternatives considered and why each was rejected or
deferred. Label experiments and give a reason to revisit them. Include the
discussion behind a conclusion, even when the outcome is to change nothing.
After each implementation or verification step, record evidence, failures and
the first unfinished action in the linked checkpoint before starting more work.
Check the final diff against the record. Keep detailed reasoning in one place
and link to it. Respect the public/private boundary and publication permissions.

## Shared behavior

When changing a rule, check its other callers across production code, tests
and tooling. Give repeated decisions a focused owner. Preserve intentional
differences with examples and tests. Record meaningful extractions, exceptions
and verification in the active session record.

## Java changes

Follow [Java conventions](docs/java-conventions.md). Keep readable method
chains on one line through column 121. Wrap longer chains with leading dots. Run
tests after each logical change and separate formatting from behavior.

## Interrupted requests

On the next turn after a limit reset or interruption, recover outstanding
requests from the conversation and current checkpoint. Verify prior side
effects before retrying. Finish pending authorized work before beginning
new work unless the user changes priorities. Record any remaining blocker
and the first unfinished step. A reset grants no new permissions.

## PDP logout

When the user says **PDP logout**, follow [the project skill](.agents/skills/pdp-logout/SKILL.md).
If skill discovery or the link is unavailable, use the implementation
continuity protocol and both repositories' instructions. Finish authorized
work or record the interruption, reconcile live Git and active branches,
resolve handoff conflicts, and check both the engineering stack and the
planning checkpoint across product, redesign, capabilities and open decisions.
Keep private material in planning. Verify both restart paths, state what is
local or published and give the prompt **Resume**. This shorthand alone
grants no commit, push or merge permission and does not sign out of accounts.
