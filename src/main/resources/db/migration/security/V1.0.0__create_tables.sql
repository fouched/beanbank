CREATE TABLE security_mgmt.user_credentials (
    user_id       UUID PRIMARY KEY, -- Logical reference to user_mgmt.users(id)
    email         TEXT UNIQUE NOT NULL, -- Denormalized login identifier for fast auth lookup
    password_hash TEXT NOT NULL,
    status        VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at    TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE security_mgmt.roles (
    id   UUID PRIMARY KEY,
    name VARCHAR(50) UNIQUE NOT NULL
);

CREATE TABLE security_mgmt.user_roles (
    user_id UUID NOT NULL, -- Intentional logical reference to users_mgmt.users(id) - cross module boundary
    role_id UUID NOT NULL REFERENCES security_mgmt.roles(id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, role_id)
);

CREATE TABLE security_mgmt.permissions (
    id   UUID PRIMARY KEY,
    name VARCHAR(100) UNIQUE NOT NULL
);

CREATE TABLE security_mgmt.role_permissions (
    role_id       UUID NOT NULL REFERENCES security_mgmt.roles(id) ON DELETE CASCADE,
    permission_id UUID NOT NULL REFERENCES security_mgmt.permissions(id) ON DELETE CASCADE,
    PRIMARY KEY (role_id, permission_id)
);

CREATE INDEX idx_user_roles_user_id ON security_mgmt.user_roles(user_id);

CREATE TRIGGER trg_user_credentials_updated_at
    BEFORE UPDATE ON security_mgmt.user_credentials
    FOR EACH ROW
EXECUTE FUNCTION public.set_updated_at();
