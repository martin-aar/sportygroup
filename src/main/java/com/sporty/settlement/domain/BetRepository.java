package com.sporty.settlement.domain;

import java.util.List;
import java.util.Optional;

public interface BetRepository {

    Optional<Bet> findById(String betId);

    List<Bet> findOpenByEventId(String eventId);

    void save(Bet bet);

    boolean markDispatchedIfOpen(String betId);
}
