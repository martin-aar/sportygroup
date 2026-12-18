# Assignment

Sports betting settlement trigger. One backend process. About 90 minutes. A finished slice beats a wide sketch.

The brief encourages AI. Delivery is a public GitHub repo and a README that says how to run and use the program. The program must be executable.

## Path

1. An HTTP endpoint publishes a sports event outcome to Kafka topic `event-outcomes`.
2. A Kafka consumer reads that topic.
3. It finds bets that can be settled for the outcome's event id.
4. A producer sends those bets to `bet-settlements` (RocketMQ, or a mock that logs the payload).
5. A consumer on `bet-settlements` settles the bets.

An outcome has event id, event name, and event winner id.

A bet has bet id, user id, event id, event market id, event winner id, and bet amount. Bets live in an in-memory database.

## Done

- `docker` starts Kafka, the app starts, and a script or a few HTTP calls show an open bet become settled.
- Topic names are exactly `event-outcomes` and `bet-settlements`.
- README covers start, seed data, publish an outcome, and how to see the settled bet.
- `docs/design.md` records each choice the brief left open, in language the author can say out loud.
- After the app exists: staff review (`docs/agents/staff-reviewer.md`), then the white-hat pass (`docs/agents/white-hat.md`).

## Left open on purpose

The brief does not define win versus loss, HTTP paths, payload field names, what "settled" is stored as, how bets get into the database, or what happens when Kafka delivers the same outcome twice. Those choices are the work. They live in `docs/design.md`.

## Out of scope

Wallets, odds, payouts, authentication, a second deployable, CQRS, a transactional outbox, dead-letter topics, metrics, and an API portal. RocketMQ in Docker is optional. The brief says to log the payload when that setup gets heavy, as long as the rest of the path still runs.
