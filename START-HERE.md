# Returning after a break? Start here

This is the five-minute orientation. Read [RESUME.md](RESUME.md) next for dated state and the next action.

## What we are building

A Personal Digital Platform, starting with personal knowledge management and learning.
We are learning software architecture by building small, understandable increments together.
The current program is a deliberately small Java recap experiment; it is not the whole product.

## Which repository is for what?

| Repository | Role | How to use it |
|---|---|---|
| [personal-digital-platform](https://github.com/saharshpoddarorg/personal-digital-platform) | Public implementation, runnable examples and implementation records | Work here on a branch; README explains build/run |
| [personal-digital-platform-planning](https://github.com/saharshpoddarorg/personal-digital-platform-planning) | Private authoritative requirements, ideas, decisions and historical evidence | Its START-HERE.md is the product/ideas map; disclose an access gap |
| [learning-assistant](https://github.com/saharshpoddarorg/learning-assistant) | Earlier experiments and source evidence | Consult specific sources linked by planning; do not copy its architecture automatically |

A separate canonical knowledge vault is accepted direction, but has not been created by this work. Sample notes are fixtures.

For interrupted work, check [current work](docs/work/current.md) and [iteration 002](docs/iterations/iteration-002.md) first.

## What can I run today?

Try [exploration](README.md#explore-related-notes) on the review branch to return from a detour. For quick lookup, run `strategy` → `2` to see an authored recap and source. Try a different topic
or a displayed reference instead of a number. The application flow is
`Application → RecapCli → RecapWorkflow → MarkdownNoteRepository`. Only NON_AI runs.
See [README](README.md) for exact commands and [iteration 001](docs/iterations/iteration-001.md) for scope and evidence.

## Where are the ideas and decisions?

The private planning [overview](https://github.com/saharshpoddarorg/personal-digital-platform-planning/blob/main/START-HERE.md)
routes to the existing 62-group capability inventory, requirements U01–U30, decisions 001–004,
explorations, historical alternatives and questions O01–O17. These are preserved ideas with
mixed evidence/status, not 62 approved implementation tasks. Access the planning repository;
do not copy private evidence into this public project.

Implementation-specific choices and their rationale are in [iteration 001](docs/iterations/iteration-001.md).
Historical checkpoints remain under [docs/history](docs/history/implementation-checkpoints.md).

## What to do when returning

1. Read AGENTS.md, this page, RESUME.md and the active iteration record.
2. Inspect local changes, current branch and live PR/remote state. A stale checkpoint must not override live evidence.
3. Read planning's overview and relevant records when the product direction is unclear.
4. Get a short recap: goal, last working example, what changed, pending decisions and next small action.
5. Re-run the existing example if needed, then agree the next increment. Do not redesign everything to restart.

Paste into either chat, with this checkout accessible:

> Read AGENTS.md, START-HERE.md, RESUME.md and the active iteration record. Verify local/Git and live PR state without discarding changes. Restore relevant private planning context. Tell me what works, what is pending, which ideas matter now, and the next small action. Start with a recap and demonstration; do not assume old proposals are approved. Follow docs/continuity.md and update the records as we work.

The chat histories are not shared. Files transfer recorded outcomes, not every sentence.
Local-only edits require authorized publication or an explicit file transfer to reach another machine.
