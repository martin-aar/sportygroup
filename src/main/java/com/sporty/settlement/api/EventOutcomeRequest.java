package com.sporty.settlement.api;

import com.sporty.settlement.domain.EventOutcome;
import jakarta.validation.constraints.NotBlank;

public record EventOutcomeRequest(
        @NotBlank String eventId,
        @NotBlank String eventName,
        @NotBlank String eventWinnerId
) {

    public EventOutcome toOutcome() {
        return new EventOutcome(eventId, eventName, eventWinnerId);
    }
}
