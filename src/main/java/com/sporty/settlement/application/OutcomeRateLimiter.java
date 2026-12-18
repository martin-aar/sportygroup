package com.sporty.settlement.application;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class OutcomeRateLimiter {

    static final int MAX_REQUESTS = 10;

    private final int maxRequests;
    private final Cache<String, AtomicInteger> counts;

    @Autowired
    public OutcomeRateLimiter() {
        this(MAX_REQUESTS, Duration.ofSeconds(1));
    }

    public OutcomeRateLimiter(int maxRequests, Duration window) {
        this.maxRequests = maxRequests;
        this.counts = Caffeine.newBuilder()
                .maximumSize(10_000)
                .expireAfterWrite(window)
                .build();
    }

    public boolean allow(String client) {
        AtomicInteger count = counts.get(client, key -> new AtomicInteger());
        return count.incrementAndGet() <= maxRequests;
    }
}
