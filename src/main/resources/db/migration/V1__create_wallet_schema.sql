CREATE TABLE wallets (
    id UUID PRIMARY KEY,
    owner_id UUID NOT NULL,
    balance NUMERIC(19, 2) NOT NULL CHECK (balance >= 0),
    version BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE wallet_transactions (
    id UUID PRIMARY KEY,
    from_wallet_id UUID NOT NULL REFERENCES wallets(id),
    to_wallet_id UUID NOT NULL REFERENCES wallets(id),
    amount NUMERIC(19, 2) NOT NULL CHECK (amount > 0),
    created_at TIMESTAMPTZ NOT NULL,
    idempotency_key varchar UNIQUE DEFAULT NULL
);

CREATE INDEX idx_wallet_transactions_from_wallet_created_at
    ON wallet_transactions (from_wallet_id, created_at DESC, id DESC);

CREATE INDEX idx_wallet_transactions_to_wallet_created_at
    ON wallet_transactions (to_wallet_id, created_at DESC, id DESC);
