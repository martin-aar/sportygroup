package com.sporty.settlement.messaging;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sporty.settlement.application.DispatchSettlements;
import com.sporty.settlement.domain.EventOutcome;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public final class EventOutcomeListener {

    private static final Logger log = LoggerFactory.getLogger(EventOutcomeListener.class);

    private final ObjectMapper mapper;
    private final DispatchSettlements dispatch;

    public EventOutcomeListener(ObjectMapper mapper, DispatchSettlements dispatch) {
        this.mapper = mapper;
        this.dispatch = dispatch;
    }

    @KafkaListener(topics = Topics.EVENT_OUTCOMES)
    public void onOutcome(String payload) {
        EventOutcome outcome;
        try {
            outcome = mapper.readValue(payload, EventOutcome.class);
            if (outcome == null) {
                throw new IllegalArgumentException("outcome is required");
            }
        } catch (JsonProcessingException | IllegalArgumentException bad) {
            log.warn("skipping event outcome that did not parse: {}", bad.getMessage());
            return;
        }
        dispatch.execute(outcome);
    }
}
