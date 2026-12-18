package com.sporty.settlement.application;

import com.sporty.settlement.domain.Bet;
import com.sporty.settlement.domain.BetRepository;
import com.sporty.settlement.domain.BetStatus;
import com.sporty.settlement.domain.SettlementResult;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

final class MemoryBetRepository implements BetRepository {

    private final Map<String, Bet> rows = new LinkedHashMap<>();

    void insert(Bet bet) {
        rows.put(bet.betId(), copy(bet));
    }

    @Override
    public Optional<Bet> findById(String betId) {
        Bet bet = rows.get(betId);
        return bet == null ? Optional.empty() : Optional.of(copy(bet));
    }

    @Override
    public List<Bet> findOpenByEventId(String eventId) {
        return rows.values().stream()
                .filter(bet -> bet.eventId().equals(eventId) && bet.status() == BetStatus.OPEN)
                .map(MemoryBetRepository::copy)
                .toList();
    }

    @Override
    public void save(Bet bet) {
        synchronized (rows) {
            Bet current = rows.get(bet.betId());
            if (current == null) {
                throw new IllegalStateException("unknown bet " + bet.betId());
            }
            if (current.status() == BetStatus.SETTLED) {
                return;
            }
            rows.put(bet.betId(), copy(bet));
        }
    }

    @Override
    public boolean markDispatchedIfOpen(String betId) {
        Bet bet = rows.get(betId);
        if (bet == null || bet.status() != BetStatus.OPEN) {
            return false;
        }
        rows.put(betId, Bet.restore(
                bet.betId(),
                bet.userId(),
                bet.eventId(),
                bet.eventMarketId(),
                bet.eventWinnerId(),
                bet.amount(),
                BetStatus.DISPATCHED,
                null
        ));
        return true;
    }

    private static Bet copy(Bet bet) {
        return Bet.restore(
                bet.betId(),
                bet.userId(),
                bet.eventId(),
                bet.eventMarketId(),
                bet.eventWinnerId(),
                bet.amount(),
                bet.status(),
                bet.result()
        );
    }
}
