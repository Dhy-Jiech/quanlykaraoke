-- V1: Create all core tables for Karaoke Management System

-- Staff table (referenced by other tables)
CREATE TABLE staff (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    phone VARCHAR(20),
    role ENUM('ADMIN', 'MANAGER', 'CASHIER', 'STAFF') NOT NULL DEFAULT 'STAFF',
    shift ENUM('MORNING', 'AFTERNOON', 'EVENING', 'NIGHT') DEFAULT 'MORNING',
    salary DECIMAL(15, 2) DEFAULT 0,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_staff_username (username),
    INDEX idx_staff_role (role),
    INDEX idx_staff_active (is_active)
);

-- Rooms table
CREATE TABLE rooms (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    type ENUM('STANDARD', 'VIP', 'COUPLE') NOT NULL DEFAULT 'STANDARD',
    capacity INT NOT NULL DEFAULT 10,
    hourly_rate DECIMAL(15, 2) NOT NULL,
    status ENUM('AVAILABLE', 'OCCUPIED', 'MAINTENANCE', 'CLEANING') NOT NULL DEFAULT 'AVAILABLE',
    description TEXT,
    image_url VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_room_status (status),
    INDEX idx_room_type (type)
);

-- Customers table
CREATE TABLE customers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL UNIQUE,
    email VARCHAR(150),
    birthday DATE,
    loyalty_points INT NOT NULL DEFAULT 0,
    membership_tier ENUM('BASIC', 'SILVER', 'GOLD', 'DIAMOND') NOT NULL DEFAULT 'BASIC',
    total_spent DECIMAL(15, 2) NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_customer_phone (phone),
    INDEX idx_customer_tier (membership_tier),
    FULLTEXT INDEX idx_customer_search (full_name, phone)
);

-- Bookings table
CREATE TABLE bookings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    room_id BIGINT NOT NULL,
    customer_id BIGINT,
    start_time DATETIME NOT NULL,
    end_time DATETIME NOT NULL,
    actual_end_time DATETIME,
    status ENUM('PENDING', 'ACTIVE', 'COMPLETED', 'CANCELLED') NOT NULL DEFAULT 'PENDING',
    guest_count INT NOT NULL DEFAULT 1,
    notes TEXT,
    created_by BIGINT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (room_id) REFERENCES rooms(id) ON DELETE RESTRICT,
    FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE SET NULL,
    FOREIGN KEY (created_by) REFERENCES staff(id) ON DELETE SET NULL,
    INDEX idx_booking_status_room (status, room_id),
    INDEX idx_booking_room (room_id),
    INDEX idx_booking_customer (customer_id),
    INDEX idx_booking_start_time (start_time),
    INDEX idx_booking_status (status)
);

-- Menu categories table
CREATE TABLE menu_categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    sort_order INT NOT NULL DEFAULT 0,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    INDEX idx_category_active (is_active),
    INDEX idx_category_sort (sort_order)
);

-- Menu items table
CREATE TABLE menu_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    category_id BIGINT NOT NULL,
    name VARCHAR(150) NOT NULL,
    description TEXT,
    price DECIMAL(15, 2) NOT NULL,
    cost_price DECIMAL(15, 2) NOT NULL DEFAULT 0,
    stock_quantity INT NOT NULL DEFAULT 0,
    low_stock_threshold INT NOT NULL DEFAULT 10,
    unit VARCHAR(30) NOT NULL DEFAULT 'cái',
    is_available BOOLEAN NOT NULL DEFAULT TRUE,
    image_url VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (category_id) REFERENCES menu_categories(id) ON DELETE RESTRICT,
    INDEX idx_item_category (category_id),
    INDEX idx_item_available (is_available),
    INDEX idx_item_stock (stock_quantity)
);

-- Order sessions table
CREATE TABLE order_sessions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status ENUM('OPEN', 'CLOSED') NOT NULL DEFAULT 'OPEN',
    FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE RESTRICT,
    INDEX idx_order_session_booking (booking_id),
    INDEX idx_order_session_status (status)
);

