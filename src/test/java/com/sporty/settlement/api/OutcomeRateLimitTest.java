package com.sporty.settlement.api;

import static org.mockito.Mockito.mock;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.sporty.settlement.application.OutcomeRateLimiter;
import com.sporty.settlement.application.PublishEventOutcome;
import java.net.URI;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class OutcomeRateLimitTest {

    @Test
    void secondPublishIsRejectedWhenTheLimitIsOne() throws Exception {
        MockMvc mvc = MockMvcBuilders.standaloneSetup(new EventOutcomeController(mock(PublishEventOutcome.class)))
                .addFilters(new OutcomeRateLimitFilter(new OutcomeRateLimiter(1, Duration.ofMinutes(1))))
                .build();
        String body = "{\"eventId\":\"e1\",\"eventName\":\"Final\",\"eventWinnerId\":\"w1\"}";

        mvc.perform(post("/event-outcomes").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isAccepted());
        mvc.perform(post("/event-outcomes").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isTooManyRequests());
    }

    @Test
    void otherSpellingsOfThePublishPathAreCountedToo() throws Exception {
        MockMvc mvc = MockMvcBuilders.standaloneSetup(new EventOutcomeController(mock(PublishEventOutcome.class)))
                .addFilters(new OutcomeRateLimitFilter(new OutcomeRateLimiter(1, Duration.ofMinutes(1))))
                .build();
        String body = "{\"eventId\":\"e1\",\"eventName\":\"Final\",\"eventWinnerId\":\"w1\"}";

        mvc.perform(post("/event-outcomes").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isAccepted());
        for (String spelling : new String[] {"/event-outcomes;x=1", "/event%2Doutcomes"}) {
            mvc.perform(post(URI.create(spelling)).contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isTooManyRequests());
        }
    }
}
