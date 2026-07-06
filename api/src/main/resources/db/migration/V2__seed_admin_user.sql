-- password: password
INSERT INTO users (email, password_hash, display_name, enabled)
VALUES (
    'admin@example.com',
    '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi',
    '管理者',
    TRUE
);
