package com.sporty.settlement.messaging;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sporty.settlement.application.OutcomePublisher;
import com.sporty.settlement.domain.EventOutcome;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public final class KafkaOutcomePublisher implements OutcomePublisher {

    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper mapper;

    public KafkaOutcomePublisher(KafkaTemplate<String, String> kafka, ObjectMapper mapper) {
        this.kafka = kafka;
        this.mapper = mapper;
    }

    @Override
    public void publish(EventOutcome outcome) {
        try {
            String json = mapper.writeValueAsString(outcome);
            kafka.send(Topics.EVENT_OUTCOMES, outcome.eventId(), json).get(5, TimeUnit.SECONDS);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("outcome was not published", interrupted);
        } catch (JsonProcessingException | ExecutionException | TimeoutException | RuntimeException failure) {
            throw new IllegalStateException("outcome was not published", failure);
        }
    }
}
