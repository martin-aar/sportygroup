# Design

Working decisions for the settlement service. If a later change reverses one, replace the paragraph. Do not leave two answers in force.

The author should be able to say each paragraph without reading the code.

## Stack

Spring Boot 3 on Java 21. It already has an HTTP server, Kafka listeners, and an in-memory H2 database, which is the shortest path to a program someone else can run.

Kafka runs in Docker (KRaft, one broker). The app does not embed a broker in the main runtime.

RocketMQ is not in the default Docker setup. `SettlementBus` has one production implementation, `InMemorySettlementBus`. Its `send` logs the payload and puts the message on a bounded in-memory queue. A separate consumer thread takes messages off that queue and settles the bet, so producing and consuming are two steps on two threads, as with a broker. The brief allows that mock. The interface exists so a RocketMQ client can replace the mock without touching the use case.

Rejected: a plain-Java main with hand-rolled HTTP, and a RocketMQ cluster beside Kafka. Both spend the time budget before the settlement rule exists.

## Data

H2 in memory, one `bets` table. The domain `Bet` has no JDBC annotations. Persistence maps rows at the edge.

Rejected: a `ConcurrentHashMap` only. The brief asks for an in-memory database. Also rejected: JPA annotations on `Bet`. The status change would then live in a framework type.

Startup seed inserts two open bets for event `e1`: one backs winner `w1`, the other backs `w2`. Same amount is fine. The demo outcome names `w1`, so one bet wins and one loses. That is the test of the rule.

There is no bet-placement product. A seed is enough. An insert endpoint is extra surface.

## HTTP

`POST /event-outcomes` accepts `eventId`, `eventName`, `eventWinnerId`. All three are required, non-blank strings. Success is `202` because the body only means "accepted onto Kafka", not "bets are settled".

`GET /bets/{betId}` returns the stored bet, including status and result. The README needs a way to show the effect without a SQL client.

Rejected: settling inside the POST. That would bypass the consumer the brief asks for.

## Match and result

Use case "match bets" loads bets that are still `OPEN` and whose event id equals the outcome's event id. The brief says to match on event id. It does not say to match on winner id.

`Bet.settle(outcomeWinnerId)` then compares the bet's own event winner id (the selection the user backed) with the outcome winner:

- equal → `WON`
- otherwise → `LOST`

Both are `SETTLED`. The amount is unchanged. There are no odds, so there is no payout figure.

A bet that is already `SETTLED` does not change and does not throw. The caller treats that as "nothing to do".

Rejected: settle only the winning bets and leave the others open. "Can be settled" after a final outcome includes the losing selections. Also rejected: computing the result in the Kafka consumer and storing a pre-baked flag on the message. The comparison stays on `Bet`, so the bus carries a request, not a second copy of the rule.

## Settlement message

Fields: `betId`, `eventId`, `outcomeWinnerId`. The consumer loads the bet and calls `settle`. User, market, and amount stay on the row.

## Delivery

Kafka delivery is at least once.

Order in the match use case, for one outcome:

1. Read `OPEN` bets for the event id.
2. Send one settlement message per bet.
3. Mark each of those bets `DISPATCHED` after its send returns.

A redelivered outcome sees no `OPEN` bets, so it does not send again.

The bus consumer settles on its own thread, so it can finish before or after the mark runs. The mark updates a row only when it is still `OPEN`, so it does not replace `SETTLED` with `DISPATCHED`.

If the process dies after send and before the mark, a redelivery can send a second message. The settlement consumer loads the bet by bet id. If the row is missing, or its event id is not the event id on the message, the consumer logs and returns. It does not settle a different event's bet. `settle` is a no-op once the bet is `SETTLED`. Saving a result updates the row only while it is not `SETTLED`, so a second writer cannot replace `WON` with `LOST`. The check is in the database update, because two objects in memory can both have read `OPEN` before either write lands.

`DISPATCHED` is not `SETTLED`. Only the settlement consumer settles. If settling a message throws, the consumer logs it and drops that message; the queue is in memory, so messages left in it are lost on a crash, the same accepted hole as below. That keeps "produce" and "settle" as the two steps the brief names.

This is not a transactional outbox. H2 and Kafka are not one transaction. The duplicate-message case above is the accepted hole. Say that if asked what fails on a crash.

A message that does not parse is logged and its offset is committed. Retrying it forever blocks later outcomes on that partition.

## Rate limit

`POST /event-outcomes` allows 10 requests per client address per second. The next one gets `429`. The address is the socket address, not a forwarded header, because a caller can forge that header. The limit resets one second after that client's first request in the window. The path is matched after the same decoding Spring uses to route, so `/event%2Doutcomes` and `/event-outcomes;x=1` are counted as the same endpoint. Matching the raw URI let those spellings skip the limit. It is there so one client cannot fill the Kafka topic.

## Cache

`GET /bets/{betId}` keeps a settled bet for five minutes, up to 500 entries. Open and dispatched bets are not cached. Dispatch and apply always read H2, because a cached `OPEN` would send a second settlement and a cached `SETTLED` would skip a bet that is still open. A settled result does not change, so the cache cannot serve a stale winner.

## Packages

`com.sporty.settlement`

- `api`
- `domain`
- `application`
- `messaging`
- `persistence`

## Tests that earn their place

- `settle` yields `WON`, `LOST`, and a second call leaves the first result in place. A negative amount is rejected. A blank winner does not settle an open bet.
- An outcome for `e1` with two open bets produces two messages and no open bets afterward. An outcome for another event sends nothing.
- The same outcome applied again produces zero messages, and a second settlement message cannot flip `WON` to `LOST`.
- A broken payload does not throw out of the listener. A readable one is dispatched.
- A settlement message whose event id does not match the bet does not settle it.
- H2 keeps `OPEN`, `DISPATCHED`, and `SETTLED`. Marking a settled row dispatched does not change it. A second save cannot replace `WON` with `LOST`.
- `POST /event-outcomes` returns `202`, `400` for a missing field, `429` after 10 publishes in a second from one client (also for an encoded or `;`-suffixed spelling of the path), and `503` when Kafka does not accept the record. `GET /bets/{betId}` returns `404` when the bet is missing, and a second read of a settled bet does not query H2.

No tests for getters or framework annotations.
