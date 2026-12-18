package com.sporty.settlement.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sporty.settlement.domain.Bet;
import com.sporty.settlement.domain.BetStatus;
import com.sporty.settlement.domain.SettlementResult;
import java.math.BigDecimal;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabase;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;

class JdbcBetRepositoryTest {

    private EmbeddedDatabase database;
    private JdbcBetRepository bets;

    @BeforeEach
    void setUp() {
        database = new EmbeddedDatabaseBuilder()
                .generateUniqueName(true)
                .setType(EmbeddedDatabaseType.H2)
                .addScript("classpath:schema.sql")
                .addScript("classpath:data.sql")
                .build();
        bets = new JdbcBetRepository(new JdbcTemplate(database));
    }

    @AfterEach
    void tearDown() {
        database.shutdown();
    }

    @Test
    void storesOpenDispatchedAndSettledWithoutClobbering() {
        assertThat(bets.findById("missing")).isEmpty();
        assertThat(bets.findOpenByEventId("e1")).hasSize(2);
        assertThat(bets.findById("bet-1").orElseThrow().amount()).isEqualByComparingTo(new BigDecimal("10.00"));

        Bet winner = bets.findById("bet-1").orElseThrow();
        winner.settle("w1");
        bets.save(winner);

        assertThat(bets.markDispatchedIfOpen("bet-1")).isFalse();
        Bet stored = bets.findById("bet-1").orElseThrow();
        assertThat(stored.status()).isEqualTo(BetStatus.SETTLED);
        assertThat(stored.result()).isEqualTo(SettlementResult.WON);

        assertThat(bets.markDispatchedIfOpen("bet-2")).isTrue();
        assertThat(bets.findById("bet-2").orElseThrow().status()).isEqualTo(BetStatus.DISPATCHED);
        assertThat(bets.findOpenByEventId("e1")).isEmpty();

        Bet missing = Bet.restore(
                "missing", "user-9", "e9", "market-9", "w9", new BigDecimal("1.00"),
                BetStatus.SETTLED, SettlementResult.WON);
        assertThatThrownBy(() -> bets.save(missing)).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void secondSaveDoesNotReplaceTheResult() {
        Bet first = bets.findById("bet-1").orElseThrow();
        Bet second = bets.findById("bet-1").orElseThrow();
        first.settle("w1");
        second.settle("w2");

        bets.save(first);
        bets.save(second);

        assertThat(bets.findById("bet-1").orElseThrow().result()).isEqualTo(SettlementResult.WON);
    }
}
