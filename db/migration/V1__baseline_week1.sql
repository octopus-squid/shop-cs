-- 智能客服原型完整建表脚本
-- 用法：在 mysql 客户端中 source <脚本路径>/V1__baseline_week1.sql
USE shop_cs;

-- 商品表
CREATE TABLE IF NOT EXISTS product (
    id     BIGINT       NOT NULL AUTO_INCREMENT COMMENT '商品ID',
    name   VARCHAR(100) NOT NULL                COMMENT '商品名称',
    price  DECIMAL(10,2) NOT NULL               COMMENT '价格',
    stock  INT          NOT NULL DEFAULT 0      COMMENT '库存',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

INSERT INTO product (name, price, stock) SELECT '演示商品-笔记本', 5999.00, 10
    WHERE NOT EXISTS (SELECT 1 FROM product WHERE name = '演示商品-笔记本');
INSERT INTO product (name, price, stock) SELECT '演示商品-鼠标', 99.50, 100
    WHERE NOT EXISTS (SELECT 1 FROM product WHERE name = '演示商品-鼠标');

-- 订单表
CREATE TABLE IF NOT EXISTS orders (
    id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    order_no      VARCHAR(64)  NOT NULL                COMMENT '订单号',
    user_id       BIGINT       NOT NULL                COMMENT '用户ID',
    status        VARCHAR(20)  NOT NULL                COMMENT '订单状态',
    total_amount  DECIMAL(10,2) NOT NULL               COMMENT '订单金额',
    create_time   DATETIME     NOT NULL                COMMENT '下单时间',
    receiver_name VARCHAR(50)                          COMMENT '收货人',
    receiver_phone VARCHAR(30)                         COMMENT '收货手机号',
    address       VARCHAR(200)                         COMMENT '收货地址',
    PRIMARY KEY (id),
    UNIQUE KEY uk_order_no (order_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

INSERT INTO orders (order_no, user_id, status, total_amount, create_time, receiver_name, receiver_phone, address)
SELECT 'SO20261215001', 1001, '已发货', 6098.50, '2026-12-15 10:30:00', '张三', '13800000001', '北京市海淀区测试路1号'
WHERE NOT EXISTS (SELECT 1 FROM orders WHERE order_no = 'SO20261215001');
INSERT INTO orders (order_no, user_id, status, total_amount, create_time, receiver_name, receiver_phone, address)
SELECT 'SO20261216002', 1002, '待发货', 99.50, '2026-12-16 15:20:00', '李四', '13800000002', '上海市浦东新区测试路2号'
WHERE NOT EXISTS (SELECT 1 FROM orders WHERE order_no = 'SO20261216002');

-- 订单明细表
CREATE TABLE IF NOT EXISTS order_item (
    id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    order_no     VARCHAR(64)  NOT NULL                COMMENT '订单号',
    product_id   BIGINT       NOT NULL                COMMENT '商品ID',
    product_name VARCHAR(100) NOT NULL                COMMENT '商品名称',
    quantity     INT          NOT NULL                COMMENT '数量',
    price        DECIMAL(10,2) NOT NULL               COMMENT '单价',
    PRIMARY KEY (id),
    KEY idx_order_no (order_no)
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

-- 物流表
CREATE TABLE IF NOT EXISTS logistics (
    id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    order_no     VARCHAR(64)  NOT NULL                COMMENT '订单号',
    carrier      VARCHAR(50)  NOT NULL                COMMENT '快递公司',
    tracking_no  VARCHAR(64)  NOT NULL                COMMENT '运单号',
    status       VARCHAR(20)  NOT NULL                COMMENT '物流状态',
    latest_trace VARCHAR(200)                         COMMENT '最新轨迹',
    update_time  DATETIME     NOT NULL                COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_order_no (order_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='物流表';

INSERT INTO logistics (order_no, carrier, tracking_no, status, latest_trace, update_time)
SELECT 'SO20261215001', '顺丰速运', 'SF1234567890', '运输中', '快件已到达【北京市分拣中心】，准备派送', '2026-12-17 08:15:00'
WHERE NOT EXISTS (SELECT 1 FROM logistics WHERE order_no = 'SO20261215001');

-- 售后单表
CREATE TABLE IF NOT EXISTS after_sale (
    id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    after_sale_no VARCHAR(64)  NOT NULL                COMMENT '售后单号',
    order_no      VARCHAR(64)  NOT NULL                COMMENT '订单号',
    type          VARCHAR(20)  NOT NULL                COMMENT '售后类型',
    status        VARCHAR(20)  NOT NULL                COMMENT '售后状态',
    reason        VARCHAR(200)                         COMMENT '售后原因',
    refund_amount DECIMAL(10,2)                        COMMENT '退款金额',
    create_time   DATETIME     NOT NULL                COMMENT '申请时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_after_sale_no (after_sale_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='售后单表';

-- 整单退货退款：退款额与订单明细合计一致（5999.00 + 99.50 = 6098.50）
INSERT INTO after_sale (after_sale_no, order_no, type, status, reason, refund_amount, create_time)
SELECT 'AS202612150001', 'SO20261215001', '退货退款', '处理中', '商品颜色与描述不符', 6098.50, '2026-12-18 09:00:00'
WHERE NOT EXISTS (SELECT 1 FROM after_sale WHERE after_sale_no = 'AS202612150001');

-- FAQ 表
CREATE TABLE IF NOT EXISTS faq (
    id        BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    category  VARCHAR(30)  NOT NULL                COMMENT '分类',
    question  VARCHAR(200) NOT NULL                COMMENT '问题',
    answer    TEXT         NOT NULL                COMMENT '答案',
    keywords  VARCHAR(200)                         COMMENT '关键词',
    PRIMARY KEY (id)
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
SELECT COUNT(*) AS product_count FROM product;
SELECT COUNT(*) AS order_count FROM orders;
SELECT COUNT(*) AS faq_count FROM faq;
