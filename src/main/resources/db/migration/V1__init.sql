CREATE TABLE app_users (
    id              BIGSERIAL PRIMARY KEY,
    email           VARCHAR(320) NOT NULL UNIQUE,
    name            VARCHAR(255),
    funding_balance NUMERIC(19, 4) NOT NULL,
    version         BIGINT NOT NULL DEFAULT 0,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE investment_accounts (
    id               BIGSERIAL PRIMARY KEY,
    user_id          BIGINT NOT NULL REFERENCES app_users (id) ON DELETE CASCADE,
    name             VARCHAR(255) NOT NULL,
    balance          NUMERIC(19, 4) NOT NULL DEFAULT 0,
    active           BOOLEAN NOT NULL DEFAULT TRUE,
    default_account  BOOLEAN NOT NULL DEFAULT FALSE,
    version          BIGINT NOT NULL DEFAULT 0,
    created_at       TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_investment_accounts_user_name UNIQUE (user_id, name)
);

CREATE UNIQUE INDEX uq_one_default_account_per_user
    ON investment_accounts (user_id)
    WHERE default_account;

CREATE TABLE account_transactions (
    id               BIGSERIAL PRIMARY KEY,
    account_id       BIGINT NOT NULL REFERENCES investment_accounts (id) ON DELETE CASCADE,
    tx_type          VARCHAR(40) NOT NULL,
    amount           NUMERIC(19, 4) NOT NULL,
    purchase_amount  NUMERIC(19, 4),
    round_up_amount  NUMERIC(19, 4),
    tax_withheld     NUMERIC(19, 4),
    gross_withdrawal NUMERIC(19, 4),
    net_to_user      NUMERIC(19, 4),
    description      VARCHAR(512),
    correlation_id   UUID NOT NULL,
    created_at       TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_account_transactions_account_created
    ON account_transactions (account_id, created_at DESC, id DESC);
