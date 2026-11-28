CREATE TABLE account_mgmt.accounts (
    id              UUID PRIMARY KEY,
    user_id         UUID NOT NULL, -- Logical reference to users.users(id); no cross-schema FK
    account_number  VARCHAR(32) UNIQUE NOT NULL,
    balance         NUMERIC(18, 4) NOT NULL DEFAULT 0.0000,
    currency        VARCHAR(3) NOT NULL,
    account_type    VARCHAR(20) NOT NULL,
    account_status  VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at      TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_accounts_user_id ON account_mgmt.accounts(user_id);

CREATE TRIGGER trg_accounts_updated_at
    BEFORE UPDATE ON account_mgmt.accounts
    FOR EACH ROW
EXECUTE FUNCTION public.set_updated_at();
