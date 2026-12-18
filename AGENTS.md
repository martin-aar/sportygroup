# Agents

Read these before changing the repo:

1. `docs/assignment.md` — what the brief asked for
2. `docs/design.md` — decisions already made
3. `docs/oop-and-architecture.md` — why the structure is small

`.cursor/rules/` applies on top of this file.

Two other agents wait until implementation is done. They are not part of the build:

- Staff reviewer (review only): `.cursor/agents/staff-reviewer.md`, playbook `docs/agents/staff-reviewer.md`
- White hat (this repo only, then fix): `.cursor/agents/white-hat.md`, playbook `docs/agents/white-hat.md`

Run the staff review first. Run the white hat after that, so security fixes are not mixed into the first design pass. Ask the staff reviewer to look again only if the white hat changed behavior.

## How to work

- Implement the path in `docs/assignment.md`. Do not widen it.
- If the brief and `docs/design.md` disagree, the brief wins. Update `docs/design.md` in the same change.
- If you must choose something neither document covers, pick the smallest behavior that keeps the path correct, and add one short paragraph to `docs/design.md`: what you chose, what you rejected, what goes wrong if it is wrong.
- Domain rule changes belong on `Bet` or in one use case, not in a listener and a controller at the same time.
- The author will walk through this in an interview. Leave names and control flow that a person can find in a minute. The brief allows AI. Do not add noise, bugs, or dead code to imitate a manual history.

## Done on a task

The app still starts, the tests in `docs/design.md` still describe the behavior, and the README still matches how to run it. Do not mark work done when only new files exist.
