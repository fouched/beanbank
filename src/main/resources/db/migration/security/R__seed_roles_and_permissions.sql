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
