package com.sporty.settlement.persistence;

import com.sporty.settlement.domain.Bet;
import com.sporty.settlement.domain.BetRepository;
import com.sporty.settlement.domain.BetStatus;
import com.sporty.settlement.domain.SettlementResult;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcBetRepository implements BetRepository {

    private static final String COLUMNS = """
            SELECT bet_id, user_id, event_id, event_market_id, event_winner_id, bet_amount, status, result
            FROM bets
            """;

    private final JdbcTemplate jdbc;

    public JdbcBetRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<Bet> findById(String betId) {
        List<Bet> rows = jdbc.query(COLUMNS + " WHERE bet_id = ?", this::map, betId);
        return rows.stream().findFirst();
    }

    @Override
    public List<Bet> findOpenByEventId(String eventId) {
        return jdbc.query(COLUMNS + " WHERE event_id = ? AND status = 'OPEN'", this::map, eventId);
    }

    @Override
    public void save(Bet bet) {
        if (bet.result() == null) {
            throw new IllegalArgumentException("settled bet " + bet.betId() + " has no result");
        }
        int updated = jdbc.update(
                "UPDATE bets SET status = 'SETTLED', result = ? WHERE bet_id = ? AND status <> 'SETTLED'",
                bet.result().name(),
                bet.betId()
        );
        if (updated == 1 || findById(bet.betId()).isPresent()) {
            return;
        }
        throw new IllegalStateException("bet " + bet.betId() + " was not stored");
    }

    @Override
    public boolean markDispatchedIfOpen(String betId) {
        int updated = jdbc.update(
                "UPDATE bets SET status = 'DISPATCHED' WHERE bet_id = ? AND status = 'OPEN'",
                betId
        );
        return updated == 1;
    }

    private Bet map(ResultSet rs, int row) throws SQLException {
        String result = rs.getString("result");
        return Bet.restore(
                rs.getString("bet_id"),
                rs.getString("user_id"),
                rs.getString("event_id"),
                rs.getString("event_market_id"),
                rs.getString("event_winner_id"),
                rs.getBigDecimal("bet_amount"),
                BetStatus.valueOf(rs.getString("status")),
                result == null ? null : SettlementResult.valueOf(result)
        );
    }
}
