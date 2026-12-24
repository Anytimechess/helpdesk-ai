-- V2: Temporary dev users so Feature 1 ticket creation has valid foreign keys before JWT Auth (Feature 2).
INSERT INTO users (id, email, password_hash, full_name, role)
VALUES
    (1, 'customer@helpdesk.local', '$2a$10$dev.placeholder.hash.only.for.feature1', 'Demo Customer', 'CUSTOMER'),
    (2, 'agent@helpdesk.local', '$2a$10$dev.placeholder.hash.only.for.feature1', 'Demo Agent', 'AGENT')
ON CONFLICT (email) DO NOTHING;

-- Advance the BIGSERIAL sequence past explicit seed IDs so future inserts do not collide.
SELECT setval(pg_get_serial_sequence('users', 'id'), COALESCE((SELECT MAX(id) FROM users), 1));
