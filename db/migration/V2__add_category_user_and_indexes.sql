-- ============================================================
-- V2 增量迁移：新增分类表、用户表，扩展商品/订单字段与索引
-- 适用对象：已执行 V1__baseline_week1.sql（第一周 init-database.sql）的库
-- 执行方式：mysql 客户端中 source <脚本路径>/V2__add_category_user_and_indexes.sql
-- 幂等性：表/列/索引均先查 information_schema 再变更，可重复执行
-- ============================================================
USE shop_cs;

-- ------------------------------------------------------------
-- 1. 新增分类表 category（自关联树形结构）
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS category (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '分类ID',
    name        VARCHAR(50)  NOT NULL                COMMENT '分类名称',
    parent_id   BIGINT       NOT NULL DEFAULT 0      COMMENT '父分类ID，0表示一级分类',
    sort        INT          NOT NULL DEFAULT 0      COMMENT '排序值，越小越靠前',
    status      TINYINT      NOT NULL DEFAULT 1      COMMENT '状态：1启用 0停用',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_name_parent (name, parent_id),
    KEY idx_parent_sort (parent_id, sort)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品分类表';

INSERT INTO category (id, name, parent_id, sort, status) SELECT 1, '数码电子', 0, 1, 1
    WHERE NOT EXISTS (SELECT 1 FROM category WHERE id = 1);
INSERT INTO category (id, name, parent_id, sort, status) SELECT 2, '办公外设', 0, 2, 1
    WHERE NOT EXISTS (SELECT 1 FROM category WHERE id = 2);
INSERT INTO category (id, name, parent_id, sort, status) SELECT 3, '家居日用', 0, 3, 1
    WHERE NOT EXISTS (SELECT 1 FROM category WHERE id = 3);
INSERT INTO category (id, name, parent_id, sort, status) SELECT 4, '笔记本电脑', 1, 1, 1
    WHERE NOT EXISTS (SELECT 1 FROM category WHERE id = 4);
INSERT INTO category (id, name, parent_id, sort, status) SELECT 5, '鼠标键盘', 1, 2, 1
    WHERE NOT EXISTS (SELECT 1 FROM category WHERE id = 5);

-- ------------------------------------------------------------
-- 2. 新增用户表 user
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS user (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    username    VARCHAR(50)  NOT NULL                COMMENT '登录名',
    nickname    VARCHAR(50)                          COMMENT '昵称',
    phone       VARCHAR(30)                          COMMENT '手机号',
    email       VARCHAR(100)                         COMMENT '邮箱',
    status      TINYINT      NOT NULL DEFAULT 1      COMMENT '状态：1正常 0禁用',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username),
    UNIQUE KEY uk_phone (phone),
    KEY idx_status_create (status, create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 与 orders.user_id = 1001 / 1002 的演示订单对应
INSERT INTO user (id, username, nickname, phone, email, status) SELECT 1001, 'zhangsan', '张三', '13800000001', 'zhangsan@example.com', 1
    WHERE NOT EXISTS (SELECT 1 FROM user WHERE id = 1001);
INSERT INTO user (id, username, nickname, phone, email, status) SELECT 1002, 'lisi', '李四', '13800000002', 'lisi@example.com', 1
    WHERE NOT EXISTS (SELECT 1 FROM user WHERE id = 1002);
INSERT INTO user (id, username, nickname, phone, email, status) SELECT 1003, 'wangwu', '王五', '13800000003', 'wangwu@example.com', 1
    WHERE NOT EXISTS (SELECT 1 FROM user WHERE id = 1003);

-- ------------------------------------------------------------
-- 3. product 表扩展列（与 category 建立逻辑外键）
-- ------------------------------------------------------------
SET @sql = IF(
    (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'product' AND COLUMN_NAME = 'category_id') = 0,
    'ALTER TABLE product ADD COLUMN category_id BIGINT NOT NULL DEFAULT 0 COMMENT ''分类ID，0表示未分类'' AFTER name',
    'SELECT ''product.category_id exists'''
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF(
    (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'product' AND COLUMN_NAME = 'description') = 0,
    'ALTER TABLE product ADD COLUMN description VARCHAR(500) COMMENT ''商品描述'' AFTER stock',
    'SELECT ''product.description exists'''
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF(
    (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'product' AND COLUMN_NAME = 'status') = 0,
    'ALTER TABLE product ADD COLUMN status TINYINT NOT NULL DEFAULT 1 COMMENT ''状态：1上架 0下架'' AFTER description',
    'SELECT ''product.status exists'''
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF(
    (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'product' AND COLUMN_NAME = 'create_time') = 0,
    'ALTER TABLE product ADD COLUMN create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT ''创建时间''',
    'SELECT ''product.create_time exists'''
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF(
    (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'product' AND COLUMN_NAME = 'update_time') = 0,
    'ALTER TABLE product ADD COLUMN update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT ''更新时间''',
    'SELECT ''product.update_time exists'''
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 关联旧数据到新分类（仅对 category_id = 0 的演示商品补充）
UPDATE product SET category_id = 4 WHERE name = '演示商品-笔记本' AND category_id = 0;
UPDATE product SET category_id = 5 WHERE name = '演示商品-鼠标' AND category_id = 0;

-- 为第 1 周旧商品补充商品描述（新列为 NULL 时才补，幂等）
UPDATE product SET description = '轻薄便携商务笔记本' WHERE name = '演示商品-笔记本' AND description IS NULL;
UPDATE product SET description = '无线静音鼠标' WHERE name = '演示商品-鼠标' AND description IS NULL;

-- 补充用于分页/排序/价格区间演示的商品
INSERT INTO product (name, price, stock, category_id, description, status)
SELECT '演示商品-机械键盘', 299.00, 50, 5, '87 键无线机械键盘，办公与游戏两用', 1
WHERE NOT EXISTS (SELECT 1 FROM product WHERE name = '演示商品-机械键盘');
INSERT INTO product (name, price, stock, category_id, description, status)
SELECT '演示商品-27寸显示器', 1899.00, 8, 4, '27 英寸 2K 高清显示器', 1
WHERE NOT EXISTS (SELECT 1 FROM product WHERE name = '演示商品-27寸显示器');
INSERT INTO product (name, price, stock, category_id, description, status)
SELECT '演示商品-下架旧款鼠标', 59.00, 0, 5, '已下架的历史商品，用于状态筛选演示', 0
WHERE NOT EXISTS (SELECT 1 FROM product WHERE name = '演示商品-下架旧款鼠标');

-- ------------------------------------------------------------
-- 4. orders 表扩展列
-- ------------------------------------------------------------
SET @sql = IF(
    (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'orders' AND COLUMN_NAME = 'update_time') = 0,
    'ALTER TABLE orders ADD COLUMN update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT ''更新时间''',
    'SELECT ''orders.update_time exists'''
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ------------------------------------------------------------
-- 5. 索引优化（覆盖用户+状态+时间、分类+价格、订单号唯一等高频条件）
-- ------------------------------------------------------------
SET @sql = IF(
    (SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'product' AND INDEX_NAME = 'idx_name') = 0,
    'CREATE INDEX idx_name ON product (name)', 'SELECT ''product.idx_name exists'''
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF(
    (SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'product' AND INDEX_NAME = 'idx_category_price') = 0,
    'CREATE INDEX idx_category_price ON product (category_id, price)', 'SELECT ''product.idx_category_price exists'''
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF(
    (SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'product' AND INDEX_NAME = 'idx_status_create') = 0,
    'CREATE INDEX idx_status_create ON product (status, create_time)', 'SELECT ''product.idx_status_create exists'''
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF(
    (SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'orders' AND INDEX_NAME = 'idx_user_status_create') = 0,
    'CREATE INDEX idx_user_status_create ON orders (user_id, status, create_time)', 'SELECT ''orders.idx_user_status_create exists'''
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF(
    (SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'orders' AND INDEX_NAME = 'idx_create_time') = 0,
    'CREATE INDEX idx_create_time ON orders (create_time)', 'SELECT ''orders.idx_create_time exists'''
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF(
    (SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'orders' AND INDEX_NAME = 'idx_status_amount') = 0,
    'CREATE INDEX idx_status_amount ON orders (status, total_amount)', 'SELECT ''orders.idx_status_amount exists'''
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF(
    (SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'order_item' AND INDEX_NAME = 'uk_order_product') = 0,
    'CREATE UNIQUE INDEX uk_order_product ON order_item (order_no, product_id)', 'SELECT ''order_item.uk_order_product exists'''
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF(
    (SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'logistics' AND INDEX_NAME = 'uk_order_no') = 0,
    'CREATE UNIQUE INDEX uk_order_no ON logistics (order_no)', 'SELECT ''logistics.uk_order_no exists'''
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF(
    (SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'after_sale' AND INDEX_NAME = 'idx_order_no') = 0,
    'CREATE INDEX idx_order_no ON after_sale (order_no)', 'SELECT ''after_sale.idx_order_no exists'''
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF(
    (SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'after_sale' AND INDEX_NAME = 'idx_status_create') = 0,
    'CREATE INDEX idx_status_create ON after_sale (status, create_time)', 'SELECT ''after_sale.idx_status_create exists'''
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SELECT '=== V2 迁移完成 ===' AS info;
