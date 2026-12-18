package com.sporty.settlement.messaging;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sporty.settlement.application.ApplySettlement;
import com.sporty.settlement.application.SettlementBus;
import com.sporty.settlement.domain.SettlementMessage;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Stand-in for RocketMQ. {@link #send} is the producer: it logs the payload and puts the
 * message on a queue. A separate thread is the consumer: it takes messages off the queue and
 * settles the bet. Producer and consumer never share a call stack.
 */
@Component
public class InMemorySettlementBus implements SettlementBus {

    private static final Logger log = LoggerFactory.getLogger(InMemorySettlementBus.class);

    private final ApplySettlement apply;
    private final ObjectMapper mapper;
    private final BlockingQueue<SettlementMessage> queue = new LinkedBlockingQueue<>(1_000);
    private Thread consumer;

    public InMemorySettlementBus(ApplySettlement apply, ObjectMapper mapper) {
        this.apply = apply;
        this.mapper = mapper;
    }

    @PostConstruct
    void start() {
        consumer = new Thread(this::consume, Topics.BET_SETTLEMENTS + "-consumer");
        consumer.setDaemon(true);
        consumer.start();
    }

    @PreDestroy
    void stop() {
        consumer.interrupt();
    }

    @Override
    public void send(SettlementMessage message) {
        try {
            log.info("{} {}", Topics.BET_SETTLEMENTS, mapper.writeValueAsString(message));
            queue.put(message);
        } catch (JsonProcessingException failure) {
            throw new IllegalStateException("settlement message was not logged", failure);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("settlement message was not queued", interrupted);
        }
    }

    private void consume() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                apply.execute(queue.take());
            } catch (InterruptedException stopped) {
                return;
            } catch (RuntimeException failure) {
                log.error("settlement failed, message dropped", failure);
            }
        }
    }
}
