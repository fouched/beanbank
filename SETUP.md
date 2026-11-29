# Setup

## Initial security setup
Replace credential as required
```postgresql
-- 1. Seed Roles (Fixed deterministic UUIDs for system roles)
INSERT INTO security_mgmt.roles (id, name) VALUES
    ('01900000-0000-7000-8000-000000000001', 'ADMIN'),
    ('01900000-0000-7000-8000-000000000002', 'CUSTOMER')
ON CONFLICT (name) DO NOTHING;

-- 2. Seed Permissions
INSERT INTO security_mgmt.permissions (id, name) VALUES
    ('01900000-0000-7000-8001-000000000001', 'user.read.own'),
    ('01900000-0000-7000-8001-000000000002', 'user.read.all'),
    ('01900000-0000-7000-8001-000000000003', 'user.update'),
    ('01900000-0000-7000-8001-000000000004', 'user.delete'),
    ('01900000-0000-7000-8001-000000000005', 'user.search'),
    ('01900000-0000-7000-8001-000000000006', 'user.stats'),
    ('01900000-0000-7000-8001-000000000007', 'account.read.own'),
    ('01900000-0000-7000-8001-000000000008', 'account.read.all'),
    ('01900000-0000-7000-8001-000000000009', 'account.update'),
    ('01900000-0000-7000-8001-000000000010', 'account.delete'),
    ('01900000-0000-7000-8001-000000000011', 'account.search'),
    ('01900000-0000-7000-8001-000000000012', 'account.stats')
ON CONFLICT (name) DO NOTHING;

-- 3. Assign All Permissions to ADMIN
INSERT INTO security_mgmt.role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM security_mgmt.roles r
         CROSS JOIN security_mgmt.permissions p
WHERE r.name = 'ADMIN'
ON CONFLICT DO NOTHING;

-- 4. Assign Customer Permissions
INSERT INTO security_mgmt.role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM (
         VALUES
             ('CUSTOMER', 'account.read.own'),
             ('CUSTOMER', 'user.read.own')
     ) AS rp(role_name, permission_name)
         JOIN security_mgmt.roles r ON r.name = rp.role_name
         JOIN security_mgmt.permissions p ON p.name = rp.permission_name
ON CONFLICT DO NOTHING;

--5. Seed initial ADMIN user for local/test environments (me@somewhere.com / SecurePass123)
-- Deterministic UUIDv7 for idempotency
-- DEV / TEST ONLY
-- Admin User:
-- Username: me@somewhere.com
-- Password: SecurePass123
WITH admin_seed AS (
    SELECT
        '01900000-0000-7000-8000-000000000099'::UUID AS user_id,
        'me@somewhere.com' AS email,
        -- Replace with output of new BCryptPasswordEncoder(12).encode("SecurePass123")
        '$2a$12$mIQBnsmUA3IMRWwpD8eg6e4NDqOrasjKUrs27eL8d/J0FuaNQ9v5y' AS password_hash
)
INSERT INTO security_mgmt.user_credentials (user_id, email, password_hash, status)
SELECT user_id, email, password_hash, 'ACTIVE'
FROM admin_seed
ON CONFLICT (email) DO NOTHING;

INSERT INTO security_mgmt.user_roles (user_id, role_id)
SELECT '01900000-0000-7000-8000-000000000099'::UUID, r.id
FROM security_mgmt.roles r
WHERE r.name = 'ADMIN'
ON CONFLICT DO NOTHING;

INSERT INTO user_mgmt.users (id, email, first_name, last_name, status)
VALUES (
           '01900000-0000-7000-8000-000000000099'::UUID,
           'me@somewhere.com',
           'me',
           'somewhere',
           'ACTIVE'
       )
ON CONFLICT (email) DO NOTHING;
```