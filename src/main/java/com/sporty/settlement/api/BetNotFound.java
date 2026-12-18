package com.sporty.settlement.api;

public final class BetNotFound extends RuntimeException {

    public BetNotFound(String betId) {
        super(betId);
    }
}
