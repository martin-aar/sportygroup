package com.sporty.settlement.application;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import org.junit.jupiter.api.Test;

class OutcomeRateLimiterTest {

    @Test
    void allowsTwoThenRejectsUntilTheWindowMoves() {
        OutcomeRateLimiter limiter = new OutcomeRateLimiter(2, Duration.ofMinutes(1));

        assertThat(limiter.allow("10.0.0.1")).isTrue();
        assertThat(limiter.allow("10.0.0.1")).isTrue();
        assertThat(limiter.allow("10.0.0.1")).isFalse();
        assertThat(limiter.allow("10.0.0.2")).isTrue();
    }
}
