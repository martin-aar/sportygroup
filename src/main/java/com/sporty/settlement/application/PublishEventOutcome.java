package com.sporty.settlement.application;

import com.sporty.settlement.domain.EventOutcome;
import org.springframework.stereotype.Service;

@Service
public final class PublishEventOutcome {

    private final OutcomePublisher outcomes;

    public PublishEventOutcome(OutcomePublisher outcomes) {
        this.outcomes = outcomes;
    }

    public void execute(EventOutcome outcome) {
        outcomes.publish(outcome);
    }
}
