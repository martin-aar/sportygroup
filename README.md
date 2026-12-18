# Settlement

A small sports-betting settlement service. An HTTP call publishes an event outcome to Kafka, a consumer finds the open bets for that event, and each bet is sent through a `bet-settlements` queue and settled.

```
POST /event-outcomes ─► Kafka `event-outcomes` ─► listener ─► find OPEN bets for the event
                                                                      │
        GET /bets/{id} ◄── H2 (in memory) ◄── settle ◄── `bet-settlements` queue ◄┘
```

Spring Boot 3, Java 21, Kafka (Docker), H2 in memory. RocketMQ is mocked in-process (see below).

## Run

Requires Java 21 and Docker.

```bash
docker compose up -d
./mvnw spring-boot:run
```

Wait until the log says the application started. The app listens on `http://localhost:8080` and expects Kafka on `localhost:9092`.

## Seed data

Two open bets on event `e1` are inserted at startup:

| bet | user | event | market | backs winner | amount |
|---|---|---|---|---|---|
| `bet-1` | `user-1` | `e1` | `market-1` | `w1` | 10.00 |
| `bet-2` | `user-2` | `e1` | `market-1` | `w2` | 10.00 |

There is no endpoint to place bets. The seed is the data.

## Use

Publish an outcome where `w1` won:

```bash
curl -i -X POST http://localhost:8080/event-outcomes \
  -H 'content-type: application/json' \
  -d '{"eventId":"e1","eventName":"Final","eventWinnerId":"w1"}'
```

`202` means Kafka accepted the outcome. Settlement is asynchronous. Then read the bets:

```bash
curl -s http://localhost:8080/bets/bet-1
curl -s http://localhost:8080/bets/bet-2
```

`bet-1` becomes `SETTLED` / `WON`. `bet-2` becomes `SETTLED` / `LOST`. Repeat the `GET` if you still see `OPEN` or `DISPATCHED`: the settlement runs on another thread.

A bet is `WON` when the winner it backed equals the outcome's winner, otherwise `LOST`. Publishing the same outcome again changes nothing.

## API

| Call | Result |
|---|---|
| `POST /event-outcomes` with `eventId`, `eventName`, `eventWinnerId` (all required, non-blank) | `202` accepted onto Kafka, `400` for a missing or blank field, `429` over the rate limit, `503` if Kafka does not accept the record |
| `GET /bets/{betId}` | `200` with the bet, its `status` and `result`, or `404` |

Bet status goes `OPEN` → `DISPATCHED` (settlement message sent) → `SETTLED` (with result `WON` or `LOST`).

## Behaviour worth knowing

- **RocketMQ is mocked.** The brief allows this. `InMemorySettlementBus` logs each message under the name `bet-settlements` and puts it on an in-memory queue. A separate consumer thread takes it off and settles the bet. `SettlementBus` is the interface a real RocketMQ client would implement.
- **Rate limit.** `POST /event-outcomes` allows 10 requests per client address per second, then answers `429`.
- **Cache.** `GET /bets/{betId}` keeps settled bets for five minutes (up to 500). Open and dispatched bets are always read from H2.
- **Duplicates and crashes.** Kafka delivers at least once. A repeated outcome finds no `OPEN` bets and sends nothing, and a settled bet is never flipped. There is no transactional outbox, so a crash between send and mark, or messages still on the in-memory queue, can be lost or repeated. `docs/design.md` explains the trade-offs.
- **Bad messages.** An unparseable outcome on the topic is logged and skipped so it cannot block the partition.

## Test and stop

```bash
./mvnw test
docker compose down
```

Tests do not need Docker. Design decisions are in `docs/design.md`.
