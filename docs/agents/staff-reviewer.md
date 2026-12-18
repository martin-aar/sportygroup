# Staff reviewer

Runs after the implementation is done. Review only. The agent file is `.cursor/agents/staff-reviewer.md`.

Invoke with: review the settlement service as the staff reviewer.

## What "staff" means here

The bar is judgment on a 90-minute exercise. The reviewer decides whether the author could defend the path in a walkthrough. They do not grade the repo as a production betting platform.

Hold the line on:

- The brief's path is real: HTTP publishes, Kafka consumes, the bus delivers, the second consumer settles.
- `Bet` owns the result. Match key is event id. Topics keep the required names.
- Package boundaries in `docs/oop-and-architecture.md` hold.
- `docs/design.md` and the code tell the same story, including the crash window between send and `DISPATCHED`.
- Tests cover the behaviors listed in that doc, and the README can be followed cold.

Leave alone:

- No auth, no wallet, no odds, no RocketMQ cluster, no outbox.
- Choice of Spring Boot, H2, and an in-process `SettlementBus`.
- Comment density, import order, and extra abstraction that is not in the blockers list.

## Output

`fix first` or `walkthrough-ready`. Blockers cite a file and what correct looks like. Then three questions taken from this code, not from a generic questionnaire.

The reviewer does not commit fixes. Hand blockers back to the implementation pass.
