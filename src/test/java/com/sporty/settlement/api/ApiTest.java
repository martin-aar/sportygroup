package com.sporty.settlement.api;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.sporty.settlement.application.LoadBet;
import com.sporty.settlement.application.OutcomeRateLimiter;
import com.sporty.settlement.application.PublishEventOutcome;
import com.sporty.settlement.domain.Bet;
import com.sporty.settlement.domain.BetStatus;
import com.sporty.settlement.domain.SettlementResult;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = {EventOutcomeController.class, BetController.class})
@Import(ApiErrors.class)
class ApiTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private PublishEventOutcome publishEventOutcome;

    @MockitoBean
    private LoadBet loadBet;

    @MockitoBean
    private OutcomeRateLimiter limiter;

    @BeforeEach
    void allowPublishes() {
        when(limiter.allow(any())).thenReturn(true);
    }

    @Test
    void publishAcceptsACompleteOutcome() throws Exception {
        mvc.perform(post("/event-outcomes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"eventId\":\"e1\",\"eventName\":\"Final\",\"eventWinnerId\":\"w1\"}"))
                .andExpect(status().isAccepted());
    }

    @Test
    void missingFieldIsRejected() throws Exception {
        mvc.perform(post("/event-outcomes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"eventName\":\"Final\",\"eventWinnerId\":\"w1\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void brokerFailureIsUnavailable() throws Exception {
        doThrow(new IllegalStateException("down")).when(publishEventOutcome).execute(any());

        mvc.perform(post("/event-outcomes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"eventId\":\"e1\",\"eventName\":\"Final\",\"eventWinnerId\":\"w1\"}"))
                .andExpect(status().isServiceUnavailable());
    }

    @Test
    void unknownBetIsNotFound() throws Exception {
        when(loadBet.execute("missing")).thenReturn(Optional.empty());

        mvc.perform(get("/bets/missing")).andExpect(status().isNotFound());
    }

    @Test
    void knownBetIsReturned() throws Exception {
        Bet bet = Bet.open("bet-1", "user-1", "e1", "market-1", "w1", new BigDecimal("10.00"));
        bet.settle("w1");
        when(loadBet.execute("bet-1")).thenReturn(Optional.of(bet));

        mvc.perform(get("/bets/bet-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(BetStatus.SETTLED.name()))
                .andExpect(jsonPath("$.result").value(SettlementResult.WON.name()));
    }
}
