CREATE TABLE bets (
    bet_id VARCHAR(64) PRIMARY KEY,
    user_id VARCHAR(64) NOT NULL,
    event_id VARCHAR(64) NOT NULL,
    event_market_id VARCHAR(64) NOT NULL,
    event_winner_id VARCHAR(64) NOT NULL,
    bet_amount DECIMAL(19, 2) NOT NULL,
    status VARCHAR(32) NOT NULL,
    result VARCHAR(32)
);
