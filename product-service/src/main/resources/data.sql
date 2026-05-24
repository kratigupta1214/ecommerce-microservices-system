INSERT IGNORE INTO products (id, name, description, price, category, sku, active, created_at, updated_at)
VALUES
(1, 'Wireless Headphones', 'Noise cancelling over-ear headphones', 149.99, 'Electronics', 'WH-001', true, NOW(), NOW()),
(2, 'Smart Watch', 'Fitness tracking smart watch with GPS', 299.99, 'Electronics', 'SW-001', true, NOW(), NOW()),
(3, 'Running Shoes', 'Lightweight running shoes for daily training', 89.99, 'Sports', 'RS-001', true, NOW(), NOW()),
(4, 'Coffee Maker', 'Programmable drip coffee maker 12-cup', 59.99, 'Home', 'CM-001', true, NOW(), NOW());
