CREATE TABLE account_mgmt.accounts (
    id             UUID PRIMARY KEY,
    user_id        UUID NOT NULL, -- Logical reference to user_mgmt.users(id)
    user_email     TEXT NOT NULL, -- Denormalized for fast admin search without cross-schema joins
    account_number VARCHAR(11) UNIQUE NOT NULL,
    balance        NUMERIC(18, 4) NOT NULL DEFAULT 0.0000,
    currency       VARCHAR(20) NOT NULL DEFAULT 'ZAR',
    account_type   VARCHAR(20) NOT NULL,
    status         VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    version        BIGINT NOT NULL DEFAULT 0, -- JPA optimistic locking for balance/status updates
    created_at     TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Indexes for common lookup patterns (my accounts, admin email search)
CREATE INDEX idx_accounts_user_id ON account_mgmt.accounts(user_id);
CREATE INDEX idx_accounts_user_email ON account_mgmt.accounts(LOWER(user_email));

-- Reuse shared trigger function from root migration
CREATE TRIGGER trg_accounts_updated_at
    BEFORE UPDATE ON account_mgmt.accounts
    FOR EACH ROW
EXECUTE FUNCTION public.set_updated_at();
