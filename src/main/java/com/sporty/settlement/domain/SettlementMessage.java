package com.sporty.settlement.domain;

public record SettlementMessage(String betId, String eventId, String outcomeWinnerId) {

    public SettlementMessage {
        betId = Text.required(betId, "betId");
        eventId = Text.required(eventId, "eventId");
        outcomeWinnerId = Text.required(outcomeWinnerId, "outcomeWinnerId");
    }
}
