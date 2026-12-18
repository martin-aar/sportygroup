package com.sporty.settlement.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import com.sporty.settlement.domain.Bet;
import com.sporty.settlement.domain.BetStatus;
import com.sporty.settlement.domain.SettlementMessage;
import com.sporty.settlement.domain.SettlementResult;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class ApplySettlementTest {

    @Test
    void mismatchedEventDoesNotSettle() {
        MemoryBetRepository bets = new MemoryBetRepository();
        bets.insert(Bet.open("bet-1", "user-1", "e1", "market-1", "w1", new BigDecimal("10.00")));
        ApplySettlement apply = new ApplySettlement(bets);

        apply.execute(new SettlementMessage("bet-1", "e9", "w1"));

        assertThat(bets.findById("bet-1").orElseThrow().status()).isEqualTo(BetStatus.OPEN);
        assertThatCode(() -> apply.execute(new SettlementMessage("missing", "e1", "w1")))
                .doesNotThrowAnyException();
    }

    @Test
    void secondMessageDoesNotFlipTheResult() {
        MemoryBetRepository bets = new MemoryBetRepository();
        bets.insert(Bet.open("bet-1", "user-1", "e1", "market-1", "w1", new BigDecimal("10.00")));
        ApplySettlement apply = new ApplySettlement(bets);

        apply.execute(new SettlementMessage("bet-1", "e1", "w1"));
        apply.execute(new SettlementMessage("bet-1", "e1", "w2"));

        assertThat(bets.findById("bet-1").orElseThrow().result()).isEqualTo(SettlementResult.WON);
    }
}
