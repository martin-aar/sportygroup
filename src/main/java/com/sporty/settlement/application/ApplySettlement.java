package com.sporty.settlement.application;

import com.sporty.settlement.domain.Bet;
import com.sporty.settlement.domain.BetRepository;
import com.sporty.settlement.domain.SettlementMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public final class ApplySettlement {

    private static final Logger log = LoggerFactory.getLogger(ApplySettlement.class);

    private final BetRepository bets;

    public ApplySettlement(BetRepository bets) {
        this.bets = bets;
    }

    public void execute(SettlementMessage message) {
        Bet bet = bets.findById(message.betId()).orElse(null);
        if (bet == null) {
            log.warn("no bet {} to settle", message.betId());
            return;
        }
        if (!bet.eventId().equals(message.eventId())) {
            log.warn("bet {} belongs to event {}, message said {}", bet.betId(), bet.eventId(), message.eventId());
            return;
        }
        bet.settle(message.outcomeWinnerId());
        bets.save(bet);
    }
}
