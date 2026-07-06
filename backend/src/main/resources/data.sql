INSERT INTO users (username,password,real_name,email,phone,role,status) VALUES ('admin','$2a$10$N9qo8uLOickgx2ZMRZoMye.IjzqAKL9xL5jvMFVdNJHvGCgTq/VEq','管理员','admin@kebi.com','13900139000','ADMIN','ACTIVE');
INSERT INTO users (username,password,real_name,email,phone,role,status) VALUES ('testuser','$2a$10$N9qo8uLOickgx2ZMRZoMye.IjzqAKL9xL5jvMFVdNJHvGCgTq/VEq','测试用户','test@kebi.com','13600136001','EMPLOYEE','ACTIVE');
INSERT INTO users (username,password,real_name,email,phone,role,status) VALUES ('newnick','$2a$10$N9qo8uLOickgx2ZMRZoMye.IjzqAKL9xL5jvMFVdNJHvGCgTq/VEq','新用户','new@kebi.com','13700137001','EMPLOYEE','ACTIVE');
INSERT INTO users (username,password,real_name,email,phone,role,status) VALUES ('nihao','$2a$10$N9qo8uLOickgx2ZMRZoMye.IjzqAKL9xL5jvMFVdNJHvGCgTq/VEq','倪浩','3544243588@qq.com','123456','EMPLOYEE','ACTIVE');

INSERT INTO categories (name,parent_id,description,sort_order,status) VALUES
('食品饮料',NULL,'食品饮料类商品',1,'ACTIVE'),
('日用百货',NULL,'日用百货商品',2,'ACTIVE'),
('服装鞋帽',NULL,'服装鞋帽商品',3,'ACTIVE'),
('数码电子',NULL,'数码电子产品',4,'ACTIVE'),
('生鲜果蔬',1,'新鲜水果和蔬菜',1,'ACTIVE'),
('休闲零食',1,'休闲零食',2,'ACTIVE'),
('酒水饮料',1,'各类饮料',3,'ACTIVE'),
('厨房用品',2,'厨房用具',1,'ACTIVE'),
('清洁用品',2,'清洁用品',2,'ACTIVE'),
('床上用品',2,'床上用品',3,'ACTIVE');

INSERT INTO suppliers (name,contact_name,phone,email,address,status) VALUES
('Xinyuan Food Co.','Zhang San','13800138001','zhang@xinyuan.com','88 Jianguo Road, Chaoyang District, Beijing','ACTIVE'),
('Hengtong Daily Supplies','Li Si','13800138002','li@hengtong.com','Lujiazui, Pudong New Area, Shanghai','ACTIVE'),
('Fashion Clothing Co.','Wang Wu','13800138003','wang@fashion.com','Tiyu West Road, Tianhe District, Guangzhou','ACTIVE'),
('Digital Technology Co.','Zhao Liu','13800138004','zhao@digital.com','Science Park, Nanshan District, Shenzhen','ACTIVE'),
('Green Fresh Delivery','Sun Qi','13800138005','sun@greenfood.com','Tianfu Avenue, Wuhou District, Chengdu','ACTIVE');

INSERT INTO warehouses (name,address,capacity,status) VALUES
('Beijing Warehouse','Logistics Park, Shunyi District, Beijing',5000,'ACTIVE'),
('Shanghai Warehouse','Logistics Center, Songjiang District, Shanghai',6000,'ACTIVE'),
('Guangzhou Warehouse','Warehousing Base, Baiyun District, Guangzhou',4500,'ACTIVE');

INSERT INTO products (sku,name,category_id,supplier_id,unit,purchase_price,sale_price,description,status) VALUES
('P0001','Coca-Cola 500ml',7,1,'bottle',2.5,3.5,'Classic carbonated drink','ACTIVE'),
('P0002','Nongfu Spring 550ml',7,1,'bottle',1.0,2.0,'Natural mineral water','ACTIVE'),
('P0003','Lays Potato Chips',6,1,'bag',4.0,6.5,'Classic potato chips','ACTIVE'),
('P0004','Oreo Cookies',6,1,'box',8.0,12.0,'Sandwich cookies','ACTIVE'),
('P0005','Mengniu Milk',5,1,'case',45.0,58.0,'250ml*24 boxes','ACTIVE'),
('P0006','Arowana Oil',8,1,'bucket',48.0,65.0,'5L cooking oil','ACTIVE'),
('P0007','Vinda Tissue',9,2,'pack',35.0,45.0,'3-ply*10 packs','ACTIVE'),
('P0008','Bluemoon Laundry',9,2,'bottle',28.0,38.0,'2kg detergent','ACTIVE'),
('P0009','iPhone 15',4,4,'unit',4500.0,5999.0,'Apple smartphone','ACTIVE'),
('P0010','Huawei Mate 60',4,4,'unit',4800.0,6499.0,'Huawei smartphone','ACTIVE'),
('P0011','Nike Sneakers',3,3,'pair',350.0,599.0,'Sports shoes','ACTIVE'),
('P0012','Cotton Towel',10,2,'piece',8.0,15.0,'Cotton face towel','ACTIVE');

