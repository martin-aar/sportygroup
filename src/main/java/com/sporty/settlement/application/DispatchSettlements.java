package com.sporty.settlement.application;

import com.sporty.settlement.domain.Bet;
import com.sporty.settlement.domain.BetRepository;
import com.sporty.settlement.domain.EventOutcome;
import com.sporty.settlement.domain.SettlementMessage;
import org.springframework.stereotype.Service;

@Service
public final class DispatchSettlements {

    private final BetRepository bets;
    private final SettlementBus bus;

    public DispatchSettlements(BetRepository bets, SettlementBus bus) {
        this.bets = bets;
        this.bus = bus;
    }

    public void execute(EventOutcome outcome) {
        for (Bet bet : bets.findOpenByEventId(outcome.eventId())) {
            bus.send(new SettlementMessage(bet.betId(), bet.eventId(), outcome.eventWinnerId()));
            // The bus may settle inside send. Only an OPEN row becomes DISPATCHED.
            bets.markDispatchedIfOpen(bet.betId());
        }
    }
}
