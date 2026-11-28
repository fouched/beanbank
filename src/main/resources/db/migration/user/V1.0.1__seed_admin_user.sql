-- Seed initial ADMIN user for local/test environments (fouched@gmail.com / SecurePass123)
-- Deterministic UUIDv7 for idempotency
-- DEV / TEST ONLY
-- Admin User:
-- Username: fouched@gmail.com
-- Password: SecurePass123
WITH admin_seed AS (
    SELECT
        '01900000-0000-7000-8000-000000000099'::UUID AS user_id,
        'fouched@gmail.com' AS email,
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
    'fouched@gmail.com',
    'Fouche',
    'du Preez',
    'ACTIVE'
)
ON CONFLICT (email) DO NOTHING;