INSERT INTO members (card_no,name,phone,email,birthday,points,level,status) VALUES
('VIP0001','Member A','13800138001','vip1@kebi.com','1990-01-15',2580,'GOLD','ACTIVE'),
('VIP0002','Member B','13800138002','vip2@kebi.com','1985-06-20',5620,'GOLD','ACTIVE'),
('VIP0003','Member C','13800138003','vip3@kebi.com','1995-12-10',890,'SILVER','ACTIVE'),
('VIP0004','Member D','13800138004','vip4@kebi.com','1988-03-25',12500,'DIAMOND','ACTIVE'),
('VIP0005','Member E','13800138005','vip5@kebi.com','1992-08-08',320,'BRONZE','ACTIVE'),
('VIP0006','Test Member','13600136001','test@kebi.com','1990-05-20',1500,'SILVER','ACTIVE');

-- 消息通知表
CREATE TABLE IF NOT EXISTS notifications (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    type VARCHAR(50) NOT NULL COMMENT '通知类型：ORDER-订单通知, PROMOTION-促销通知, SYSTEM-系统通知, MEMBER-会员通知',
    title VARCHAR(200) NOT NULL,
    content TEXT,
    status VARCHAR(20) DEFAULT 'UNREAD' COMMENT '状态：UNREAD-未读, READ-已读',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    read_time TIMESTAMP NULL,
    INDEX idx_user_id (user_id),
    INDEX idx_status (status),
    INDEX idx_create_time (create_time)
);

-- 插入示例通知
INSERT INTO notifications (user_id, type, title, content, status, create_time) VALUES
(1, 'SYSTEM', '欢迎使用科比超市管理系统', '感谢您使用科比超市管理系统，祝您工作愉快！', 'UNREAD', NOW()),
(1, 'PROMOTION', '周末促销活动', '本周末所有饮料类商品8折优惠，欢迎选购！', 'UNREAD', DATE_SUB(NOW(), INTERVAL 1 DAY)),
(1, 'MEMBER', '会员积分提醒', '您的会员积分已达到1500分，可享受更多优惠！', 'READ', DATE_SUB(NOW(), INTERVAL 3 DAY)),
(2, 'SYSTEM', '欢迎回来', '尊敬的用户，欢迎您再次使用科比超市！', 'UNREAD', NOW()),
(2, 'ORDER', '订单已发货', '您的订单#ORD20240115已发货，预计2-3个工作日内送达', 'UNREAD', DATE_SUB(NOW(), INTERVAL 2 DAY)),
(3, 'PROMOTION', '新品上架', '华为Mate 60系列手机已上架，欢迎选购！', 'UNREAD', DATE_SUB(NOW(), INTERVAL 1 DAY));

INSERT INTO inventory (product_id,warehouse_id,quantity,min_stock,max_stock) VALUES
(1,1,200,50,500),(1,2,150,50,500),(2,1,300,100,600),(2,2,250,100,600),
(3,1,100,30,200),(4,1,80,30,200),(5,2,50,20,100),(6,1,40,15,80),
(7,2,60,20,100),(8,1,70,25,120),(9,3,20,5,50),(10,3,15,5,50);

INSERT INTO purchase_orders (order_no,supplier_id,warehouse_id,total_amount,status,remark) VALUES
('PO202401001',1,1,2500.00,'RECEIVED','Food purchase'),
('PO202401002',2,2,1800.00,'APPROVED','Daily supplies purchase'),
('PO202401003',4,3,15000.00,'PENDING','Digital products purchase');

INSERT INTO sales_orders (order_no,member_id,total_amount,discount_amount,pay_amount,pay_method,status,remark) VALUES
('SO202401001',1,299.00,29.90,269.10,'WECHAT','COMPLETED','Member order'),
('SO202401002',2,1299.00,129.90,1169.10,'ALIPAY','COMPLETED','Member order'),
('SO202401003',NULL,156.00,0.00,156.00,'CASH','COMPLETED','Regular customer order');

INSERT INTO employees (employee_no,user_id,name,department,position,status) VALUES
('EMP0001',1,'Admin','Management','General Manager','ACTIVE');