DROP DATABASE IF EXISTS kebi_supermarket;
CREATE DATABASE kebi_supermarket CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE kebi_supermarket;

CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    real_name VARCHAR(100),
    email VARCHAR(100),
    phone VARCHAR(20),
    role ENUM('ADMIN','MANAGER','EMPLOYEE') DEFAULT 'EMPLOYEE',
    status ENUM('ACTIVE','INACTIVE') DEFAULT 'ACTIVE',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    parent_id BIGINT,
    description TEXT,
    sort_order INT DEFAULT 0,
    status ENUM('ACTIVE','INACTIVE') DEFAULT 'ACTIVE',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (parent_id) REFERENCES categories(id) ON DELETE SET NULL
);

CREATE TABLE suppliers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    contact_name VARCHAR(100),
    phone VARCHAR(20),
    email VARCHAR(100),
    address TEXT,
    status ENUM('ACTIVE','INACTIVE') DEFAULT 'ACTIVE',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    sku VARCHAR(50) UNIQUE,
    name VARCHAR(200) NOT NULL,
    category_id BIGINT,
    supplier_id BIGINT,
    unit VARCHAR(20) DEFAULT 'piece',
    purchase_price DECIMAL(10,2) NOT NULL,
    sale_price DECIMAL(10,2) NOT NULL,
    description TEXT,
    image_url VARCHAR(500),
    status VARCHAR(20) DEFAULT 'ACTIVE',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE SET NULL,
    FOREIGN KEY (supplier_id) REFERENCES suppliers(id) ON DELETE SET NULL
);

CREATE TABLE warehouses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    address TEXT,
    manager_id BIGINT,
    capacity INT DEFAULT 1000,
    status ENUM('ACTIVE','INACTIVE') DEFAULT 'ACTIVE',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE inventory (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    warehouse_id BIGINT NOT NULL,
    quantity INT DEFAULT 0,
    min_stock INT DEFAULT 10,
    max_stock INT DEFAULT 100,
    last_updated DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE,
    FOREIGN KEY (warehouse_id) REFERENCES warehouses(id) ON DELETE CASCADE
);

CREATE TABLE promotions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    type ENUM('DISCOUNT','FULL_REDUCTION','GIFT','POINT_MULTIPLIER') DEFAULT 'DISCOUNT',
    discount_value DECIMAL(5,2),
    min_amount DECIMAL(10,2),
    gift_product_id BIGINT,
    gift_quantity INT DEFAULT 1,
    point_multiplier INT DEFAULT 1,
    start_time DATETIME NOT NULL,
    end_time DATETIME NOT NULL,
    status ENUM('ACTIVE','INACTIVE','EXPIRED') DEFAULT 'ACTIVE',
    remark TEXT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (gift_product_id) REFERENCES products(id) ON DELETE SET NULL
);

CREATE TABLE member_levels (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    min_points INT DEFAULT 0,
    discount_rate DECIMAL(5,2) DEFAULT 1.00,
    sort_order INT DEFAULT 0,
    status ENUM('ACTIVE','INACTIVE') DEFAULT 'ACTIVE',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE members (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    card_no VARCHAR(50) UNIQUE,
    name VARCHAR(100) NOT NULL,
    phone VARCHAR(20),
    email VARCHAR(100),
    level_id BIGINT DEFAULT 1,
    points INT DEFAULT 0,
    total_consume DECIMAL(12,2) DEFAULT 0,
    status ENUM('ACTIVE','INACTIVE') DEFAULT 'ACTIVE',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (level_id) REFERENCES member_levels(id) ON DELETE SET NULL
);

CREATE TABLE employees (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    employee_no VARCHAR(50) UNIQUE,
    user_id BIGINT,
    name VARCHAR(100),
    phone VARCHAR(20),
    email VARCHAR(100),
    position VARCHAR(100),
    department VARCHAR(100),
    status ENUM('ACTIVE','INACTIVE') DEFAULT 'ACTIVE',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
);

CREATE TABLE sales_orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_no VARCHAR(50) UNIQUE NOT NULL,
    member_id BIGINT,
    employee_id BIGINT,
    total_amount DECIMAL(12,2) NOT NULL,
    discount_amount DECIMAL(12,2) DEFAULT 0,
    actual_amount DECIMAL(12,2) NOT NULL,
    payment_method ENUM('CASH','CARD','ALIPAY','WECHAT') DEFAULT 'CASH',
    status ENUM('PENDING','PAID','COMPLETED','CANCELLED') DEFAULT 'PENDING',
    remark TEXT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (member_id) REFERENCES members(id) ON DELETE SET NULL,
    FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE SET NULL
);

CREATE TABLE sales_order_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    unit_price DECIMAL(10,2) NOT NULL,
    discount_rate DECIMAL(5,2) DEFAULT 1.00,
    FOREIGN KEY (order_id) REFERENCES sales_orders(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
);

CREATE TABLE purchase_orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_no VARCHAR(50) UNIQUE NOT NULL,
    supplier_id BIGINT NOT NULL,
    employee_id BIGINT,
    total_amount DECIMAL(12,2) NOT NULL,
    status ENUM('PENDING','PAID','RECEIVED','COMPLETED','CANCELLED') DEFAULT 'PENDING',
    remark TEXT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (supplier_id) REFERENCES suppliers(id) ON DELETE CASCADE,
    FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE SET NULL
);

