package com.sporty.settlement.application;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.sporty.settlement.domain.Bet;
import com.sporty.settlement.domain.BetStatus;
import java.time.Duration;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class SettledBetCache {

    private final Cache<String, Bet> settled;

    public SettledBetCache() {
        this.settled = Caffeine.newBuilder()
                .maximumSize(500)
                .expireAfterWrite(Duration.ofMinutes(5))
                .build();
    }

    public Optional<Bet> find(String betId) {
        Bet bet = settled.getIfPresent(betId);
        return bet == null ? Optional.empty() : Optional.of(copy(bet));
    }

    public void remember(Bet bet) {
        if (bet.status() == BetStatus.SETTLED) {
            settled.put(bet.betId(), copy(bet));
        }
    }

    private static Bet copy(Bet bet) {
        return Bet.restore(
                bet.betId(),
                bet.userId(),
                bet.eventId(),
                bet.eventMarketId(),
                bet.eventWinnerId(),
                bet.amount(),
                bet.status(),
                bet.result()
        );
    }
}
