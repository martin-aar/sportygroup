package com.sporty.settlement.application;

import static org.assertj.core.api.Assertions.assertThat;

import com.sporty.settlement.domain.Bet;
import com.sporty.settlement.domain.BetRepository;
import com.sporty.settlement.domain.BetStatus;
import com.sporty.settlement.domain.SettlementResult;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class LoadBetTest {

    @Test
    void settledBetIsServedFromTheCache() {
        AtomicInteger reads = new AtomicInteger();
        Bet settled = Bet.restore(
                "bet-1", "user-1", "e1", "market-1", "w1", new BigDecimal("10.00"),
                BetStatus.SETTLED, SettlementResult.WON);
        BetRepository bets = new BetRepository() {
            @Override
            public Optional<Bet> findById(String betId) {
                reads.incrementAndGet();
                return Optional.of(settled);
            }

            @Override
            public List<Bet> findOpenByEventId(String eventId) {
                return List.of();
            }

            @Override
            public void save(Bet bet) {
            }

            @Override
            public boolean markDispatchedIfOpen(String betId) {
                return false;
            }
        };
        LoadBet load = new LoadBet(bets, new SettledBetCache());

        assertThat(load.execute("bet-1").orElseThrow().result()).isEqualTo(SettlementResult.WON);
        assertThat(load.execute("bet-1").orElseThrow().result()).isEqualTo(SettlementResult.WON);
        assertThat(reads).hasValue(1);
    }

    @Test
    void openBetIsNotCached() {
        AtomicInteger reads = new AtomicInteger();
        Bet open = Bet.open("bet-1", "user-1", "e1", "market-1", "w1", new BigDecimal("10.00"));
        BetRepository bets = new BetRepository() {
            @Override
            public Optional<Bet> findById(String betId) {
                reads.incrementAndGet();
                return Optional.of(open);
            }

            @Override
            public List<Bet> findOpenByEventId(String eventId) {
                return List.of();
            }

            @Override
            public void save(Bet bet) {
            }

            @Override
            public boolean markDispatchedIfOpen(String betId) {
                return false;
            }
        };
        LoadBet load = new LoadBet(bets, new SettledBetCache());

        load.execute("bet-1");
        load.execute("bet-1");

        assertThat(reads).hasValue(2);
    }
}
