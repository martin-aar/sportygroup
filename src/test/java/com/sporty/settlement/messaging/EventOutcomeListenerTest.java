package com.sporty.settlement.messaging;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sporty.settlement.application.DispatchSettlements;
import com.sporty.settlement.domain.Bet;
import com.sporty.settlement.domain.BetRepository;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class EventOutcomeListenerTest {

    @Test
    void brokenPayloadIsSkipped() {
        AtomicInteger reads = new AtomicInteger();
        EventOutcomeListener listener = listener(reads);

        assertThatCode(() -> listener.onOutcome("not-json")).doesNotThrowAnyException();
        assertThatCode(() -> listener.onOutcome("{}")).doesNotThrowAnyException();
        assertThat(reads).hasValue(0);
    }

    @Test
    void readablePayloadIsDispatched() {
        AtomicInteger reads = new AtomicInteger();
        EventOutcomeListener listener = listener(reads);

        listener.onOutcome("{\"eventId\":\"e1\",\"eventName\":\"Final\",\"eventWinnerId\":\"w1\"}");

        assertThat(reads).hasValue(1);
    }

    private static EventOutcomeListener listener(AtomicInteger reads) {
        BetRepository bets = new BetRepository() {
            @Override
            public Optional<Bet> findById(String betId) {
                return Optional.empty();
            }

            @Override
            public List<Bet> findOpenByEventId(String eventId) {
                reads.incrementAndGet();
                return List.of();
            }

            @Override
            public void save(Bet bet) {
            }

            @Override
            public boolean markDispatchedIfOpen(String betId) {
                return false;
            }
        };
        return new EventOutcomeListener(new ObjectMapper(), new DispatchSettlements(bets, message -> {
        }));
    }
}
