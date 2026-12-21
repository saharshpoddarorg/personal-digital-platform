# Returning after a break? Start here

**Resume** restores the [current handoff](RESUME.md). **PDP logout**
runs the [two-repository checkpoint routine](.agents/skills/pdp-logout/SKILL.md). Add “commit, push
and open paired PRs” to request publication. Merge is separate.

See the [active checkpoint](docs/work/current.md) for current status and verification.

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

Start with the [tested return example](docs/work/current.md) and [architecture work stack](docs/architecture/work-stack.md). For the refactoring review, follow the [sample enhancement](README.md#review-and-apply-a-sample-enhancement)
and [checkpoint layouts](README.md#how-a-checkpoint-identifies-its-layout).
The [current work record](docs/work/current.md) lists the tested revision
and remaining review questions.

For the personal walkthrough, start with the [session lifecycle review](docs/sessions/2026-12-20-return-to-lifecycle.md#first-unfinished-review).
Compare closing a session with saving it and returning to an outer question.

[Try guided revision and nested detours](README.md#guided-revision-and-nested-detours) in a single run.

Try [restarting under the same objective](README.md#restart-under-the-same-objective) and [keeping an explanation across a switch](README.md#keep-an-explanation-during-a-detour).

Try [cold recovery](README.md#pause-and-restore-across-runs) with fictional samples.

Try [exploration](README.md#explore-related-notes) to return from a detour. For quick lookup, run `strategy` → `2` to see an authored recap and source. Try a different topic
or a displayed reference instead of a number. The application flow is
`Application → RecapCli → RecapWorkflow → MarkdownNoteRepository`. Only NON_AI runs.
See [README](README.md) for exact commands and [iteration 002](docs/iterations/iteration-002.md) for current scope and evidence.

## Where are the ideas and decisions?

The private planning [overview](https://github.com/saharshpoddarorg/personal-digital-platform-planning/blob/main/START-HERE.md)
routes to the existing 62-group capability inventory, requirements U01–U35, decisions 001–004,
explorations, historical alternatives and questions O01–O20. These are preserved ideas with
mixed evidence/status, not 62 approved implementation tasks. Access the planning repository;
do not copy private evidence into this public project.

Implementation-specific choices and their rationale span [iteration 001](docs/iterations/iteration-001.md) and [iteration 002](docs/iterations/iteration-002.md).
Historical checkpoints remain under [docs/history](docs/history/implementation-checkpoints.md).

## What to do when returning

1. Read AGENTS.md, this page, RESUME.md and the active iteration record.
2. Inspect local changes, current branch and live PR/remote state. A stale checkpoint must not override live evidence.
3. Read planning's overview and relevant records when the product direction is unclear.
4. Get a short recap: goal, last working example, what changed, pending decisions and next small action.
5. Re-run the existing example if needed, then agree the next increment. Do not redesign everything to restart.

Paste into either chat, with this checkout accessible:

> Resume

The chat histories are not shared. Files transfer recorded outcomes, not every sentence.
Local-only edits require authorized publication or an explicit file transfer to reach another machine.
