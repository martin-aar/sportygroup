package com.sporty.settlement.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class BetTest {

    @Test
    void settleWinsLosesAndKeepsTheFirstResult() {
        Bet winner = open("bet-1", "w1");
        winner.settle("w1");
        assertThat(winner.status()).isEqualTo(BetStatus.SETTLED);
        assertThat(winner.result()).isEqualTo(SettlementResult.WON);

        winner.settle("someone-else");
        assertThat(winner.result()).isEqualTo(SettlementResult.WON);

        Bet loser = open("bet-2", "w2");
        loser.settle("w1");
        assertThat(loser.status()).isEqualTo(BetStatus.SETTLED);
        assertThat(loser.result()).isEqualTo(SettlementResult.LOST);

        Bet dispatched = Bet.restore(
                "bet-3", "user-1", "e1", "market-1", "w1", new BigDecimal("10.00"), BetStatus.DISPATCHED, null);
        dispatched.settle("w1");
        assertThat(dispatched.status()).isEqualTo(BetStatus.SETTLED);
        assertThat(dispatched.result()).isEqualTo(SettlementResult.WON);
    }

    @Test
    void negativeAmountAndBlankWinnerAreRejected() {
        assertThatThrownBy(() -> open("bet-1", "w1", new BigDecimal("-1.00")))
                .isInstanceOf(IllegalArgumentException.class);

        Bet open = open("bet-1", "w1", new BigDecimal("10.00"));
        assertThatThrownBy(() -> open.settle("  ")).isInstanceOf(IllegalArgumentException.class);
        assertThat(open.status()).isEqualTo(BetStatus.OPEN);
        assertThat(open.result()).isNull();
    }

    private static Bet open(String betId, String backedWinner) {
        return open(betId, backedWinner, new BigDecimal("10.00"));
    }

    private static Bet open(String betId, String backedWinner, BigDecimal amount) {
        return Bet.open(betId, "user-1", "e1", "market-1", backedWinner, amount);
    }
}
