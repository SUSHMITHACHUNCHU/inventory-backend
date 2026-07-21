
DELETE FROM stock;
DELETE FROM products;


ALTER TABLE products AUTO_INCREMENT = 1;
ALTER TABLE stock AUTO_INCREMENT = 1;


INSERT INTO products (name, barcode, category, unit_price) VALUES
('A4 Paper Ream (500 sheets)', 'STA-PPR-500', 'Stationery', 4.50),
('Ballpoint Pens (Box of 50)', 'STA-PEN-050', 'Stationery', 6.00),
('LED Bulb 9W', 'ELE-BLB-009', 'Electronics', 2.75),
('Hand Sanitizer 500ml', 'HYG-SAN-500', 'Hygiene', 3.20),
('Printer Ink Cartridge (Black)', 'ELE-INK-BLK', 'Electronics', 18.00),
('Packing Tape Roll', 'PKG-TPE-001', 'Packaging', 1.50),
('Cardboard Box (Medium)', 'PKG-BOX-MED', 'Packaging', 2.10),
('Notebook A5 (200 pages)', 'STA-NBK-200', 'Stationery', 3.00);

INSERT INTO stock (product_id, quantity) VALUES
(1, 500),
(2, 120),
(3, 8),
(4, 60),
(5, 0),
(6, 300),
(7, 250),
(8, 15);
UPDATE users SET role = 'admin' WHERE email = 'sushmithachunchu41@gmail.com';
