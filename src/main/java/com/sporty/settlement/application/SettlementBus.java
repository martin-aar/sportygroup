package com.sporty.settlement.application;

import com.sporty.settlement.domain.SettlementMessage;

public interface SettlementBus {

    void send(SettlementMessage message);
}
