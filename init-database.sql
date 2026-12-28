-- ============================================================
-- shop_cs 完整建表与演示数据脚本（第 2 周版本）
-- 适用：全新数据库 shop_cs；若已执行第 1 周脚本，请改执行
--       db/migration/V2__add_category_user_and_indexes.sql 增量升级
-- 执行：mysql 客户端 source <项目根目录>/init-database.sql
-- 幂等：CREATE TABLE IF NOT EXISTS + INSERT ... WHERE NOT EXISTS
-- ============================================================
USE shop_cs;

-- ------------------------------------------------------------
-- 1. 商品分类表（自关联树）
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

INSERT INTO category (id, name, parent_id, sort, status) SELECT 1, '数码电子', 0, 1, 1 WHERE NOT EXISTS (SELECT 1 FROM category WHERE id = 1);
INSERT INTO category (id, name, parent_id, sort, status) SELECT 2, '办公外设', 0, 2, 1 WHERE NOT EXISTS (SELECT 1 FROM category WHERE id = 2);
INSERT INTO category (id, name, parent_id, sort, status) SELECT 3, '家居日用', 0, 3, 1 WHERE NOT EXISTS (SELECT 1 FROM category WHERE id = 3);
INSERT INTO category (id, name, parent_id, sort, status) SELECT 4, '笔记本电脑', 1, 1, 1 WHERE NOT EXISTS (SELECT 1 FROM category WHERE id = 4);
INSERT INTO category (id, name, parent_id, sort, status) SELECT 5, '鼠标键盘', 1, 2, 1 WHERE NOT EXISTS (SELECT 1 FROM category WHERE id = 5);

-- ------------------------------------------------------------
-- 2. 用户表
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

INSERT INTO user (id, username, nickname, phone, email, status) SELECT 1001, 'zhangsan', '张三', '13800000001', 'zhangsan@example.com', 1 WHERE NOT EXISTS (SELECT 1 FROM user WHERE id = 1001);
INSERT INTO user (id, username, nickname, phone, email, status) SELECT 1002, 'lisi', '李四', '13800000002', 'lisi@example.com', 1 WHERE NOT EXISTS (SELECT 1 FROM user WHERE id = 1002);
INSERT INTO user (id, username, nickname, phone, email, status) SELECT 1003, 'wangwu', '王五', '13800000003', 'wangwu@example.com', 1 WHERE NOT EXISTS (SELECT 1 FROM user WHERE id = 1003);

