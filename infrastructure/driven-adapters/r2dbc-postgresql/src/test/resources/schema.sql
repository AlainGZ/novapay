CREATE TABLE accounts (
    id             UUID PRIMARY KEY,
    account_number VARCHAR(34)   NOT NULL UNIQUE,
    user_id        UUID          NOT NULL,
    balance        NUMERIC(19,4) NOT NULL,
    currency       VARCHAR(3)    NOT NULL,
    version        BIGINT        NOT NULL
);

CREATE TABLE transactions (
    id                     UUID PRIMARY KEY,
    source_account_id      UUID,
    destination_account_id UUID,
    type                   VARCHAR(20)   NOT NULL,
    amount                 NUMERIC(19,4) NOT NULL,
    currency               VARCHAR(3)    NOT NULL,
    status                 VARCHAR(20)   NOT NULL,
    created_at             TIMESTAMPTZ   NOT NULL DEFAULT now()
);