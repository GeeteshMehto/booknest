-- Default admin user (password: admin123)
INSERT INTO users (full_name, email, password_hash, role, provider, mobile, created_at)
VALUES ('Admin User', 'admin@booknest.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ADMIN', 'LOCAL', '9999999999', NOW())
ON DUPLICATE KEY UPDATE email = email;
