package com.sporty.settlement.messaging;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sporty.settlement.application.ApplySettlement;
import com.sporty.settlement.domain.SettlementMessage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class InMemorySettlementBusTest {

    private final ApplySettlement apply = Mockito.mock(ApplySettlement.class);
    private final InMemorySettlementBus bus = new InMemorySettlementBus(apply, new ObjectMapper());

    @BeforeEach
    void start() {
        bus.start();
    }

    @AfterEach
    void stop() {
        bus.stop();
    }

    @Test
    void consumerSettlesWhatTheProducerSent() {
        SettlementMessage message = new SettlementMessage("bet-1", "e1", "w1");

        bus.send(message);

        verify(apply, timeout(2_000)).execute(message);
    }

    @Test
    void aFailedSettlementDoesNotStopTheConsumer() {
        SettlementMessage bad = new SettlementMessage("bet-1", "e1", "w1");
        SettlementMessage good = new SettlementMessage("bet-2", "e1", "w1");
        doThrow(new IllegalStateException("boom")).when(apply).execute(bad);

        bus.send(bad);
        bus.send(good);

        verify(apply, timeout(2_000)).execute(good);
    }
}
