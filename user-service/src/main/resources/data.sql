-- Default password for seed users: password
INSERT IGNORE INTO users (id, username, email, password, role, first_name, last_name, active, created_at, updated_at)
VALUES
(1, 'admin', 'admin@ecommerce.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'ADMIN', 'System', 'Admin', true, NOW(), NOW()),
(2, 'john', 'john@example.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'USER', 'John', 'Doe', true, NOW(), NOW());
