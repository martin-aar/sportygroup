package com.sporty.settlement.api;

import com.sporty.settlement.application.LoadBet;
import com.sporty.settlement.domain.Bet;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public final class BetController {

    private final LoadBet loadBet;

    public BetController(LoadBet loadBet) {
        this.loadBet = loadBet;
    }

    @GetMapping("/bets/{betId}")
    public BetResponse get(@PathVariable String betId) {
        Bet bet = loadBet.execute(betId).orElseThrow(() -> new BetNotFound(betId));
        return BetResponse.from(bet);
    }
}
