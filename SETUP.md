# Setup

## Initial security setup
Replace credentials as required
```postgresql
-- 1. Seed UUID - a convention only.
-- Used for readability and collision avoidance.
-- Application logic must never infer meaning from UUID values.
--
-- format:
-- 01900000-0000-MMMM-AAAA-SSSSSSSSSSSS
--
-- MMMM = module
-- AAAA = action
-- SSSS = sequence

INSERT INTO security_mgmt.roles (id, name) VALUES
                                               ('01900000-0000-0001-0001-000000000001', 'ADMIN'),
                                               ('01900000-0000-0001-0001-000000000002', 'CUSTOMER')
ON CONFLICT (name) DO NOTHING;

-- 2. Seed Permissions
INSERT INTO security_mgmt.permissions (id, name) VALUES
                                                     -- user permissions
                                                     ('01900000-0000-0002-0001-000000000001', 'user.read.own'),
                                                     ('01900000-0000-0002-0001-000000000002', 'user.read.all'),
                                                     ('01900000-0000-0002-0002-000000000001', 'user.update'),
                                                     ('01900000-0000-0002-0003-000000000001', 'user.delete'),
                                                     ('01900000-0000-0002-0004-000000000001', 'user.search'),
                                                     ('01900000-0000-0002-0005-000000000001', 'user.stats'),
                                                     ('01900000-0000-0002-0006-000000000001', 'user.revoke'),
                                                     -- account permissions
                                                     ('01900000-0000-0003-0001-000000000001', 'account.read.own'),
                                                     ('01900000-0000-0003-0001-000000000002', 'account.read.all'),
                                                     ('01900000-0000-0003-0002-000000000001', 'account.update'),
                                                     ('01900000-0000-0003-0003-000000000001', 'account.delete'),
                                                     ('01900000-0000-0003-0004-000000000001', 'account.search'),
                                                     ('01900000-0000-0003-0005-000000000001', 'account.stats')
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
        'fouched@gmail.com' AS username,
        -- Replace with output of new BCryptPasswordEncoder(12).encode("SecurePass123")
        '$2a$12$mIQBnsmUA3IMRWwpD8eg6e4NDqOrasjKUrs27eL8d/J0FuaNQ9v5y' AS password_hash
)
INSERT INTO security_mgmt.user_credentials (user_id, username, password_hash, status)
SELECT user_id, username, password_hash, 'ACTIVE'
FROM admin_seed
ON CONFLICT (username) DO NOTHING;

INSERT INTO security_mgmt.user_roles (user_id, role_id)
SELECT '01900000-0000-7000-8000-000000000099'::UUID, r.id
FROM security_mgmt.roles r
WHERE r.name = 'ADMIN'
ON CONFLICT DO NOTHING;

INSERT INTO user_mgmt.users (id, email, first_name, last_name, status)
VALUES (
           '01900000-0000-7000-8000-000000000099'::UUID,
           'fouched@gmail.com',
           'Fouche',
           'du Preez',
           'ACTIVE'
       )
ON CONFLICT (email) DO NOTHING;
```