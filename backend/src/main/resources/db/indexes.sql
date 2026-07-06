-- 数据库索引优化脚本
-- 执行此脚本可以显著提升查询性能

USE kebi_supermarket;

-- 商品表索引
CREATE INDEX idx_product_category ON products(category_id);
CREATE INDEX idx_product_supplier ON products(supplier_id);
CREATE INDEX idx_product_status ON products(status);
CREATE INDEX idx_product_name ON products(name);
CREATE INDEX idx_product_sku ON products(sku);

-- 销售订单表索引
CREATE INDEX idx_order_member ON sales_orders(member_id);
CREATE INDEX idx_order_status ON sales_orders(status);
CREATE INDEX idx_order_created ON sales_orders(created_at);
CREATE INDEX idx_order_no ON sales_orders(order_no);

-- 销售订单项表索引
CREATE INDEX idx_order_item_order ON sales_order_items(order_id);
CREATE INDEX idx_order_item_product ON sales_order_items(product_id);

-- 库存表索引
CREATE INDEX idx_inventory_product ON inventory(product_id);
CREATE INDEX idx_inventory_warehouse ON inventory(warehouse_id);
CREATE INDEX idx_inventory_product_warehouse ON inventory(product_id, warehouse_id);

-- 采购订单表索引
CREATE INDEX idx_purchase_supplier ON purchase_orders(supplier_id);
CREATE INDEX idx_purchase_status ON purchase_orders(status);
CREATE INDEX idx_purchase_created ON purchase_orders(created_at);

-- 会员表索引
CREATE INDEX idx_member_phone ON members(phone);
CREATE INDEX idx_member_card ON members(card_no);
CREATE INDEX idx_member_status ON members(status);

-- 用户表索引
CREATE INDEX idx_user_username ON users(username);
CREATE INDEX idx_user_status ON users(status);

-- 分类表索引
CREATE INDEX idx_category_parent ON categories(parent_id);
CREATE INDEX idx_category_status ON categories(status);

-- 供应商表索引
CREATE INDEX idx_supplier_status ON suppliers(status);

-- 仓库表索引
CREATE INDEX idx_warehouse_status ON warehouses(status);

-- 促销活动表索引
CREATE INDEX idx_promotion_status ON promotions(status);
CREATE INDEX idx_promotion_time ON promotions(start_time, end_time);

-- 员工表索引
CREATE INDEX idx_employee_department ON employees(department);
CREATE INDEX idx_employee_status ON employees(status);

-- 查看索引创建结果
SHOW INDEX FROM products;
SHOW INDEX FROM sales_orders;
SHOW INDEX FROM inventory;