CREATE TABLE users (
    id            UUID PRIMARY KEY,
    email         VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role          VARCHAR(20)  NOT NULL,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE accounts (
    id             UUID PRIMARY KEY,
    account_number VARCHAR(34)   NOT NULL UNIQUE,
    user_id        UUID          NOT NULL REFERENCES users(id),
    balance        NUMERIC(19,4) NOT NULL,
    currency       VARCHAR(3)    NOT NULL,
    version        BIGINT        NOT NULL,
    created_at     TIMESTAMPTZ   NOT NULL DEFAULT now()
);

CREATE TABLE transactions (
    id                     UUID PRIMARY KEY,
    source_account_id      UUID          REFERENCES accounts(id),
    destination_account_id UUID          REFERENCES accounts(id),
    type                   VARCHAR(20)   NOT NULL,
    amount                 NUMERIC(19,4) NOT NULL,
    currency               VARCHAR(3)    NOT NULL,
    status                 VARCHAR(20)   NOT NULL,
    created_at             TIMESTAMPTZ   NOT NULL DEFAULT now()
);

CREATE INDEX idx_accounts_user_id  ON accounts(user_id);
CREATE INDEX idx_tx_source         ON transactions(source_account_id);
CREATE INDEX idx_tx_destination    ON transactions(destination_account_id);