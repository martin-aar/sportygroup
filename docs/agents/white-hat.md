# White hat

Runs after the implementation is done, and after the staff review if that review already happened. The agent file is `.cursor/agents/white-hat.md`.

Invoke with: run the white-hat pass on this settlement service.

This pass is authorized only for this repository and a localhost process the project starts. It does not scan a network, sign in to anything else, or leave exploit scripts in the tree.

## What to try to break

The settlement rules, not a fictional production platform.

| Check | Break looks like | Fix looks like |
| --- | --- | --- |
| Wrong bet | Message `betId` settles some other row, or an event id that is not that bet's event | Load by `betId`, refuse when the row's event id disagrees, call `Bet.settle` |
| Forged result | Request or message field sets `WON` or `LOST` directly | No setter. Status changes only inside `Bet` |
| Flip | Second delivery changes `WON` to `LOST` | `settle` on an already settled bet returns without writing |
| Replay | Same outcome emits two bus messages for one bet | Only `OPEN` rows are eligible; mark `DISPATCHED` after send |
| SQL | An id is concatenated into a statement | Bound parameters |
| Debug surface | H2 console or Actuator is on | Leave them off |
| Poison message | Bad JSON retries forever on the partition | Log, skip, commit |

Prove each real break with a test, then make that test fail closed. One new regression test per defect fixed. The four tests already named in `docs/design.md` stay passing.

## What not to "fix"

No login, no wallet, no odds, no outbox, no dead-letter topic, no second service. Those are accepted risks from the brief and `docs/design.md`. List them in the report so they are not forgotten, and do not build them.

## Report

Each finding is `fix` or `accepted`, with the file, what a caller can do, and the change. `Residual` covers checks that needed a running app and did not get one.
