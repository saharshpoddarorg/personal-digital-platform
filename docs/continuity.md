# Continuity protocol

Purpose: return after weeks away and recover the goal, choices, evidence and next step in minutes.
This is a working documentation process, not an automatic memory service.

## One home for each kind of information

| Information | Authoritative location |
|---|---|
| Stable orientation and repository roles | START-HERE.md |
| Current state, active iteration, authorization, publication and next action | RESUME.md |
| How to build/run current code | README.md |
| Lasting agent working rules | AGENTS.md |
| Iteration goal, acceptance examples, progress and local technical rationale | docs/iterations/iteration-NNN.md |
| Significant session outcomes and evidence | docs/sessions/YYYY-MM-DD-topic.md |
| Product requirements, alternatives, ideas and open questions | Private planning: requirements/, design/, discovery/, reviews/ |
| Old implementation snapshots | docs/history/; explicitly historical |

Do not duplicate a complete backlog in the implementation repository. Preserve the existing K/L/G/E,
U, O and decision IDs. A new idea should first be matched to existing planning records.
Only create another iteration when the current work is closed or deliberately split; a new chat is not a new iteration.

## Start a session

1. Read AGENTS, START-HERE, RESUME and the active iteration; follow relevant planning links.
2. Inspect local branch/HEAD, status including untracked files, live remote and relevant PRs. Preserve unrelated work. Report unavailable checks.
3. Summarize: purpose, last completed behavior, changed decisions, pending choices and next concrete action. Give a short runnable example when useful.
4. Separate implemented, tested, merged and user-reviewed. None implies all the others.
5. Confirm scope only where needed. Do not revive paused work or repeat already-granted authorization for routine steps.

## Capture during work, including discussion-only sessions

After a meaningful outcome, update its authoritative record and the current checkpoint.
Record user corrections promptly; do not wait until token/context exhaustion.

Decision entry: `ID/topic | date | accepted/provisional/proposed/deferred/superseded | outcome | reason | alternatives | user/source evidence | affected requirement/capability | follow-up`.

Idea entry in private planning: `existing capability ID or new stable idea ID | need/example | origin | candidate/proposed/accepted/deferred/rejected | unresolved question | next evaluation trigger | iteration link if scheduled`.
Do not copy a whole historical inventory or silently convert a candidate into an accepted task.
When access is unavailable, record a public-safe pointer and an explicit unresolved capture gap; do not silently drop it.

A session record is for substantive outcomes, not every tool call. Include what did NOT get settled.
Supersede decisions with reasons and retain the old rationale. Reference evidence rather than duplicating private source text.

## Close or pause a session

- Reconcile RESUME and iteration state with actual code and validation. Remove stale current next steps; archive useful prior rationale.
- Update affected planning records if scope/requirements/ideas changed. Report any inaccessible record or unsaved context.
- Record changed files, branch/HEAD, tests and results (or not run), uncommitted/unpushed work, relevant PR state, open questions and exact next action.
- Check Markdown links and diff whitespace for documentation changes; run behavior checks appropriate to code changes.
- Report what is local, committed, pushed, PR-open or merged. Do not call local-only work backed up on GitHub.
- Follow existing explicit publication permission. Before ending, offer publication of the concrete reviewed checkpoint if it is needed for another checkout.
- After an authorized merge, recheck live state. Never leave “PR open” as an undated current instruction. A post-merge metadata fix uses another authorized branch/PR, not a direct main push. Until fixed, the dated live-state receipt outranks the older checkpoint snapshot.
- Give one short resume message and the correct current link. No new chat is required merely because work paused.

## Iteration template

Create docs/iterations/iteration-NNN.md only for a real agreed iteration:

    # Iteration NNN — observable outcome
    Status: proposed / active / paused / complete / superseded
    Goal and example input/output:
    In scope / out of scope:
    Requirements/capability links:
    Acceptance table: example | implemented? | verified? | evidence
    Decisions and alternatives with status/reason:
    Remaining questions/dependencies:
    Review outcome and completion/deferral reason:

## Session template

Use one topic-specific file for a substantive session; append if the same session resumes:

    # YYYY-MM-DD — topic
    User intent and scope:
    Starting branch/commit and publication state:
    Outcomes and linked changes:
    Decisions/status/reasons and alternatives:
    Ideas captured and authoritative locations:
    Validation performed/results/limits:
    Unresolved questions and unrecorded-context gaps:
    Ending local/remote/PR state:
    Next concrete action and required input:

## Restart prompt

> Read AGENTS.md, START-HERE.md, RESUME.md and the active iteration. Check local/Git and live PR state, restore relevant planning context, and give me a five-minute recap: goal, completed work, pending work, ideas/decisions and next action. Preserve unrelated changes. Record meaningful outcomes as we proceed. If the records conflict, explain the evidence before acting.

Files do not transfer unsaved chat history. Coordinate one editing session per checkout; inspect new edits before switching assistants. No automatic background capture, exhaustive historical recovery or cross-chat synchronization is claimed.

## Interruptions during development

Keep [one current work record](work/current.md). Before editing, record the
goal, branch/base, decisions, approved scope and next check. Update the first
unfinished action as work advances. Link durable private discussions to planning,
iteration acceptance examples to docs/iterations and dated evidence to docs/sessions.
When publication is approved, push small checkpoints before long phases. Never
assume a final request to save will arrive. Keep credentials and personal data out.

On retry compare the work record with actual state. Run `git status --short --branch`,
`git diff`, `git diff --cached`, `git stash list` and `git log -5 --oneline`.
Inspect untracked files too. Check the remote branch and PR, then rerun incomplete
checks. If the recorded action already succeeded, reconcile the record before
continuing. If a requested external effect is uncertain, verify it before retrying.
Files saved only on one machine remain local. A sudden stop can lose unsaved
discussion. This protocol is independent of the sample application's runtime state.

## Short logout request

Use **PDP logout** or [`$pdp-logout`](../.agents/skills/pdp-logout/SKILL.md).
This includes current product and design work in planning as well as
architectural follow-ups, maintenance and working examples. If automatic
discovery is unavailable, follow the linked instructions directly.
Add **commit, push and open paired PRs** for remote publication. Check
actual permission and existing PRs each time. A later **Resume** should
work from either repository and must check review branches until merged.
