/*
 Navicat Premium Data Transfer

 Source Server         : root
 Source Server Type    : MySQL
 Source Server Version : 80028
 Source Host           : localhost:3306
 Source Schema         : kebi_supermarket

 Target Server Type    : MySQL
 Target Server Version : 80028
 File Encoding         : 65001

 Date: 25/06/2026 09:52:12
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for categories
-- ----------------------------
DROP TABLE IF EXISTS `categories`;
CREATE TABLE `categories`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL,
  `parent_id` bigint NULL DEFAULT NULL,
  `sort_order` int NULL DEFAULT 0,
  `status` enum('ACTIVE','INACTIVE') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT 'ACTIVE',
  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `name`(`name`) USING BTREE,
  INDEX `fk_category_parent`(`parent_id`) USING BTREE,
  CONSTRAINT `fk_category_parent` FOREIGN KEY (`parent_id`) REFERENCES `categories` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of categories
-- ----------------------------
INSERT INTO `categories` VALUES (1, 'Food & Beverage', '食品饮料类', NULL, 1, 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');
INSERT INTO `categories` VALUES (2, 'Snacks', '休闲零食', NULL, 2, 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');
INSERT INTO `categories` VALUES (3, 'Fresh', '生鲜蔬果', NULL, 3, 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');
INSERT INTO `categories` VALUES (4, 'Household', '日用百货', NULL, 4, 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');
INSERT INTO `categories` VALUES (5, 'Personal Care', '个人护理', NULL, 5, 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');
INSERT INTO `categories` VALUES (6, 'Electronics', '电子产品', NULL, 6, 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');
INSERT INTO `categories` VALUES (7, 'Clothing', '服装鞋帽', NULL, 7, 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');
INSERT INTO `categories` VALUES (8, 'Toys', '玩具文具', NULL, 8, 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');

-- ----------------------------
-- Table structure for employees
-- ----------------------------
DROP TABLE IF EXISTS `employees`;
CREATE TABLE `employees`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `employee_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `user_id` bigint NULL DEFAULT NULL,
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `department` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `position` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `status` enum('ACTIVE','INACTIVE') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT 'ACTIVE',
  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `employee_no`(`employee_no`) USING BTREE,
  INDEX `user_id`(`user_id`) USING BTREE,
  CONSTRAINT `employees_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 10 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of employees
-- ----------------------------
INSERT INTO `employees` VALUES (1, 'EMP001', NULL, '张三', '13800138001', 'zhang@kebi.com', 'Management', 'General Manager', 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');
INSERT INTO `employees` VALUES (2, 'EMP002', NULL, '李四', '13800138002', 'li@kebi.com', 'Sales', 'Department Manager', 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');
INSERT INTO `employees` VALUES (3, 'EMP003', NULL, '王五', '13800138003', 'wang@kebi.com', 'Purchase', 'Purchaser', 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');
INSERT INTO `employees` VALUES (4, 'EMP004', NULL, '赵六', '13800138004', 'zhao@kebi.com', 'Warehouse', 'Warehouse Keeper', 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');
INSERT INTO `employees` VALUES (5, 'EMP005', NULL, '孙七', '13800138005', 'sun@kebi.com', 'Sales', 'Salesperson', 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');
INSERT INTO `employees` VALUES (6, 'EMP006', NULL, '周八', '13800138006', 'zhou@kebi.com', 'Finance', 'Accountant', 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');
INSERT INTO `employees` VALUES (7, 'EMP007', NULL, '吴九', '13800138016', 'wu@kebi.com', 'Sales', 'Salesperson', 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');
INSERT INTO `employees` VALUES (8, 'EMP008', NULL, '郑十', '13800138017', 'zheng@kebi.com', 'Warehouse', 'Warehouse Keeper', 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');
INSERT INTO `employees` VALUES (9, 'EMP009', NULL, '王十一', '13800138018', 'wang3@kebi.com', 'Purchase', 'Purchaser', 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');
INSERT INTO `employees` VALUES (10, 'EMP010', NULL, '刘十二', '13800138019', 'liu2@kebi.com', 'Management', 'Assistant Manager', 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');

-- ----------------------------
-- Table structure for inventory
-- ----------------------------
DROP TABLE IF EXISTS `inventory`;
CREATE TABLE `inventory`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `product_id` bigint NOT NULL,
  `warehouse_id` bigint NOT NULL,
  `quantity` int NULL DEFAULT 0,
  `min_stock` int NULL DEFAULT 10,
  `max_stock` int NULL DEFAULT 1000,
  `last_updated` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `idx_product_warehouse`(`product_id`, `warehouse_id`) USING BTREE,
  INDEX `warehouse_id`(`warehouse_id`) USING BTREE,
  CONSTRAINT `inventory_ibfk_1` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `inventory_ibfk_2` FOREIGN KEY (`warehouse_id`) REFERENCES `warehouses` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 56 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of inventory
-- ----------------------------
INSERT INTO `inventory` VALUES (1, 1, 1, 147, 10, 500, '2026-05-22 22:51:06');
INSERT INTO `inventory` VALUES (2, 1, 2, 232, 10, 500, '2026-05-21 13:33:27');
INSERT INTO `inventory` VALUES (3, 1, 3, 220, 10, 500, '2026-05-21 13:33:27');
INSERT INTO `inventory` VALUES (4, 1, 4, 122, 10, 500, '2026-05-21 13:33:27');
INSERT INTO `inventory` VALUES (5, 2, 1, 237, 10, 500, '2026-05-22 22:51:06');
INSERT INTO `inventory` VALUES (6, 2, 2, 335, 10, 500, '2026-05-21 13:33:27');
INSERT INTO `inventory` VALUES (7, 2, 3, 231, 10, 500, '2026-05-21 13:33:27');
INSERT INTO `inventory` VALUES (8, 2, 4, 250, 10, 500, '2026-05-21 13:33:27');
INSERT INTO `inventory` VALUES (9, 3, 1, 343, 10, 500, '2026-05-21 13:33:27');
INSERT INTO `inventory` VALUES (10, 3, 2, 87, 10, 500, '2026-05-21 13:33:27');
INSERT INTO `inventory` VALUES (11, 3, 3, 239, 10, 500, '2026-05-21 13:33:27');
INSERT INTO `inventory` VALUES (12, 3, 4, 161, 10, 500, '2026-05-21 13:33:27');
INSERT INTO `inventory` VALUES (13, 4, 1, 169, 10, 500, '2026-05-21 13:33:27');
INSERT INTO `inventory` VALUES (14, 4, 2, 309, 10, 500, '2026-05-21 13:33:27');
INSERT INTO `inventory` VALUES (15, 4, 3, 177, 10, 500, '2026-05-21 13:33:27');
INSERT INTO `inventory` VALUES (16, 4, 4, 98, 10, 500, '2026-05-21 13:33:27');
INSERT INTO `inventory` VALUES (17, 5, 1, 134, 10, 500, '2026-05-21 13:33:27');
INSERT INTO `inventory` VALUES (18, 5, 2, 112, 10, 500, '2026-05-21 13:33:27');
INSERT INTO `inventory` VALUES (19, 5, 3, 216, 10, 500, '2026-05-21 13:33:27');
INSERT INTO `inventory` VALUES (20, 5, 4, 178, 10, 500, '2026-05-21 13:33:27');
INSERT INTO `inventory` VALUES (21, 6, 1, 130, 10, 500, '2026-05-21 13:33:27');
INSERT INTO `inventory` VALUES (22, 6, 2, 120, 10, 500, '2026-05-21 13:33:27');
INSERT INTO `inventory` VALUES (23, 6, 3, 247, 10, 500, '2026-05-21 13:33:27');
INSERT INTO `inventory` VALUES (24, 6, 4, 145, 10, 500, '2026-05-21 13:33:27');
INSERT INTO `inventory` VALUES (25, 7, 1, 332, 10, 500, '2026-05-21 13:33:27');
INSERT INTO `inventory` VALUES (26, 7, 2, 167, 10, 500, '2026-05-21 13:33:27');
INSERT INTO `inventory` VALUES (27, 7, 3, 305, 10, 500, '2026-05-21 13:33:27');
INSERT INTO `inventory` VALUES (28, 7, 4, 183, 10, 500, '2026-05-21 13:33:27');
INSERT INTO `inventory` VALUES (29, 8, 1, 58, 10, 500, '2026-05-21 13:33:27');
INSERT INTO `inventory` VALUES (30, 8, 2, 162, 10, 500, '2026-05-21 13:33:27');
INSERT INTO `inventory` VALUES (31, 8, 3, 122, 10, 500, '2026-05-21 13:33:27');
INSERT INTO `inventory` VALUES (32, 8, 4, 342, 10, 500, '2026-05-21 13:33:27');
INSERT INTO `inventory` VALUES (33, 9, 1, 270, 10, 500, '2026-05-21 13:33:27');
INSERT INTO `inventory` VALUES (34, 9, 2, 140, 10, 500, '2026-05-21 13:33:27');
INSERT INTO `inventory` VALUES (35, 9, 3, 199, 10, 500, '2026-05-21 13:33:27');
INSERT INTO `inventory` VALUES (36, 9, 4, 256, 10, 500, '2026-05-21 13:33:27');
INSERT INTO `inventory` VALUES (37, 10, 1, 199, 10, 500, '2026-05-21 13:33:27');
INSERT INTO `inventory` VALUES (38, 10, 2, 242, 10, 500, '2026-05-21 13:33:27');
INSERT INTO `inventory` VALUES (39, 10, 3, 71, 10, 500, '2026-05-21 13:33:27');
INSERT INTO `inventory` VALUES (40, 10, 4, 259, 10, 500, '2026-05-21 13:33:27');
INSERT INTO `inventory` VALUES (41, 11, 1, 330, 10, 500, '2026-05-21 13:33:27');
INSERT INTO `inventory` VALUES (42, 11, 2, 128, 10, 500, '2026-05-21 13:33:27');
INSERT INTO `inventory` VALUES (43, 11, 3, 103, 10, 500, '2026-05-21 13:33:27');
INSERT INTO `inventory` VALUES (44, 11, 4, 135, 10, 500, '2026-05-21 13:33:27');
INSERT INTO `inventory` VALUES (45, 12, 1, 348, 10, 500, '2026-05-21 13:33:27');
INSERT INTO `inventory` VALUES (46, 12, 2, 281, 10, 500, '2026-05-21 13:33:27');
INSERT INTO `inventory` VALUES (47, 12, 3, 331, 10, 500, '2026-05-21 13:33:27');
INSERT INTO `inventory` VALUES (48, 12, 4, 211, 10, 500, '2026-05-21 13:33:27');
INSERT INTO `inventory` VALUES (49, 13, 1, 327, 10, 500, '2026-05-21 22:12:39');
INSERT INTO `inventory` VALUES (50, 13, 2, 343, 10, 500, '2026-05-21 22:12:39');
INSERT INTO `inventory` VALUES (51, 13, 3, 331, 10, 500, '2026-05-21 22:12:39');
INSERT INTO `inventory` VALUES (52, 13, 4, 325, 10, 500, '2026-05-21 22:12:39');
INSERT INTO `inventory` VALUES (53, 14, 1, 137, 10, 500, '2026-05-22 01:51:07');
INSERT INTO `inventory` VALUES (54, 14, 2, 290, 10, 500, '2026-05-22 01:51:07');
INSERT INTO `inventory` VALUES (55, 14, 3, 207, 10, 500, '2026-05-22 01:51:07');
INSERT INTO `inventory` VALUES (56, 14, 4, 61, 10, 500, '2026-05-22 01:51:07');

-- ----------------------------
-- Table structure for member_consume_records
-- ----------------------------
DROP TABLE IF EXISTS `member_consume_records`;
CREATE TABLE `member_consume_records`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `member_id` bigint NOT NULL,
  `member_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `order_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `amount` decimal(12, 2) NOT NULL,
  `points_earned` int NULL DEFAULT 0,
  `points_used` int NULL DEFAULT 0,
  `actual_pay` decimal(12, 2) NOT NULL,
  `payment_method` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `goods_category` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `tags` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `consume_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `member_id`(`member_id`) USING BTREE,
  CONSTRAINT `member_consume_records_ibfk_1` FOREIGN KEY (`member_id`) REFERENCES `members` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of member_consume_records
-- ----------------------------

-- ----------------------------
-- Table structure for member_levels
-- ----------------------------
DROP TABLE IF EXISTS `member_levels`;
CREATE TABLE `member_levels`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `min_points` int NULL DEFAULT 0,
  `max_points` int NULL DEFAULT NULL,
  `discount` decimal(4, 2) NULL DEFAULT 1.00,
  `gift_points` int NULL DEFAULT 0,
  `privileges` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL,
  `sort_order` int NULL DEFAULT 0,
  `status` enum('ACTIVE','INACTIVE') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT 'ACTIVE',
  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `code`(`code`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of member_levels
-- ----------------------------
INSERT INTO `member_levels` VALUES (1, '青铜会员', 'BRONZE', 0, NULL, NULL, NULL, NULL, NULL, 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');
INSERT INTO `member_levels` VALUES (2, '白银会员', 'SILVER', 1000, NULL, NULL, NULL, NULL, NULL, 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');
INSERT INTO `member_levels` VALUES (3, '黄金会员', 'GOLD', 5000, NULL, NULL, NULL, NULL, NULL, 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');
INSERT INTO `member_levels` VALUES (4, '钻石会员', 'DIAMOND', 20000, NULL, NULL, NULL, NULL, NULL, 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');

-- ----------------------------
-- Table structure for member_tags
-- ----------------------------
DROP TABLE IF EXISTS `member_tags`;
CREATE TABLE `member_tags`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `color` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '#1890ff',
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `member_count` int NULL DEFAULT 0,
  `status` enum('ACTIVE','INACTIVE') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT 'ACTIVE',
  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `name`(`name`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of member_tags
-- ----------------------------
INSERT INTO `member_tags` VALUES (1, 'VIP客户', '#1890ff', NULL, 0, 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');
INSERT INTO `member_tags` VALUES (2, '新客户', '#1890ff', NULL, 0, 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');
INSERT INTO `member_tags` VALUES (3, '高消费', '#1890ff', NULL, 0, 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');
INSERT INTO `member_tags` VALUES (4, '沉睡客户', '#1890ff', NULL, 0, 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');

-- ----------------------------
-- Table structure for members
-- ----------------------------
DROP TABLE IF EXISTS `members`;
CREATE TABLE `members`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `card_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `birthday` date NULL DEFAULT NULL,
  `points` int NULL DEFAULT 0,
  `level` enum('BRONZE','SILVER','GOLD','DIAMOND') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT 'BRONZE',
  `status` enum('ACTIVE','INACTIVE') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT 'ACTIVE',
  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `card_no`(`card_no`) USING BTREE,
  UNIQUE INDEX `phone`(`phone`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 18 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of members
-- ----------------------------
INSERT INTO `members` VALUES (1, 'M20240001', '刘小明', '13900139001', 'liu@example.com', '1990-01-15', 5000, 'GOLD', 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');
INSERT INTO `members` VALUES (2, 'M20240002', '陈小红', '13900139002', 'chen@example.com', '1985-05-20', 2500, 'SILVER', 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');
INSERT INTO `members` VALUES (3, 'M20240003', '王小强', '13900139003', 'wang2@example.com', '1992-08-10', 12000, 'DIAMOND', 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');
INSERT INTO `members` VALUES (4, 'M20240004', '赵丽丽', '13900139004', 'zhao2@example.com', '1988-11-25', 800, 'BRONZE', 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');
INSERT INTO `members` VALUES (5, 'M20240005', '孙伟伟', '13900139005', 'sun2@example.com', '1995-03-08', 3500, 'SILVER', 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');
INSERT INTO `members` VALUES (6, 'M20240006', '周杰杰', '13900139006', 'zhou2@example.com', '1987-06-18', 15000, 'DIAMOND', 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');
INSERT INTO `members` VALUES (7, 'M20240007', '吴芳芳', '13900139007', 'wu2@example.com', '1993-09-22', 2000, 'SILVER', 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');
INSERT INTO `members` VALUES (8, 'M20240008', '郑明明', '13900139008', 'zheng2@example.com', '1991-12-05', 600, 'BRONZE', 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');
INSERT INTO `members` VALUES (9, 'M20240009', '王芳芳', '13900139009', 'wang4@example.com', '1989-04-18', 7500, 'GOLD', 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');
INSERT INTO `members` VALUES (10, 'M20240010', '刘强强', '13900139010', 'liu3@example.com', '1996-07-30', 1800, 'SILVER', 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');
INSERT INTO `members` VALUES (11, 'M20240011', '陈美玲', '13900139011', 'chen3@example.com', '1986-09-12', 25000, 'DIAMOND', 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');
INSERT INTO `members` VALUES (12, 'M20240012', '赵小龙', '13900139012', 'zhao3@example.com', '1994-02-22', 900, 'BRONZE', 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');
INSERT INTO `members` VALUES (13, 'M20240013', '孙丽华', '13900139013', 'sun3@example.com', '1990-11-08', 4200, 'SILVER', 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');
INSERT INTO `members` VALUES (14, 'M20240014', '周大海', '13900139014', 'zhou3@example.com', '1987-06-15', 18000, 'DIAMOND', 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');
INSERT INTO `members` VALUES (15, 'M20240015', '吴小雪', '13900139015', 'wu3@example.com', '1993-03-28', 6000, 'GOLD', 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');
INSERT INTO `members` VALUES (16, 'KB56883837748', '11', '11', '11', '2026-05-20', 0, 'BRONZE', 'ACTIVE', '2026-05-21 17:48:11', '2026-05-21 17:48:11');
INSERT INTO `members` VALUES (17, 'VIP000006', 'Test Member', '13600136001', 'test@kebi.com', '1990-05-20', 0, 'BRONZE', 'ACTIVE', '2026-05-22 01:54:16', '2026-05-22 01:54:16');
INSERT INTO `members` VALUES (18, 'KB87028764295', '11', '13355655656', NULL, NULL, 0, 'BRONZE', 'ACTIVE', '2026-05-22 02:11:08', '2026-05-22 02:11:08');

-- ----------------------------
-- Table structure for products
-- ----------------------------
DROP TABLE IF EXISTS `products`;
CREATE TABLE `products`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `sku` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `category_id` bigint NULL DEFAULT NULL,
  `supplier_id` bigint NULL DEFAULT NULL,
  `unit` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT 'unit',
  `purchase_price` decimal(10, 2) NULL DEFAULT NULL,
  `sale_price` decimal(10, 2) NULL DEFAULT NULL,
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL,
  `image_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `status` enum('ACTIVE','INACTIVE') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT 'ACTIVE',
  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `sku`(`sku`) USING BTREE,
  INDEX `category_id`(`category_id`) USING BTREE,
  INDEX `supplier_id`(`supplier_id`) USING BTREE,
  CONSTRAINT `products_ibfk_1` FOREIGN KEY (`category_id`) REFERENCES `categories` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT,
  CONSTRAINT `products_ibfk_2` FOREIGN KEY (`supplier_id`) REFERENCES `suppliers` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 14 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of products
-- ----------------------------
INSERT INTO `products` VALUES (1, 'P0013', '康师傅方便面 5连包', 2, 1, '组', 12.00, 16.80, '红烧牛肉面口味', '/api/products/image/noodles.jpg', 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');
INSERT INTO `products` VALUES (2, 'P0014', '旺仔牛奶 245ml', 1, 1, '罐', 3.50, 4.50, '儿童牛奶饮品', '/api/products/image/wangzai.jpg', 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');
INSERT INTO `products` VALUES (3, 'P0015', '维达纸巾 3层*10包', 5, 4, '提', 25.00, 35.90, '面巾纸家庭装', '/api/products/image/tissue.jpg', 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');
INSERT INTO `products` VALUES (4, 'P0016', '蓝月亮洗衣液 2kg', 5, 4, '瓶', 35.00, 45.90, '深层洁净洗衣液', '/api/products/image/laundry.jpg', 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');
INSERT INTO `products` VALUES (5, 'P0017', '美的电饭煲', 6, 2, '台', 150.00, 199.00, '3L容量智能电饭煲', '/api/products/image/rice-cooker.jpg', 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');
INSERT INTO `products` VALUES (6, 'P0018', '海尔冰箱 200L', 6, 2, '台', 1200.00, 1599.00, '双门家用冰箱', '/api/products/image/refrigerator.jpg', 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');
INSERT INTO `products` VALUES (7, 'P0019', '华为蓝牙耳机', 6, 2, '副', 180.00, 299.00, '无线蓝牙耳机', '/api/products/image/earphone.jpg', 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');
INSERT INTO `products` VALUES (8, 'P0020', '安踏运动服套装', 7, 3, '套', 180.00, 299.00, '男女运动套装', '/api/products/image/sports.jpg', 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');
INSERT INTO `products` VALUES (9, 'P0021', '青岛啤酒 500ml', 1, 1, '瓶', 3.50, 5.00, '经典啤酒', '/api/products/image/beer.jpg', 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');
INSERT INTO `products` VALUES (10, 'P0022', '旺旺雪饼', 2, 1, '包', 8.00, 12.00, '米制零食', '/api/products/image/cookies.jpg', 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');
INSERT INTO `products` VALUES (11, 'P0023', '大宝SOD蜜', 5, 4, '瓶', 8.00, 12.00, '滋润保湿霜', '/api/products/image/cream.jpg', 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');
INSERT INTO `products` VALUES (12, 'P0024', '飞利浦剃须刀', 5, 4, '个', 150.00, 219.00, '电动剃须刀', '/api/products/image/shaver.jpg', 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');
INSERT INTO `products` VALUES (13, 'p0026', 'ipone215', 6, 4, '件', 4000.00, 5500.00, '', '/api/products/image/7918d79f-7548-432f-b413-139ba06d50df.png', 'ACTIVE', '2026-05-21 16:57:44', '2026-05-21 16:57:44');
INSERT INTO `products` VALUES (14, 'a001', '汉堡', 1, 1, '件', 10.00, 15.00, '', '/api/products/image/dfc66686-624c-4ce6-a013-3ed826461fc9.jpg', 'ACTIVE', '2026-05-22 01:44:07', '2026-05-22 01:44:07');

-- ----------------------------
-- Table structure for promotion_products
-- ----------------------------
DROP TABLE IF EXISTS `promotion_products`;
CREATE TABLE `promotion_products`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `promotion_id` bigint NOT NULL,
  `product_id` bigint NOT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `idx_promotion_product`(`promotion_id`, `product_id`) USING BTREE,
  INDEX `product_id`(`product_id`) USING BTREE,
  CONSTRAINT `promotion_products_ibfk_1` FOREIGN KEY (`promotion_id`) REFERENCES `promotions` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `promotion_products_ibfk_2` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of promotion_products
-- ----------------------------

-- ----------------------------
-- Table structure for promotions
-- ----------------------------
DROP TABLE IF EXISTS `promotions`;
CREATE TABLE `promotions`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `type` enum('DISCOUNT','FULL_REDUCTION','GIFT','POINT_MULTIPLIER') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT 'DISCOUNT',
  `discount_value` decimal(10, 2) NULL DEFAULT NULL,
  `min_amount` decimal(10, 2) NULL DEFAULT 0.00,
  `gift_product_id` bigint NULL DEFAULT NULL,
  `gift_quantity` int NULL DEFAULT 1,
  `point_multiplier` int NULL DEFAULT 1,
  `start_time` datetime NOT NULL,
  `end_time` datetime NOT NULL,
  `status` enum('ACTIVE','INACTIVE','EXPIRED') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT 'ACTIVE',
  `remark` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL,
  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `gift_product_id`(`gift_product_id`) USING BTREE,
  CONSTRAINT `promotions_ibfk_1` FOREIGN KEY (`gift_product_id`) REFERENCES `products` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 10 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of promotions
-- ----------------------------
INSERT INTO `promotions` VALUES (1, 'Summer Sale 2024', 'DISCOUNT', 0.80, 100.00, NULL, NULL, NULL, '2026-05-20 13:33:28', '2026-06-20 13:33:28', 'ACTIVE', 'Summer promotion', '2026-05-21 13:33:28', '2026-05-21 13:33:28');
INSERT INTO `promotions` VALUES (2, 'Member Exclusive', 'FULL_REDUCTION', 50.00, 300.00, NULL, NULL, NULL, '2026-05-21 13:33:28', '2026-06-05 13:33:28', 'ACTIVE', 'Member special offer', '2026-05-21 13:33:28', '2026-05-21 13:33:28');
INSERT INTO `promotions` VALUES (3, 'Double Points', 'POINT_MULTIPLIER', NULL, 100.00, NULL, NULL, 2, '2026-05-18 13:33:28', '2026-05-31 13:33:28', 'ACTIVE', 'Double points promotion', '2026-05-21 13:33:28', '2026-05-21 13:33:28');
INSERT INTO `promotions` VALUES (4, '国庆特惠', 'DISCOUNT', 0.75, 200.00, NULL, NULL, NULL, '2024-10-01 00:00:00', '2024-10-07 23:59:00', 'INACTIVE', '国庆节全场75折优惠', '2026-05-21 13:33:28', '2026-06-17 12:12:30');
INSERT INTO `promotions` VALUES (5, '满减大促', 'FULL_REDUCTION', 100.00, 500.00, NULL, NULL, NULL, '2026-05-19 13:33:28', '2026-05-29 13:33:28', 'ACTIVE', '满500减100', '2026-05-21 13:33:28', '2026-05-21 13:33:28');
INSERT INTO `promotions` VALUES (6, '新会员专享', 'FULL_REDUCTION', 30.00, 100.00, NULL, NULL, NULL, '2026-05-21 13:33:28', '2026-06-20 13:33:28', 'ACTIVE', '新注册会员首单立减30元', '2026-05-21 13:33:28', '2026-05-21 13:33:28');
INSERT INTO `promotions` VALUES (7, '周末特价', 'DISCOUNT', 0.90, 50.00, NULL, NULL, NULL, '2026-06-21 00:00:00', '2026-06-22 23:59:00', 'INACTIVE', '周末全场9折', '2026-05-21 13:33:28', '2026-06-17 12:12:30');
INSERT INTO `promotions` VALUES (8, '会员日双倍积分', 'POINT_MULTIPLIER', NULL, 50.00, NULL, NULL, 3, '2026-07-08 00:00:00', '2026-07-08 23:59:00', 'INACTIVE', '每月8号会员日三倍积分', '2026-05-21 13:33:28', '2026-06-17 12:12:30');
INSERT INTO `promotions` VALUES (9, '年末清仓', 'DISCOUNT', 0.60, 300.00, NULL, NULL, NULL, '2024-12-20 00:00:00', '2024-12-31 23:59:00', 'INACTIVE', '年末清仓大甩卖，全场6折起', '2026-05-21 13:33:28', '2026-06-17 12:12:30');
INSERT INTO `promotions` VALUES (10, '开学季特惠', 'DISCOUNT', 0.85, 100.00, NULL, NULL, NULL, '2026-04-21 13:33:28', '2026-05-20 13:33:28', 'EXPIRED', '开学季文具85折', '2026-05-21 13:33:28', '2026-05-21 13:33:28');

-- ----------------------------
-- Table structure for purchase_order_items
-- ----------------------------
DROP TABLE IF EXISTS `purchase_order_items`;
CREATE TABLE `purchase_order_items`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `order_id` bigint NOT NULL,
  `product_id` bigint NOT NULL,
  `quantity` int NOT NULL,
  `unit_price` decimal(10, 2) NOT NULL,
  `amount` decimal(12, 2) NOT NULL,
  `received_quantity` int NULL DEFAULT 0,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `order_id`(`order_id`) USING BTREE,
  INDEX `product_id`(`product_id`) USING BTREE,
  CONSTRAINT `purchase_order_items_ibfk_1` FOREIGN KEY (`order_id`) REFERENCES `purchase_orders` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `purchase_order_items_ibfk_2` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of purchase_order_items
-- ----------------------------

-- ----------------------------
-- Table structure for purchase_orders
-- ----------------------------
DROP TABLE IF EXISTS `purchase_orders`;
CREATE TABLE `purchase_orders`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `order_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `supplier_id` bigint NOT NULL,
  `warehouse_id` bigint NOT NULL,
  `total_amount` decimal(12, 2) NULL DEFAULT 0.00,
  `status` enum('PENDING','APPROVED','RECEIVED','CANCELLED') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT 'PENDING',
  `remark` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL,
  `created_by` bigint NULL DEFAULT NULL,
  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `order_no`(`order_no`) USING BTREE,
  INDEX `supplier_id`(`supplier_id`) USING BTREE,
  INDEX `warehouse_id`(`warehouse_id`) USING BTREE,
  INDEX `created_by`(`created_by`) USING BTREE,
  CONSTRAINT `purchase_orders_ibfk_1` FOREIGN KEY (`supplier_id`) REFERENCES `suppliers` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `purchase_orders_ibfk_2` FOREIGN KEY (`warehouse_id`) REFERENCES `warehouses` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `purchase_orders_ibfk_3` FOREIGN KEY (`created_by`) REFERENCES `users` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of purchase_orders
-- ----------------------------

-- ----------------------------
-- Table structure for sales_order_items
-- ----------------------------
DROP TABLE IF EXISTS `sales_order_items`;
CREATE TABLE `sales_order_items`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `order_id` bigint NOT NULL,
  `product_id` bigint NOT NULL,
  `quantity` int NOT NULL,
  `unit_price` decimal(10, 2) NOT NULL,
  `amount` decimal(12, 2) NOT NULL,
  `discount` decimal(10, 2) NULL DEFAULT 0.00,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `order_id`(`order_id`) USING BTREE,
  INDEX `product_id`(`product_id`) USING BTREE,
  CONSTRAINT `sales_order_items_ibfk_1` FOREIGN KEY (`order_id`) REFERENCES `sales_orders` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `sales_order_items_ibfk_2` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sales_order_items
-- ----------------------------
INSERT INTO `sales_order_items` VALUES (1, 1, 1, 1, 10.75, 10.75, NULL);
INSERT INTO `sales_order_items` VALUES (2, 1, 2, 1, 2.88, 2.88, NULL);

-- ----------------------------
-- Table structure for sales_orders
-- ----------------------------
DROP TABLE IF EXISTS `sales_orders`;
CREATE TABLE `sales_orders`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `order_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `member_id` bigint NULL DEFAULT NULL,
  `total_amount` decimal(12, 2) NULL DEFAULT 0.00,
  `discount_amount` decimal(10, 2) NULL DEFAULT 0.00,
  `pay_amount` decimal(12, 2) NULL DEFAULT 0.00,
  `pay_method` enum('CASH','CARD','WECHAT','ALIPAY') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT 'CASH',
  `status` enum('PENDING','PAID','COMPLETED','REFUNDED') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT 'PENDING',
  `remark` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL,
  `created_by` bigint NULL DEFAULT NULL,
  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `order_no`(`order_no`) USING BTREE,
  INDEX `member_id`(`member_id`) USING BTREE,
  INDEX `created_by`(`created_by`) USING BTREE,
  CONSTRAINT `sales_orders_ibfk_1` FOREIGN KEY (`member_id`) REFERENCES `members` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT,
  CONSTRAINT `sales_orders_ibfk_2` FOREIGN KEY (`created_by`) REFERENCES `users` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sales_orders
-- ----------------------------
INSERT INTO `sales_orders` VALUES (1, 'SO20260522225106', 3, 13.63, 7.67, 13.63, 'ALIPAY', 'PENDING', NULL, NULL, '2026-05-22 22:51:06', '2026-05-22 22:51:06');

-- ----------------------------
-- Table structure for suppliers
-- ----------------------------
DROP TABLE IF EXISTS `suppliers`;
CREATE TABLE `suppliers`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `contact_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `address` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `tax_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `status` enum('ACTIVE','INACTIVE') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT 'ACTIVE',
  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of suppliers
-- ----------------------------
INSERT INTO `suppliers` VALUES (1, 'Xinyuan Food Co.', 'Zhang San', '13800138001', 'zhang@xinyuan.com', '88 Jianguo Road, Chaoyang District, Beijing', 'CN1100000000001', 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');
INSERT INTO `suppliers` VALUES (2, 'Hengtong Electronics', 'Li Si', '13800138002', 'li@hengtong.com', 'Lujiazui, Pudong New Area, Shanghai', 'CN3100000000002', 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');
INSERT INTO `suppliers` VALUES (3, 'Fashion Clothing Ltd', 'Wang Wu', '13800138003', 'wang@fashion.com', 'Tiyu West Road, Tianhe District, Guangzhou', 'CN4400000000003', 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');
INSERT INTO `suppliers` VALUES (4, 'Daily Home Supplies', 'Zhao Liu', '13800138004', 'zhao@daily.com', 'Science Park, Nanshan District, Shenzhen', 'CN4400000000004', 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');
INSERT INTO `suppliers` VALUES (5, 'Beauty Care Co.', 'Sun Qi', '13800138005', 'sun@beauty.com', 'Jinjiang District, Chengdu', 'CN5100000000005', 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');
INSERT INTO `suppliers` VALUES (6, 'Fresh Farm', 'Zhou Ba', '13800138006', 'zhou@fresh.com', 'Xiaoshan District, Hangzhou', 'CN3300000000006', 'INACTIVE', '2026-05-21 13:33:27', '2026-05-21 23:14:00');

-- ----------------------------
-- Table structure for users
-- ----------------------------
DROP TABLE IF EXISTS `users`;
CREATE TABLE `users`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `real_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `role` enum('ADMIN','MANAGER','EMPLOYEE','CUSTOMER') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT 'EMPLOYEE',
  `status` enum('ACTIVE','INACTIVE') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT 'ACTIVE',
  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `username`(`username`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of users
-- ----------------------------
INSERT INTO `users` VALUES (1, 'admin', '123456', 'Admin', 'admin@kebi.com', '13900139000', 'ADMIN', 'ACTIVE', '2026-05-21 13:33:11', '2026-05-21 13:52:41');
INSERT INTO `users` VALUES (2, 'manager', '123456', 'Manager', 'manager@kebi.com', '13800138001', 'MANAGER', 'ACTIVE', '2026-05-21 13:33:11', '2026-05-21 13:52:41');
INSERT INTO `users` VALUES (3, 'testuser', '123456', 'Test', 'test@kebi.com', '13600136001', 'EMPLOYEE', 'ACTIVE', '2026-05-21 13:33:11', '2026-05-21 13:52:41');
INSERT INTO `users` VALUES (4, 'testplain', '123456', 'Test Plain', 'testplain@test.com', '13500135001', 'EMPLOYEE', 'ACTIVE', '2026-05-21 13:35:18', '2026-05-21 13:35:18');
INSERT INTO `users` VALUES (5, 'user1', '11', NULL, '1', '1', 'CUSTOMER', 'ACTIVE', '2026-05-21 16:39:06', '2026-05-21 16:39:06');

-- ----------------------------
-- Table structure for warehouses
-- ----------------------------
DROP TABLE IF EXISTS `warehouses`;
CREATE TABLE `warehouses`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `address` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `manager_id` bigint NULL DEFAULT NULL,
  `capacity` int NULL DEFAULT 0,
  `status` enum('ACTIVE','INACTIVE') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT 'ACTIVE',
  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `manager_id`(`manager_id`) USING BTREE,
  CONSTRAINT `warehouses_ibfk_1` FOREIGN KEY (`manager_id`) REFERENCES `employees` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of warehouses
-- ----------------------------
INSERT INTO `warehouses` VALUES (1, '北京主仓库', '北京市朝阳区建国路88号', NULL, 10000, 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');
INSERT INTO `warehouses` VALUES (2, '上海分仓库', '上海市浦东新区陆家嘴', NULL, 8000, 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');
INSERT INTO `warehouses` VALUES (3, '广州仓库', '广州市天河区体育西路', NULL, 6000, 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');
INSERT INTO `warehouses` VALUES (4, '深圳仓库', '深圳市南山区科技园', NULL, 5000, 'ACTIVE', '2026-05-21 13:33:27', '2026-05-21 13:33:27');

SET FOREIGN_KEY_CHECKS = 1;
