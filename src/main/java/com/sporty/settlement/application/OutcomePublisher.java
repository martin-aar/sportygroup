package com.sporty.settlement.application;

import com.sporty.settlement.domain.EventOutcome;

public interface OutcomePublisher {

    void publish(EventOutcome outcome);
}
