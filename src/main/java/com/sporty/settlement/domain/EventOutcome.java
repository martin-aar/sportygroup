package com.sporty.settlement.domain;

public record EventOutcome(String eventId, String eventName, String eventWinnerId) {

    public EventOutcome {
        eventId = Text.required(eventId, "eventId");
        eventName = Text.required(eventName, "eventName");
        eventWinnerId = Text.required(eventWinnerId, "eventWinnerId");
    }
}