-- ------------------------------------------------------------
-- 3. 商品表（category_id 逻辑关联 category.id）
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS product (
    id           BIGINT        NOT NULL AUTO_INCREMENT COMMENT '商品ID',
    name         VARCHAR(100)  NOT NULL                COMMENT '商品名称',
    category_id  BIGINT        NOT NULL DEFAULT 0      COMMENT '分类ID，0表示未分类',
    price        DECIMAL(10,2) NOT NULL                COMMENT '价格',
    stock        INT           NOT NULL DEFAULT 0      COMMENT '库存',
    description  VARCHAR(500)                          COMMENT '商品描述',
    status       TINYINT       NOT NULL DEFAULT 1      COMMENT '状态：1上架 0下架',
    create_time  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_name (name),
    KEY idx_category_price (category_id, price),
    KEY idx_status_create (status, create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

INSERT INTO product (id, name, category_id, price, stock, description, status) SELECT 1, '演示商品-笔记本', 4, 5999.00, 10, '轻薄便携商务笔记本', 1 WHERE NOT EXISTS (SELECT 1 FROM product WHERE id = 1);
INSERT INTO product (id, name, category_id, price, stock, description, status) SELECT 2, '演示商品-鼠标', 5, 99.50, 100, '无线静音鼠标', 1 WHERE NOT EXISTS (SELECT 1 FROM product WHERE id = 2);
INSERT INTO product (id, name, category_id, price, stock, description, status) SELECT 3, '演示商品-机械键盘', 5, 299.00, 50, '87 键无线机械键盘，办公与游戏两用', 1 WHERE NOT EXISTS (SELECT 1 FROM product WHERE id = 3);
INSERT INTO product (id, name, category_id, price, stock, description, status) SELECT 4, '演示商品-27寸显示器', 4, 1899.00, 8, '27 英寸 2K 高清显示器', 1 WHERE NOT EXISTS (SELECT 1 FROM product WHERE id = 4);
INSERT INTO product (id, name, category_id, price, stock, description, status) SELECT 5, '演示商品-下架旧款鼠标', 5, 59.00, 0, '已下架的历史商品，用于状态筛选演示', 0 WHERE NOT EXISTS (SELECT 1 FROM product WHERE id = 5);

-- ------------------------------------------------------------
-- 4. 订单表（user_id 逻辑关联 user.id）
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS orders (
    id             BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    order_no       VARCHAR(64)   NOT NULL                COMMENT '订单号',
    user_id        BIGINT        NOT NULL                COMMENT '用户ID',
    status         VARCHAR(20)   NOT NULL                COMMENT '订单状态：待付款/待发货/已发货/已完成/已取消',
    total_amount   DECIMAL(10,2) NOT NULL                COMMENT '订单金额',
    create_time    DATETIME      NOT NULL                COMMENT '下单时间',
    receiver_name  VARCHAR(50)                           COMMENT '收货人',
    receiver_phone VARCHAR(30)                           COMMENT '收货手机号',
    address        VARCHAR(200)                          COMMENT '收货地址',
    update_time    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_order_no (order_no),
    KEY idx_user_status_create (user_id, status, create_time),
    KEY idx_create_time (create_time),
    KEY idx_status_amount (status, total_amount)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

INSERT INTO orders (order_no, user_id, status, total_amount, create_time, receiver_name, receiver_phone, address)
SELECT 'SO20261215001', 1001, '已发货', 6098.50, '2026-12-15 10:30:00', '张三', '13800000001', '北京市海淀区测试路1号'
WHERE NOT EXISTS (SELECT 1 FROM orders WHERE order_no = 'SO20261215001');
INSERT INTO orders (order_no, user_id, status, total_amount, create_time, receiver_name, receiver_phone, address)
SELECT 'SO20261216002', 1002, '待发货', 99.50, '2026-12-16 15:20:00', '李四', '13800000002', '上海市浦东新区测试路2号'
WHERE NOT EXISTS (SELECT 1 FROM orders WHERE order_no = 'SO20261216002');

-- ------------------------------------------------------------
-- 5. 订单明细表（order_no 逻辑关联 orders.order_no）
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS order_item (
    id           BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    order_no     VARCHAR(64)   NOT NULL                COMMENT '订单号',
    product_id   BIGINT        NOT NULL                COMMENT '商品ID',
    product_name VARCHAR(100)  NOT NULL                COMMENT '商品名称（下单快照）',
    quantity     INT           NOT NULL                COMMENT '数量',
    price        DECIMAL(10,2) NOT NULL                COMMENT '单价（下单快照）',
    PRIMARY KEY (id),
    KEY idx_order_no (order_no),
    UNIQUE KEY uk_order_product (order_no, product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单明细表';

INSERT INTO order_item (order_no, product_id, product_name, quantity, price)
SELECT 'SO20261215001', 1, '演示商品-笔记本', 1, 5999.00
WHERE NOT EXISTS (SELECT 1 FROM order_item WHERE order_no = 'SO20261215001' AND product_id = 1);
INSERT INTO order_item (order_no, product_id, product_name, quantity, price)
SELECT 'SO20261215001', 2, '演示商品-鼠标', 1, 99.50
WHERE NOT EXISTS (SELECT 1 FROM order_item WHERE order_no = 'SO20261215001' AND product_id = 2);
INSERT INTO order_item (order_no, product_id, product_name, quantity, price)
SELECT 'SO20261216002', 2, '演示商品-鼠标', 1, 99.50
WHERE NOT EXISTS (SELECT 1 FROM order_item WHERE order_no = 'SO20261216002' AND product_id = 2);

-- ------------------------------------------------------------
-- 6. 物流表（order_no 逻辑一对一关联 orders.order_no）
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS logistics (
    id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    order_no     VARCHAR(64)  NOT NULL                COMMENT '订单号',
    carrier      VARCHAR(50)  NOT NULL                COMMENT '快递公司',
    tracking_no  VARCHAR(64)  NOT NULL                COMMENT '运单号',
    status       VARCHAR(20)  NOT NULL                COMMENT '物流状态',
    latest_trace VARCHAR(200)                         COMMENT '最新轨迹',
    update_time  DATETIME     NOT NULL                COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_order_no (order_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='物流表';

INSERT INTO logistics (order_no, carrier, tracking_no, status, latest_trace, update_time)
SELECT 'SO20261215001', '顺丰速运', 'SF1234567890', '运输中', '快件已到达【北京市分拣中心】，准备派送', '2026-12-17 08:15:00'
WHERE NOT EXISTS (SELECT 1 FROM logistics WHERE order_no = 'SO20261215001');

-- ------------------------------------------------------------
-- 7. 售后单表
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS after_sale (
    id            BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    after_sale_no VARCHAR(64)   NOT NULL                COMMENT '售后单号',
    order_no      VARCHAR(64)   NOT NULL                COMMENT '订单号',
    type          VARCHAR(20)   NOT NULL                COMMENT '售后类型',
    status        VARCHAR(20)   NOT NULL                COMMENT '售后状态',
    reason        VARCHAR(200)                          COMMENT '售后原因',
    refund_amount DECIMAL(10,2)                         COMMENT '退款金额',
    create_time   DATETIME      NOT NULL                COMMENT '申请时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_after_sale_no (after_sale_no),
    KEY idx_order_no (order_no),
    KEY idx_status_create (status, create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='售后单表';

-- 整单退货退款：退款额与订单明细合计一致（5999.00 + 99.50 = 6098.50）
INSERT INTO after_sale (after_sale_no, order_no, type, status, reason, refund_amount, create_time)
SELECT 'AS202612150001', 'SO20261215001', '退货退款', '处理中', '商品颜色与描述不符', 6098.50, '2026-12-18 09:00:00'
WHERE NOT EXISTS (SELECT 1 FROM after_sale WHERE after_sale_no = 'AS202612150001');

-- ------------------------------------------------------------
-- 8. FAQ 知识库表
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS faq (
    id       BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    category VARCHAR(30) NOT NULL                COMMENT '分类',
    question VARCHAR(200) NOT NULL               COMMENT '问题',
    answer   TEXT        NOT NULL                COMMENT '答案',
    keywords VARCHAR(200)                        COMMENT '关键词',
    PRIMARY KEY (id),
    KEY idx_category (category)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='FAQ知识库';

INSERT INTO faq (category, question, answer, keywords)
SELECT '售后', '七天无理由退货怎么申请？',
       '您可在订单详情页点击“申请售后”，选择“退货退款”并填写原因。商品寄回并经检验后，退款将在 1-3 个工作日内原路退回。',
       '退货 退款 七天 无理由 申请'
WHERE NOT EXISTS (SELECT 1 FROM faq WHERE question = '七天无理由退货怎么申请？');
INSERT INTO faq (category, question, answer, keywords)
SELECT '售后', '退款多久能到账？',
       '退款审核通过后，款项将原路退回支付账户，通常 1-3 个工作日到账，具体以银行处理时间为准。',
       '退款 到账 时间 工作日'
WHERE NOT EXISTS (SELECT 1 FROM faq WHERE question = '退款多久能到账？');
INSERT INTO faq (category, question, answer, keywords)
SELECT '发票', '如何开具发票？',
       '您可在订单完成后进入“我的订单”，选择对应订单点击“申请发票”，填写抬头与税号后提交，电子发票将在 3 个工作日内发送至您的邮箱。',
       '发票 开具 电子发票 抬头'
WHERE NOT EXISTS (SELECT 1 FROM faq WHERE question = '如何开具发票？');
INSERT INTO faq (category, question, answer, keywords)
SELECT '物流', '如何查询物流进度？',
       '您可在“我的订单”中点击“查看物流”，或直接将订单号发给客服查询。物流信息每天更新，请以快递公司官网为准。',
       '物流 快递 查询 进度 运单'
WHERE NOT EXISTS (SELECT 1 FROM faq WHERE question = '如何查询物流进度？');
INSERT INTO faq (category, question, answer, keywords)
SELECT '售前', '商品什么时候发货？',
       '现货商品通常在付款后 24 小时内发货，预售商品以商品页标注的发货时间为准。节假日可能顺延。',
       '发货 时间 现货 预售'
WHERE NOT EXISTS (SELECT 1 FROM faq WHERE question = '商品什么时候发货？');

SELECT '=== 建表完成 ===' AS info;
SELECT COUNT(*) AS category_count FROM category;
SELECT COUNT(*) AS user_count FROM user;
SELECT COUNT(*) AS product_count FROM product;
SELECT COUNT(*) AS order_count FROM orders;
SELECT COUNT(*) AS faq_count FROM faq;
