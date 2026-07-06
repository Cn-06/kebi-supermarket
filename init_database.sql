DROP DATABASE IF EXISTS kebi_supermarket;
CREATE DATABASE kebi_supermarket CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE kebi_supermarket;

CREATE TABLE IF NOT EXISTS users (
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

CREATE TABLE IF NOT EXISTS employees (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT,
    department VARCHAR(100),
    position VARCHAR(100),
    hire_date DATE,
    salary DECIMAL(10,2),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description TEXT,
    parent_id BIGINT NULL,
    sort_order INT DEFAULT 0,
    status ENUM('ACTIVE','INACTIVE') DEFAULT 'ACTIVE',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_category_parent FOREIGN KEY (parent_id) REFERENCES categories(id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS suppliers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    contact_name VARCHAR(100),
    phone VARCHAR(20),
    email VARCHAR(100),
    address VARCHAR(500),
    tax_id VARCHAR(50),
    status ENUM('ACTIVE','INACTIVE') DEFAULT 'ACTIVE',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    sku VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(200) NOT NULL,
    category_id BIGINT,
    supplier_id BIGINT,
    unit VARCHAR(20) DEFAULT '件',
    purchase_price DECIMAL(10,2),
    sale_price DECIMAL(10,2),
    description TEXT,
    image_url VARCHAR(500),
    status ENUM('ACTIVE','INACTIVE') DEFAULT 'ACTIVE',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE SET NULL,
    FOREIGN KEY (supplier_id) REFERENCES suppliers(id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS warehouses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    address VARCHAR(500),
    manager_id BIGINT,
    capacity INT DEFAULT 0,
    status ENUM('ACTIVE','INACTIVE') DEFAULT 'ACTIVE',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (manager_id) REFERENCES employees(id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS inventory (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    warehouse_id BIGINT NOT NULL,
    quantity INT DEFAULT 0,
    min_stock INT DEFAULT 10,
    max_stock INT DEFAULT 1000,
    last_updated DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE,
    FOREIGN KEY (warehouse_id) REFERENCES warehouses(id) ON DELETE CASCADE,
    UNIQUE KEY idx_product_warehouse (product_id, warehouse_id)
);

CREATE TABLE IF NOT EXISTS purchase_orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_no VARCHAR(50) NOT NULL UNIQUE,
    supplier_id BIGINT NOT NULL,
    warehouse_id BIGINT NOT NULL,
    total_amount DECIMAL(12,2) DEFAULT 0,
    status ENUM('PENDING','APPROVED','RECEIVED','CANCELLED') DEFAULT 'PENDING',
    remark TEXT,
    created_by BIGINT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (supplier_id) REFERENCES suppliers(id) ON DELETE CASCADE,
    FOREIGN KEY (warehouse_id) REFERENCES warehouses(id) ON DELETE CASCADE,
    FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS purchase_order_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    amount DECIMAL(12,2) NOT NULL,
    received_quantity INT DEFAULT 0,
    FOREIGN KEY (order_id) REFERENCES purchase_orders(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS members (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    card_no VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    phone VARCHAR(20) UNIQUE,
    email VARCHAR(100),
    birthday DATE,
    points INT DEFAULT 0,
    level ENUM('BRONZE','SILVER','GOLD','DIAMOND') DEFAULT 'BRONZE',
    status ENUM('ACTIVE','INACTIVE') DEFAULT 'ACTIVE',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS sales_orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_no VARCHAR(50) NOT NULL UNIQUE,
    member_id BIGINT,
    total_amount DECIMAL(12,2) DEFAULT 0,
    discount_amount DECIMAL(10,2) DEFAULT 0,
    pay_amount DECIMAL(12,2) DEFAULT 0,
    pay_method ENUM('CASH','CARD','WECHAT','ALIPAY') DEFAULT 'CASH',
    status ENUM('PENDING','PAID','COMPLETED','REFUNDED') DEFAULT 'PENDING',
    remark TEXT,
    created_by BIGINT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (member_id) REFERENCES members(id) ON DELETE SET NULL,
    FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS sales_order_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    amount DECIMAL(12,2) NOT NULL,
    discount DECIMAL(10,2) DEFAULT 0,
    FOREIGN KEY (order_id) REFERENCES sales_orders(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
);

INSERT INTO users (username,password,real_name,email,phone,role,status) VALUES ('admin','admin','管理员','admin@kebi.com','13900139000','ADMIN','ACTIVE');

INSERT INTO categories (name,parent_id,description,sort_order,status) VALUES
('食品饮料',NULL,'各类食品和饮料',1,'ACTIVE'),
('日用百货',NULL,'日常生活用品',2,'ACTIVE'),
('服装鞋帽',NULL,'各类服装和鞋类',3,'ACTIVE'),
('数码电子',NULL,'数码产品和电子产品',4,'ACTIVE'),
('生鲜果蔬',1,'新鲜水果和蔬菜',1,'ACTIVE'),
('零食小吃',1,'各类零食和小吃',2,'ACTIVE'),
('酒水饮料',1,'各类酒水和饮料',3,'ACTIVE'),
('厨房用品',2,'厨房用具和餐具',1,'ACTIVE'),
('清洁用品',2,'清洁卫生用品',2,'ACTIVE'),
('床上用品',2,'床上用品和家纺',3,'ACTIVE');

INSERT INTO suppliers (name,contact_name,phone,email,address,status) VALUES
('鑫源食品有限公司','张三','13800138001','zhang@xinyuan.com','北京市朝阳区建国路88号','ACTIVE'),
('恒通日用品批发','李四','13800138002','li@hengtong.com','上海市浦东新区陆家嘴','ACTIVE'),
('时尚服饰有限公司','王五','13800138003','wang@fashion.com','广州市天河区体育西路','ACTIVE'),
('数码科技有限公司','赵六','13800138004','zhao@digital.com','深圳市南山区科技园','ACTIVE'),
('绿源生鲜配送','孙七','13800138005','sun@greenfood.com','成都市武侯区天府大道','ACTIVE');

INSERT INTO warehouses (name,address,capacity,status) VALUES
('北京仓库','北京市顺义区物流园',5000,'ACTIVE'),
('上海仓库','上海市松江区物流中心',6000,'ACTIVE'),
('广州仓库','广州市白云区仓储基地',4500,'ACTIVE');

INSERT INTO products (sku,name,category_id,supplier_id,unit,purchase_price,sale_price,description,status) VALUES
('P0001','可口可乐500ml',7,1,'瓶',2.5,3.5,'经典碳酸饮料','ACTIVE'),
('P0002','农夫山泉550ml',7,1,'瓶',1.0,2.0,'天然矿泉水','ACTIVE'),
('P0003','乐事薯片原味',6,1,'袋',4.0,6.5,'经典原味薯片','ACTIVE'),
('P0004','奥利奥饼干',6,1,'盒',8.0,12.0,'夹心饼干','ACTIVE'),
('P0005','蒙牛纯牛奶',5,1,'箱',45.0,58.0,'250ml*24盒','ACTIVE'),
('P0006','金龙鱼调和油',8,1,'桶',48.0,65.0,'5L装调和油','ACTIVE'),
('P0007','维达纸巾',9,2,'提',35.0,45.0,'3层*10包','ACTIVE'),
('P0008','蓝月亮洗衣液',9,2,'瓶',28.0,38.0,'2kg装','ACTIVE'),
('P0009','苹果iPhone 15',4,4,'部',4500.0,5999.0,'苹果手机','ACTIVE'),
('P0010','华为Mate 60',4,4,'部',4800.0,6499.0,'华为手机','ACTIVE'),
('P0011','耐克运动鞋',3,3,'双',350.0,599.0,'休闲运动鞋','ACTIVE'),
('P0012','纯棉毛巾',10,2,'条',8.0,15.0,'纯棉洗脸毛巾','ACTIVE');

INSERT INTO members (card_no,name,phone,email,birthday,points,level,status) VALUES
('VIP0001','会员A','13800138001','vip1@kebi.com','1990-01-15',2580,'GOLD','ACTIVE'),
('VIP0002','会员B','13800138002','vip2@kebi.com','1985-06-20',5620,'GOLD','ACTIVE'),
('VIP0003','会员C','13800138003','vip3@kebi.com','1995-12-10',890,'SILVER','ACTIVE'),
('VIP0004','会员D','13800138004','vip4@kebi.com','1988-03-25',12500,'DIAMOND','ACTIVE'),
('VIP0005','会员E','13800138005','vip5@kebi.com','1992-08-08',320,'BRONZE','ACTIVE');

INSERT INTO inventory (product_id,warehouse_id,quantity,min_stock,max_stock) VALUES
(1,1,200,50,500),(1,2,150,50,500),(2,1,300,100,600),(2,2,250,100,600),
(3,1,100,30,200),(4,1,80,30,200),(5,2,50,20,100),(6,1,40,15,80),
(7,2,60,20,100),(8,1,70,25,120),(9,3,20,5,50),(10,3,15,5,50);

INSERT INTO purchase_orders (order_no,supplier_id,warehouse_id,total_amount,status,remark) VALUES
('PO202401001',1,1,2500.00,'RECEIVED','食品采购'),
('PO202401002',2,2,1800.00,'APPROVED','日用品采购'),
('PO202401003',4,3,15000.00,'PENDING','数码产品采购');

INSERT INTO sales_orders (order_no,member_id,total_amount,discount_amount,pay_amount,pay_method,status,remark) VALUES
('SO202401001',1,299.00,29.90,269.10,'WECHAT','COMPLETED','会员订单'),
('SO202401002',2,1299.00,129.90,1169.10,'ALIPAY','COMPLETED','会员订单'),
('SO202401003',NULL,156.00,0.00,156.00,'CASH','COMPLETED','普通顾客订单');

INSERT INTO employees (user_id,department,position,hire_date,salary) VALUES
(1,'管理部','总经理','2020-01-01',15000.00);

SELECT 'Database initialized successfully!' as result;