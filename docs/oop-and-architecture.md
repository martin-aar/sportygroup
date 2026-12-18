# OOP, Java, and the shape of this service

Notes for implementing the settlement exercise. They are biased toward a 90-minute backend, not a platform.

## OOP that matters here

An object owns its rule. `Bet` is the only type that may change a bet's status. Callers tell it to settle. They do not set `status`, `result`, or `settledAt` from outside.

An outcome is a value. After it is built it does not change. Identity is the event id. Two outcomes with the same fields are interchangeable.

A bet is an entity. Two bets with the same field values and different bet ids are different bets. Equality for persistence is by bet id.

Win and loss are a result of one comparison, not a class hierarchy. A type-per-result adds files and no behavior.

Money is not a `double`. Use `BigDecimal` with an explicit scale. The brief has an amount and no currency, so do not invent a currency code.

Invalid combinations die in the constructor or in `settle`, not in a later `if` scattered across consumers. A bet cannot be settled twice into a second result.

## Java

Java 21. Records for the outcome, the settlement message, and HTTP bodies. A class for `Bet`, because its status changes.

Parse and validate at the edge that received the bytes (HTTP, Kafka, settlement bus). The domain method still refuses an illegal transition if a caller skips the edge.

Prefer a specific unchecked exception for a broken rule. Do not return `null` for "already settled" or "unknown bet". The consumer decides whether that case is a skip or a failure, and it logs in one place.

Do not comment a line that already says what it does. A comment is for an invariant that the code cannot show, such as why a redelivery must not send a second message.

## Architecture

This service has two inbound edges that must share one rule: the Kafka consumer finds bets and emits settlement messages, and the settlement consumer applies them. That is the reason for a thin application layer. It is not a reason for ports, adapters, mappers, and ArchUnit around every call.

Use four places:

| Place | Owns | Must not |
| --- | --- | --- |
| `api` | HTTP parsing and status codes | Query tables, decide win or loss |
| `domain` | `Bet`, outcome, settlement result | Import Spring, Kafka, JDBC |
| `application` | The three use cases below | Know topic names or SQL |
| `messaging` and `persistence` | Brokers, the in-memory database, row mapping | Reimplement the win/loss comparison |

Use cases:

1. Publish an outcome to `event-outcomes`. The request thread stops there.
2. Given an outcome, load open bets for that event id and hand one settlement message per bet to the bus.
3. Given a settlement message, load the bet and settle it.

Hexagonal architecture pays off when the domain is large, several adapters share it, and the rules must run without I/O. Here the domain rule is one comparison plus a status change, and the hard part is the wiring. Full ports-and-adapters would spend the time budget on folders. Keep the dependency direction anyway: domain imports nothing outward.

Skip, for this repo: transactional outbox, inbox tables, CQRS read models, saga status machines, dead-letter topics. The in-memory database and a single process make "mark the bet ineligible, then send" enough to explain at-least-once delivery. Say that tradeoff in `docs/design.md`. Do not build the production pattern beside it.

## Messaging

Kafka is the real broker. The endpoint's job is to get the outcome onto `event-outcomes`. Settlement happens after a consumer reads it. Doing the database work inside the HTTP request would make the Kafka consumer decorative.

The settlement bus is behind one interface. The default implementation logs the payload and delivers it to the settlement consumer in this process. That is the mock the brief allows. A real RocketMQ client would implement the same interface later and would not change use case 2 or 3.

A payload that does not parse is logged and skipped. It must not pin the Kafka partition in a retry loop.

## What a reviewer actually checks

Public writeups of AI-assisted take-homes (2026) converge on the same point. Style detectors are a triage tool. Uniform comments, a README, and tidy naming show up in both careful human code and generated code, so they are not a verdict. The follow-up is a walkthrough: explain a decision the spec did not make, then make a small change live.

The misses those reviews describe:

- The solution grew features nobody asked for, so the author cannot say which part the brief required.
- Every method has a comment that repeats the method name.
- The author can narrate the lines and cannot say what a second delivery does, or what was rejected.

This repo's answer is a short path and a written reason for each open choice. It is not fake mess, planted bugs, or comments stripped to dodge a detector. The brief already allows AI. The bar is being able to change the settlement rule without surprise.
