package com.sporty.settlement.application;

import static org.assertj.core.api.Assertions.assertThat;

import com.sporty.settlement.domain.Bet;
import com.sporty.settlement.domain.BetStatus;
import com.sporty.settlement.domain.EventOutcome;
import com.sporty.settlement.domain.SettlementMessage;
import com.sporty.settlement.domain.SettlementResult;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class DispatchSettlementsTest {

    @Test
    void outcomeSettlesEachOpenBetOnce() {
        MemoryBetRepository bets = seeded();
        List<SettlementMessage> sent = new ArrayList<>();
        DispatchSettlements dispatch = dispatch(bets, sent);

        dispatch.execute(new EventOutcome("e1", "Final", "w1"));

        assertThat(sent).hasSize(2);
        assertThat(bets.findOpenByEventId("e1")).isEmpty();
        assertThat(bets.findById("bet-1").orElseThrow().status()).isEqualTo(BetStatus.SETTLED);
        assertThat(bets.findById("bet-1").orElseThrow().result()).isEqualTo(SettlementResult.WON);
        assertThat(bets.findById("bet-2").orElseThrow().result()).isEqualTo(SettlementResult.LOST);

        dispatch.execute(new EventOutcome("e1", "Final", "w2"));

        assertThat(sent).hasSize(2);
        assertThat(bets.findById("bet-1").orElseThrow().result()).isEqualTo(SettlementResult.WON);
    }

    @Test
    void outcomeForAnotherEventSendsNothing() {
        MemoryBetRepository bets = seeded();
        List<SettlementMessage> sent = new ArrayList<>();

        dispatch(bets, sent).execute(new EventOutcome("e9", "Other", "w1"));

        assertThat(sent).isEmpty();
        assertThat(bets.findOpenByEventId("e1")).hasSize(2);
    }

    private static DispatchSettlements dispatch(MemoryBetRepository bets, List<SettlementMessage> sent) {
        ApplySettlement apply = new ApplySettlement(bets);
        return new DispatchSettlements(bets, message -> {
            sent.add(message);
            apply.execute(message);
        });
    }

    private static MemoryBetRepository seeded() {
        MemoryBetRepository bets = new MemoryBetRepository();
        bets.insert(Bet.open("bet-1", "user-1", "e1", "market-1", "w1", new BigDecimal("10.00")));
        bets.insert(Bet.open("bet-2", "user-2", "e1", "market-1", "w2", new BigDecimal("10.00")));
        return bets;
    }
}
