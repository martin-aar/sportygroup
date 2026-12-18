package com.sporty.settlement.api;

import com.sporty.settlement.domain.Bet;
import com.sporty.settlement.domain.BetStatus;
import com.sporty.settlement.domain.SettlementResult;
import java.math.BigDecimal;

public record BetResponse(
        String betId,
        String userId,
        String eventId,
        String eventMarketId,
        String eventWinnerId,
        BigDecimal amount,
        BetStatus status,
        SettlementResult result
) {

    public static BetResponse from(Bet bet) {
        return new BetResponse(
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
