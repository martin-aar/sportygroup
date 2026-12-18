package com.sporty.settlement.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class Bet {

    private final String betId;
    private final String userId;
    private final String eventId;
    private final String eventMarketId;
    private final String eventWinnerId;
    private final BigDecimal amount;
    private BetStatus status;
    private SettlementResult result;

    private Bet(
            String betId,
            String userId,
            String eventId,
            String eventMarketId,
            String eventWinnerId,
            BigDecimal amount,
            BetStatus status,
            SettlementResult result
    ) {
        this.betId = Text.required(betId, "betId");
        this.userId = Text.required(userId, "userId");
        this.eventId = Text.required(eventId, "eventId");
        this.eventMarketId = Text.required(eventMarketId, "eventMarketId");
        this.eventWinnerId = Text.required(eventWinnerId, "eventWinnerId");
        if (amount == null || amount.signum() < 0) {
            throw new IllegalArgumentException("amount must be zero or positive");
        }
        this.amount = amount.setScale(2, RoundingMode.HALF_UP);
        if (status == null) {
            throw new IllegalArgumentException("status is required");
        }
        if (status == BetStatus.SETTLED && result == null) {
            throw new IllegalArgumentException("settled bet " + this.betId + " has no result");
        }
        if (status != BetStatus.SETTLED && result != null) {
            throw new IllegalArgumentException("bet " + this.betId + " has a result before it is settled");
        }
        this.status = status;
        this.result = result;
    }

    public static Bet open(
            String betId,
            String userId,
            String eventId,
            String eventMarketId,
            String eventWinnerId,
            BigDecimal amount
    ) {
        return new Bet(betId, userId, eventId, eventMarketId, eventWinnerId, amount, BetStatus.OPEN, null);
    }

    public static Bet restore(
            String betId,
            String userId,
            String eventId,
            String eventMarketId,
            String eventWinnerId,
            BigDecimal amount,
            BetStatus status,
            SettlementResult result
    ) {
        return new Bet(betId, userId, eventId, eventMarketId, eventWinnerId, amount, status, result);
    }

    public void settle(String outcomeWinnerId) {
        if (status == BetStatus.SETTLED) {
            return;
        }
        String winner = Text.required(outcomeWinnerId, "outcomeWinnerId");
        this.result = eventWinnerId.equals(winner) ? SettlementResult.WON : SettlementResult.LOST;
        this.status = BetStatus.SETTLED;
    }

    public String betId() {
        return betId;
    }

    public String userId() {
        return userId;
    }

    public String eventId() {
        return eventId;
    }

    public String eventMarketId() {
        return eventMarketId;
    }

    public String eventWinnerId() {
        return eventWinnerId;
    }

    public BigDecimal amount() {
        return amount;
    }

    public BetStatus status() {
        return status;
    }

    public SettlementResult result() {
        return result;
    }
}
