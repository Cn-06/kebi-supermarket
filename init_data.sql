SET NAMES utf8mb4;

TRUNCATE TABLE users;
TRUNCATE TABLE categories;
TRUNCATE TABLE suppliers;
TRUNCATE TABLE warehouses;
TRUNCATE TABLE products;
TRUNCATE TABLE members;
TRUNCATE TABLE inventory;
TRUNCATE TABLE employees;

INSERT INTO users (username, password, real_name, email, phone, role, status) VALUES 
('admin', 'admin', '管理员', 'admin@kebi.com', '13800138000', 'ADMIN', 'ACTIVE');

INSERT INTO categories (name, parent_id, description, sort_order, status) VALUES 
('食品饮料', NULL, '各类食品和饮料', 1, 'ACTIVE'), 
('日用百货', NULL, '日常生活用品', 2, 'ACTIVE'), 
('服装鞋帽', NULL, '各类服装和鞋类', 3, 'ACTIVE'), 
('数码电子', NULL, '数码产品和电子产品', 4, 'ACTIVE'), 
('生鲜果蔬', 1, '新鲜水果和蔬菜', 1, 'ACTIVE'), 
('零食小吃', 1, '各类零食和小吃', 2, 'ACTIVE'), 
('酒水饮料', 1, '各类酒水和饮料', 3, 'ACTIVE'), 
('厨房用品', 2, '厨房用具和餐具', 1, 'ACTIVE'), 
('清洁用品', 2, '清洁卫生用品', 2, 'ACTIVE'), 
('床上用品', 2, '床上用品和家纺', 3, 'ACTIVE');

INSERT INTO suppliers (name, contact_name, phone, email, address, status) VALUES 
('鑫源食品有限公司', '张三', '13800138001', 'zhang@xinyuan.com', '北京市朝阳区建国路88号', 'ACTIVE'), 
('恒通日用品批发', '李四', '13800138002', 'li@hengtong.com', '上海市浦东新区陆家嘴', 'ACTIVE'), 
('时尚服饰有限公司', '王五', '13800138003', 'wang@fashion.com', '广州市天河区体育西路', 'ACTIVE'), 
('数码科技有限公司', '赵六', '13800138004', 'zhao@digital.com', '深圳市南山区科技园', 'ACTIVE'), 
('绿源生鲜配送', '孙七', '13800138005', 'sun@greenfood.com', '成都市武侯区天府大道', 'ACTIVE');

INSERT INTO warehouses (name, code, address, manager, phone, capacity, status) VALUES 
('北京仓库', 'WH-BJ-001', '北京市顺义区物流园', '刘经理', '13900139001', 5000, 'ACTIVE'), 
('上海仓库', 'WH-SH-001', '上海市松江区物流中心', '陈经理', '13900139002', 6000, 'ACTIVE'), 
('广州仓库', 'WH-GZ-001', '广州市白云区仓储基地', '周经理', '13900139003', 4500, 'ACTIVE');

INSERT INTO products (sku, name, category_id, supplier_id, unit, purchase_price, sale_price, description, status) VALUES 
('P0001', '可口可乐500ml', 7, 1, '瓶', 2.5, 3.5, '经典碳酸饮料', 'ACTIVE'), 
('P0002', '农夫山泉550ml', 7, 1, '瓶', 1.0, 2.0, '天然矿泉水', 'ACTIVE'), 
('P0003', '乐事薯片原味', 6, 1, '袋', 4.0, 6.5, '经典原味薯片', 'ACTIVE'), 
('P0004', '奥利奥饼干', 6, 1, '盒', 8.0, 12.0, '夹心饼干', 'ACTIVE'), 
('P0005', '蒙牛纯牛奶', 5, 1, '箱', 45.0, 58.0, '250ml*24盒', 'ACTIVE'), 
('P0006', '金龙鱼调和油', 8, 1, '桶', 48.0, 65.0, '5L装调和油', 'ACTIVE'), 
('P0007', '维达纸巾', 9, 2, '提', 35.0, 45.0, '3层*10包', 'ACTIVE'), 
('P0008', '蓝月亮洗衣液', 9, 2, '瓶', 28.0, 38.0, '2kg装', 'ACTIVE'), 
('P0009', '苹果iPhone 15', 4, 4, '部', 4500.0, 5999.0, '苹果手机', 'ACTIVE'), 
('P0010', '华为Mate 60', 4, 4, '部', 4800.0, 6499.0, '华为手机', 'ACTIVE');

INSERT INTO members (card_no, name, phone, email, birthday, points, level, status) VALUES 
('VIP0001', '会员A', '13800138001', 'vip1@kebi.com', '1990-01-15', 2580, 'GOLD', 'ACTIVE'), 
('VIP0002', '会员B', '13800138002', 'vip2@kebi.com', '1985-06-20', 5620, 'PLATINUM', 'ACTIVE'), 
('VIP0003', '会员C', '13800138003', 'vip3@kebi.com', '1995-12-10', 890, 'SILVER', 'ACTIVE'), 
('VIP0004', '会员D', '13800138004', 'vip4@kebi.com', '1988-03-25', 12500, 'DIAMOND', 'ACTIVE'), 
('VIP0005', '会员E', '13800138005', 'vip5@kebi.com', '1992-08-08', 320, 'BRONZE', 'ACTIVE');

INSERT INTO inventory (product_id, warehouse_id, quantity, min_stock, max_stock, unit) VALUES 
(1, 1, 200, 50, 500, '瓶'), 
(1, 2, 150, 50, 500, '瓶'), 
(2, 1, 300, 100, 600, '瓶'), 
(2, 2, 250, 100, 600, '瓶'), 
(3, 1, 100, 30, 200, '袋'), 
(4, 1, 80, 30, 200, '盒'), 
(5, 2, 50, 20, 100, '箱'), 
(6, 1, 40, 15, 80, '桶');

INSERT INTO employees (employee_no, name, phone, email, department, position, status) VALUES 
('EMP001', '李明', '13700137001', 'li@kebi.com', '财务部', '财务主管', 'ACTIVE'), 
('EMP002', '王芳', '13700137002', 'wang@kebi.com', '人事部', '人事专员', 'ACTIVE'), 
('EMP003', '张伟', '13700137003', 'zhang@kebi.com', '采购部', '采购经理', 'ACTIVE');
