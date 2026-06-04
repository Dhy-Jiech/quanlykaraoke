-- V2: Seed data for Karaoke Management System

-- Staff accounts (password: admin123 -> BCrypt hash)
INSERT INTO staff (username, password_hash, full_name, phone, role, shift, salary, is_active) VALUES
('admin', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj0jMbF1xNW2', 'Nguyễn Quản Trị', '0901234567', 'ADMIN', 'MORNING', 15000000.00, TRUE),
('cashier', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj0jMbF1xNW2', 'Trần Thu Ngân', '0907654321', 'CASHIER', 'AFTERNOON', 8000000.00, TRUE),
('manager1', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj0jMbF1xNW2', 'Lê Văn Quản', '0912345678', 'MANAGER', 'MORNING', 12000000.00, TRUE),
('staff1', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj0jMbF1xNW2', 'Phạm Nhân Viên', '0923456789', 'STAFF', 'EVENING', 6000000.00, TRUE);

-- Rooms (3 sample rooms)
INSERT INTO rooms (name, type, capacity, hourly_rate, status, description) VALUES
('Phòng 01 - Standard', 'STANDARD', 10, 150000.00, 'AVAILABLE', 'Phòng tiêu chuẩn, máy lạnh, 2 microphone, màn hình 55 inch'),
('Phòng 02 - VIP', 'VIP', 20, 300000.00, 'AVAILABLE', 'Phòng VIP cao cấp, hệ thống âm thanh Bose, 4 microphone, màn hình 75 inch, sofa da'),
('Phòng 03 - Couple', 'COUPLE', 4, 200000.00, 'AVAILABLE', 'Phòng đôi lãng mạn, thiết kế riêng tư, màn hình 65 inch, 2 microphone không dây'),
('Phòng 04 - Standard', 'STANDARD', 12, 150000.00, 'AVAILABLE', 'Phòng tiêu chuẩn, máy lạnh, 2 microphone, màn hình 55 inch'),
('Phòng 05 - VIP', 'VIP', 25, 350000.00, 'MAINTENANCE', 'Phòng VIP siêu lớn, DJ booth, màn hình 85 inch, hệ thống đèn LED');

-- Menu categories (5 categories)
INSERT INTO menu_categories (name, description, sort_order, is_active) VALUES
('Đồ uống có cồn', 'Bia, rượu, cocktail các loại', 1, TRUE),
('Đồ uống không cồn', 'Nước ngọt, nước ép, trà, cà phê', 2, TRUE),
('Đồ ăn nhẹ', 'Snack, chips, kẹo, hạt các loại', 3, TRUE),
('Đồ ăn nóng', 'Mì, cháo, xúc xích, khoai tây chiên', 4, TRUE),
('Dịch vụ thêm', 'Microphone thêm, đặt bài, dịch vụ đặc biệt', 5, TRUE);

-- Menu items (3 per category = 15 items)
INSERT INTO menu_items (category_id, name, description, price, cost_price, stock_quantity, low_stock_threshold, unit, is_available) VALUES
-- Đồ uống có cồn (category 1)
(1, 'Bia Tiger lon', 'Bia Tiger 330ml', 35000.00, 18000.00, 200, 20, 'lon', TRUE),
(1, 'bia Heineken chai', 'Bia Heineken 330ml', 40000.00, 22000.00, 150, 20, 'chai', TRUE),
(1, 'Rượu Vodka Hà Nội', 'Vodka Hà Nội 500ml', 120000.00, 70000.00, 50, 5, 'chai', TRUE),

-- Đồ uống không cồn (category 2)
(2, 'Coca Cola lon', 'Coca Cola 330ml', 20000.00, 10000.00, 300, 30, 'lon', TRUE),
(2, 'Nước suối Lavie', 'Nước khoáng Lavie 500ml', 15000.00, 6000.00, 200, 20, 'chai', TRUE),
(2, 'Trà đào cam sả', 'Trà hoa quả tươi 500ml', 45000.00, 20000.00, 100, 10, 'ly', TRUE),

-- Đồ ăn nhẹ (category 3)
(3, 'Bắp rang bơ', 'Bắp rang bơ 100g', 30000.00, 12000.00, 80, 10, 'gói', TRUE),
(3, 'Hạt hướng dương', 'Hạt hướng dương rang muối 150g', 35000.00, 15000.00, 60, 10, 'túi', TRUE),
(3, 'Kẹo dẻo Mix', 'Kẹo dẻo đa dạng 200g', 40000.00, 18000.00, 50, 5, 'túi', TRUE),

-- Đồ ăn nóng (category 4)
(4, 'Xúc xích nướng', 'Xúc xích Đức nướng 3 cái', 55000.00, 25000.00, 100, 10, 'đĩa', TRUE),
(4, 'Khoai tây chiên', 'Khoai tây chiên giòn 200g', 50000.00, 20000.00, 80, 10, 'đĩa', TRUE),
(4, 'Mì tôm cay Hàn Quốc', 'Shin Ramyun nấu chín', 65000.00, 30000.00, 60, 5, 'tô', TRUE),

-- Dịch vụ thêm (category 5)
(5, 'Microphone không dây thêm', 'Thuê thêm 1 micro không dây', 50000.00, 0.00, 10, 2, 'cái', TRUE),
(5, 'Đặt bài ưu tiên', 'Ưu tiên bài theo yêu cầu', 20000.00, 0.00, 999, 0, 'lần', TRUE),
(5, 'Gói sinh nhật', 'Trang trí phòng sinh nhật cơ bản', 200000.00, 80000.00, 20, 2, 'gói', TRUE);

-- Sample customers
INSERT INTO customers (full_name, phone, email, loyalty_points, membership_tier, total_spent) VALUES
('Nguyễn Văn An', '0901111111', 'an.nguyen@email.com', 250, 'SILVER', 2500000.00),
('Trần Thị Bình', '0902222222', 'binh.tran@email.com', 650, 'GOLD', 6500000.00),
('Lê Minh Cường', '0903333333', NULL, 50, 'BASIC', 500000.00);

-- Sample equipment
INSERT INTO equipment (room_id, name, type, serial_number, status) VALUES
(1, 'Microphone Shure SM58 #1', 'MICROPHONE', 'SHR-001', 'WORKING'),
(1, 'Microphone Shure SM58 #2', 'MICROPHONE', 'SHR-002', 'WORKING'),
(1, 'Smart TV Samsung 55"', 'TV', 'SAM-TV-001', 'WORKING'),
(1, 'Loa JBL Eon 612', 'SPEAKER', 'JBL-001', 'WORKING'),
(2, 'Microphone Bose S1 Pro #1', 'MICROPHONE', 'BOSE-001', 'WORKING'),
(2, 'Smart TV LG 75"', 'TV', 'LG-TV-002', 'WORKING'),
(3, 'Microphone Sony ECM-W2BT', 'MICROPHONE', 'SNY-001', 'WORKING'),
(3, 'Smart TV Samsung 65"', 'TV', 'SAM-TV-003', 'WORKING'),
(NULL, 'Máy lạnh Daikin dự phòng', 'AC', 'DAI-001', 'NEEDS_REPAIR');

-- Sample voucher
INSERT INTO vouchers (code, discount_type, discount_value, min_order_amount, max_discount, valid_from, valid_to, usage_limit, is_active) VALUES
('WELCOME10', 'PERCENT', 10.00, 200000.00, 50000.00, '2024-01-01 00:00:00', '2026-12-31 23:59:59', 100, TRUE),
('FLAT50K', 'FIXED', 50000.00, 300000.00, NULL, '2024-01-01 00:00:00', '2026-12-31 23:59:59', 50, TRUE);
