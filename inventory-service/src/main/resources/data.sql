INSERT IGNORE INTO inventory (id, product_id, product_name, sku, quantity, reserved_quantity, reorder_level, created_at, updated_at)
VALUES
(1, 1, 'Wireless Headphones', 'WH-001', 100, 0, 10, NOW(), NOW()),
(2, 2, 'Smart Watch', 'SW-001', 50, 0, 5, NOW(), NOW()),
(3, 3, 'Running Shoes', 'RS-001', 200, 0, 20, NOW(), NOW()),
(4, 4, 'Coffee Maker', 'CM-001', 75, 0, 15, NOW(), NOW());