CREATE TABLE purchase_order_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    unit_price DECIMAL(10,2) NOT NULL,
    received_quantity INT DEFAULT 0,
    FOREIGN KEY (order_id) REFERENCES purchase_orders(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
);

CREATE TABLE member_consume_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    member_id BIGINT NOT NULL,
    order_id BIGINT,
    amount DECIMAL(10,2) NOT NULL,
    points_earned INT DEFAULT 0,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (member_id) REFERENCES members(id) ON DELETE CASCADE,
    FOREIGN KEY (order_id) REFERENCES sales_orders(id) ON DELETE SET NULL
);

CREATE TABLE member_tags (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    color VARCHAR(20) DEFAULT '#1890ff',
    status ENUM('ACTIVE','INACTIVE') DEFAULT 'ACTIVE',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE promotion_products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    promotion_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    FOREIGN KEY (promotion_id) REFERENCES promotions(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE,
    UNIQUE KEY (promotion_id, product_id)
);

INSERT INTO users (username, password, real_name, email, phone, role, status) VALUES 
('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMye.IjzqAKL9xL5jvMFVdNJHvGCgTq/VEq', 'Admin', 'admin@kebi.com', '13900139000', 'ADMIN', 'ACTIVE'),
('manager', '$2a$10$N9qo8uLOickgx2ZMRZoMye.IjzqAKL9xL5jvMFVdNJHvGCgTq/VEq', 'Manager', 'manager@kebi.com', '13800138001', 'MANAGER', 'ACTIVE'),
('testuser', '$2a$10$N9qo8uLOickgx2ZMRZoMye.IjzqAKL9xL5jvMFVdNJHvGCgTq/VEq', 'Test', 'test@kebi.com', '13600136001', 'EMPLOYEE', 'ACTIVE');

INSERT INTO categories (name, parent_id, description, sort_order, status) VALUES 
('Food', NULL, 'Food and beverages', 1, 'ACTIVE'),
('Daily Supplies', NULL, 'Daily necessities', 2, 'ACTIVE'),
('Clothing', NULL, 'Clothing and shoes', 3, 'ACTIVE'),
('Electronics', NULL, 'Electronic products', 4, 'ACTIVE'),
('Snacks', 1, 'Snacks and candies', 1, 'ACTIVE'),
('Drinks', 1, 'Beverages', 2, 'ACTIVE');

INSERT INTO suppliers (name, contact_name, phone, email, address, status) VALUES 
('Supplier A', 'Zhang', '13800138001', 'zhang@supplier.com', 'Beijing', 'ACTIVE'),
('Supplier B', 'Li', '13800138002', 'li@supplier.com', 'Shanghai', 'ACTIVE');

INSERT INTO products (sku, name, category_id, supplier_id, unit, purchase_price, sale_price, description, image_url, status) VALUES 
('P001', 'Snack 1', 5, 1, 'bag', 5.00, 8.00, 'Delicious snack', '/images/snack1.jpg', 'ACTIVE'),
('P002', 'Drink 1', 6, 2, 'bottle', 3.00, 5.00, 'Refreshing drink', '/images/drink1.jpg', 'ACTIVE');

INSERT INTO warehouses (name, address, manager_id, capacity, status) VALUES 
('Beijing Warehouse', 'Beijing', NULL, 5000, 'ACTIVE'),
('Shanghai Warehouse', 'Shanghai', NULL, 6000, 'ACTIVE');

INSERT INTO inventory (product_id, warehouse_id, quantity, min_stock, max_stock, last_updated) VALUES 
(1, 1, 100, 10, 200, NOW()),
(1, 2, 150, 10, 200, NOW()),
(2, 1, 200, 20, 300, NOW()),
(2, 2, 180, 20, 300, NOW());

INSERT INTO member_levels (name, min_points, discount_rate, sort_order, status) VALUES 
('Normal', 0, 1.00, 1, 'ACTIVE'),
('Silver', 1000, 0.95, 2, 'ACTIVE'),
('Gold', 5000, 0.90, 3, 'ACTIVE'),
('VIP', 10000, 0.85, 4, 'ACTIVE');

INSERT INTO promotions (name, type, discount_value, min_amount, start_time, end_time, status, remark) VALUES 
('Summer Sale', 'DISCOUNT', 0.80, 100.00, '2026-05-01 00:00:00', '2026-06-30 23:59:59', 'ACTIVE', 'Summer promotion');

INSERT INTO members (card_no, name, phone, email, level_id, points, total_consume, status) VALUES 
('M001', 'Customer 1', '13900139001', 'customer1@test.com', 1, 0, 0, 'ACTIVE'),
('M002', 'Customer 2', '13900139002', 'customer2@test.com', 2, 1500, 5000, 'ACTIVE');

INSERT INTO employees (employee_no, user_id, name, phone, email, position, department, status) VALUES 
('E001', 1, 'Admin', '13900139000', 'admin@kebi.com', 'Admin', 'Management', 'ACTIVE'),
('E002', 2, 'Manager', '13800138001', 'manager@kebi.com', 'Manager', 'Management', 'ACTIVE');