-- =============================================
-- Seed: Default admin user
-- Password: admin123! (BCrypt hashed)
-- =============================================

SET search_path TO km_auth;

-- admin / admin123!
INSERT INTO users (username, email, password_hash, display_name, status) VALUES
('admin', 'admin@kubemanager.local', '$2a$12$LJ3m4ys3hz.Y7F1OIqGmRuKNnPiVJLhNWjxvNzBmSNPnMpOFdwqWa', 'System Admin', 'ACTIVE');

-- admin에게 platform-admin 역할 바인딩
INSERT INTO role_bindings (user_id, role_id, scope_type) VALUES
(1, (SELECT id FROM roles WHERE name = 'platform-admin' AND scope = 'PLATFORM'), 'PLATFORM');