-- Order items table
CREATE TABLE order_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_session_id BIGINT NOT NULL,
    menu_item_id BIGINT NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    unit_price DECIMAL(15, 2) NOT NULL,
    note VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (order_session_id) REFERENCES order_sessions(id) ON DELETE RESTRICT,
    FOREIGN KEY (menu_item_id) REFERENCES menu_items(id) ON DELETE RESTRICT,
    INDEX idx_order_item_session (order_session_id),
    INDEX idx_order_item_menu (menu_item_id)
);

-- Invoices table
CREATE TABLE invoices (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id BIGINT NOT NULL,
    customer_id BIGINT,
    room_charge DECIMAL(15, 2) NOT NULL DEFAULT 0,
    food_charge DECIMAL(15, 2) NOT NULL DEFAULT 0,
    discount_amount DECIMAL(15, 2) NOT NULL DEFAULT 0,
    tax_amount DECIMAL(15, 2) NOT NULL DEFAULT 0,
    total_amount DECIMAL(15, 2) NOT NULL DEFAULT 0,
    payment_method ENUM('CASH', 'TRANSFER', 'MOMO', 'VNPAY', 'ZALOPAY') DEFAULT 'CASH',
    payment_status ENUM('PENDING', 'PAID', 'REFUNDED') NOT NULL DEFAULT 'PENDING',
    voucher_code VARCHAR(50),
    loyalty_discount DECIMAL(15, 2) NOT NULL DEFAULT 0,
    paid_at DATETIME,
    notes TEXT,
    created_by BIGINT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE RESTRICT,
    FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE SET NULL,
    FOREIGN KEY (created_by) REFERENCES staff(id) ON DELETE SET NULL,
    INDEX idx_invoice_booking (booking_id),
    INDEX idx_invoice_payment_status (payment_status),
    INDEX idx_invoice_paid_at (paid_at),
    INDEX idx_invoice_customer (customer_id)
);

-- Equipment table
CREATE TABLE equipment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    room_id BIGINT,
    name VARCHAR(150) NOT NULL,
    type ENUM('MICROPHONE', 'SPEAKER', 'TV', 'LIGHTING', 'AC', 'OTHER') NOT NULL,
    serial_number VARCHAR(100),
    status ENUM('WORKING', 'NEEDS_REPAIR', 'RETIRED') NOT NULL DEFAULT 'WORKING',
    last_maintenance_date DATE,
    notes TEXT,
    FOREIGN KEY (room_id) REFERENCES rooms(id) ON DELETE SET NULL,
    INDEX idx_equipment_room (room_id),
    INDEX idx_equipment_status (status),
    INDEX idx_equipment_type (type)
);

-- Inventory transactions table
CREATE TABLE inventory_transactions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    menu_item_id BIGINT NOT NULL,
    type ENUM('IN', 'OUT', 'ADJUSTMENT') NOT NULL,
    quantity INT NOT NULL,
    note VARCHAR(500),
    created_by BIGINT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (menu_item_id) REFERENCES menu_items(id) ON DELETE RESTRICT,
    FOREIGN KEY (created_by) REFERENCES staff(id) ON DELETE SET NULL,
    INDEX idx_inventory_item (menu_item_id),
    INDEX idx_inventory_type (type),
    INDEX idx_inventory_created (created_at)
);

-- Vouchers table
CREATE TABLE vouchers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    discount_type ENUM('PERCENT', 'FIXED') NOT NULL,
    discount_value DECIMAL(15, 2) NOT NULL,
    min_order_amount DECIMAL(15, 2) NOT NULL DEFAULT 0,
    max_discount DECIMAL(15, 2),
    valid_from DATETIME NOT NULL,
    valid_to DATETIME NOT NULL,
    usage_limit INT,
    used_count INT NOT NULL DEFAULT 0,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    INDEX idx_voucher_code (code),
    INDEX idx_voucher_active (is_active),
    INDEX idx_voucher_validity (valid_from, valid_to)
);

-- Notifications table
CREATE TABLE notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    message TEXT NOT NULL,
    type ENUM('LOW_STOCK', 'OVERTIME', 'BOOKING', 'PAYMENT', 'SYSTEM') NOT NULL DEFAULT 'SYSTEM',
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    target_staff_id BIGINT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (target_staff_id) REFERENCES staff(id) ON DELETE SET NULL,
    INDEX idx_notification_staff (target_staff_id),
    INDEX idx_notification_read (is_read),
    INDEX idx_notification_created (created_at)
);
