package com.sporty.settlement.application;

import com.sporty.settlement.domain.Bet;
import com.sporty.settlement.domain.BetRepository;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public final class LoadBet {

    private final BetRepository bets;
    private final SettledBetCache cache;

    public LoadBet(BetRepository bets, SettledBetCache cache) {
        this.bets = bets;
        this.cache = cache;
    }

    public Optional<Bet> execute(String betId) {
        Optional<Bet> cached = cache.find(betId);
        if (cached.isPresent()) {
            return cached;
        }
        Optional<Bet> loaded = bets.findById(betId);
        loaded.ifPresent(cache::remember);
        return loaded;
    }
}
