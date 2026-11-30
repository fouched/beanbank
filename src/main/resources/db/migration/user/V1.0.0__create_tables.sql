CREATE TABLE user_mgmt.users (
    id         UUID PRIMARY KEY,
    email      TEXT UNIQUE NOT NULL,
    first_name TEXT NOT NULL,
    last_name  TEXT NOT NULL,
    status     VARCHAR(30) NOT NULL DEFAULT 'PENDING_KYC',
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TRIGGER trg_users_updated_at
    BEFORE UPDATE ON user_mgmt.users
    FOR EACH ROW
EXECUTE FUNCTION public.set_updated_at();

