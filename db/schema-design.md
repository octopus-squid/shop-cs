# shop_cs 数据库表结构与索引设计（第 2 周）

> MySQL 8.0.46 / InnoDB / utf8mb4　|　库名 `shop_cs`　|　端口 3307

## 1. 表关系（ER）

```
category (商品分类) ──1:N──> product (商品)
                                  │
                                  │ 1:N（下单快照：product_id / product_name / price）
                                  v
user (用户) ──1:N──> orders (订单) ──1:N──> order_item (订单明细)
                        │
                        ├──1:1──> logistics (物流)
                        └──1:N──> after_sale (售后单)

faq (FAQ 知识库)：独立表，与商品/订单无外键关联
```

| 关系 | 关联字段 | 基数 | 说明 |
|---|---|---|---|
| category → product | `product.category_id` → `category.id` | 1 : N | `category_id=0` 表示未分类；分类自关联 `parent_id` 构成树 |
| user → orders | `orders.user_id` → `user.id` | 1 : N | 订单归属用户，正式鉴权后按当前登录用户过滤 |
| orders → order_item | `order_item.order_no` → `orders.order_no` | 1 : N | 明细冗余 `product_name`、`price` 作为**下单快照**，商品改价不影响历史订单 |
| product → order_item | `order_item.product_id` → `product.id` | 1 : N | 通过 `(order_no, product_id)` 唯一索引防止同单同商品重复行 |
| orders → logistics | `logistics.order_no` → `orders.order_no` | 1 : 1 | `uk_order_no` 保证一单最多一条物流；`SO20261216002` 待发货无物流 |
| orders → after_sale | `after_sale.order_no` → `orders.order_no` | 1 : N | 允许多次申请，业务层拦截「存在处理中售后单时重复申请」 |

**为什么采用逻辑外键而非物理 `FOREIGN KEY`**：教学原型阶段需要频繁导入/清理演示数据，物理外键会增加插入顺序约束与锁竞争；数据一致性由业务层校验 + 唯一索引 + 联合索引保证。正式上线可按同一批字段补物理外键或做分库分表改造。

## 2. 表字段概览

### category（商品分类）
| 字段 | 类型 | 说明 |
|---|---|---|
| id | BIGINT PK AUTO | 分类 ID |
| name | VARCHAR(50) NOT NULL | 分类名称 |
| parent_id | BIGINT NOT NULL DEFAULT 0 | 父分类 ID，0 为一级 |
| sort | INT NOT NULL DEFAULT 0 | 同级排序值，越小越靠前 |
| status | TINYINT NOT NULL DEFAULT 1 | 1 启用 / 0 停用 |
| create_time | DATETIME DEFAULT CURRENT_TIMESTAMP | 创建时间 |

### user（用户）
| 字段 | 类型 | 说明 |
|---|---|---|
| id | BIGINT PK AUTO | 用户 ID（与演示订单 `user_id=1001/1002` 对应） |
| username | VARCHAR(50) NOT NULL | 登录名，唯一 |
| nickname | VARCHAR(50) | 昵称 |
| phone | VARCHAR(30) | 手机号，唯一；出库必须脱敏 |
| email | VARCHAR(100) | 邮箱；出库必须脱敏 |
| status | TINYINT NOT NULL DEFAULT 1 | 1 正常 / 0 禁用 |
| create_time | DATETIME | 注册时间 |

### product（商品，第 2 周扩展）
在原有 `id / name / price / stock` 基础上新增：`category_id`、`description`、`status`（1 上架 / 0 下架）、`create_time`、`update_time`。

### orders（订单，第 2 周扩展）
保留第 1 周全部字段，新增 `update_time`。状态枚举见 `OrderStatus`：待付款 / 待发货 / 已发货 / 已完成 / 已取消。

### order_item / logistics / after_sale / faq
字段定义见 `init-database.sql`；`faq` 新增 `idx_category` 便于按分类过滤。

## 3. 索引设计与查询命中

| 表 | 索引名 | 字段 | 类型 | 服务的查询场景 |
|---|---|---|---|---|
| category | `uk_name_parent` | (name, parent_id) | UNIQUE | 同级分类名不重复 |
| category | `idx_parent_sort` | (parent_id, sort) | NORMAL | 分类树按父级 + 排序查询 |
| user | `uk_username` | (username) | UNIQUE | 用户名唯一 & 精确查找 |
| user | `uk_phone` | (phone) | UNIQUE | 手机号唯一 & 精确查找 |
| user | `idx_status_create` | (status, create_time) | NORMAL | 按状态 + 注册时间分页 |
| product | `idx_name` | (name) | NORMAL | 商品名前缀/模糊检索（左前缀 `LIKE '关键词%'` 可走索引） |
| product | `idx_category_price` | (category_id, price) | NORMAL | **分类 + 价格区间 + 按价格排序**的核心联合索引 |
| product | `idx_status_create` | (status, create_time) | NORMAL | 上架状态 + 新品排序 |
| orders | `uk_order_no` | (order_no) | UNIQUE | 按订单号查详情（客服高频入口） |
| orders | `idx_user_status_create` | (user_id, status, create_time) | NORMAL | **用户 + 状态 + 下单时间**联合条件分页 |
| orders | `idx_create_time` | (create_time) | NORMAL | 时间范围查询、按时间全局排序 |
| orders | `idx_status_amount` | (status, total_amount) | NORMAL | 状态 + 金额区间筛选 |
| order_item | `idx_order_no` | (order_no) | NORMAL | 订单详情查明细 |
| order_item | `uk_order_product` | (order_no, product_id) | UNIQUE | 防同单同商品重复 |
| logistics | `uk_order_no` | (order_no) | UNIQUE | 一单一条物流，查轨迹 |
| after_sale | `uk_after_sale_no` | (after_sale_no) | UNIQUE | 售后单号全局唯一 |
| after_sale | `idx_order_no` | (order_no) | NORMAL | 按订单查售后进度 |
| after_sale | `idx_status_create` | (status, create_time) | NORMAL | 待处理售后单列表 |
| faq | `idx_category` | (category) | NORMAL | 按 FAQ 分类过滤 |

**联合索引最左前缀原则**：`idx_user_status_create (user_id, status, create_time)` 可以服务 `WHERE user_id=?`、`WHERE user_id=? AND status=?`、`WHERE user_id=? AND status=? ORDER BY create_time`；但**不能**单独服务 `WHERE status=?`。因此补充 `idx_status_amount` 与 `idx_create_time` 覆盖无 `user_id` 后台查询。

**排序安全**：`sortBy` 走 Java 端字段白名单映射，不接受原始 SQL 片段；白名单字段均与上述索引列对齐，避免 `filesort` 与 SQL 注入。

## 4. 建表与迁移脚本

| 文件 | 用途 | 执行时机 |
|---|---|---|
| `init-database.sql` | 第 2 周**完整**建表 + 索引 + 演示数据 | 全新 `shop_cs` 库，可重复执行 |
| `db/migration/V1__baseline_week1.sql` | 第 1 周基线快照（归档） | 复现第 1 周环境 |
| `db/migration/V2__add_category_user_and_indexes.sql` | **增量迁移**：加分类/用户表、扩列、建索引、补演示数据 | 已有第 1 周库的升级；基于 `information_schema` 判断，幂等 |

**从第 1 周库升级**：

```sql
USE shop_cs;
source <项目根目录>/db/migration/V2__add_category_user_and_indexes.sql
```

> `source` 使用正斜杠路径、不加引号。

**验证索引是否生效**：

```sql
EXPLAIN SELECT * FROM orders
WHERE user_id = 1001 AND status = '已发货'
ORDER BY create_time DESC LIMIT 10;
-- 结果：key = idx_user_status_create，Extra = Backward index scan（无 Using filesort）

EXPLAIN SELECT * FROM product
WHERE status = 1 AND category_id = 5 AND price BETWEEN 50 AND 500
ORDER BY price ASC LIMIT 10;
-- 演示库仅 5 行时：优化器选 idx_status_create（rows=4），Extra = Using where; Using filesort；
-- possible_keys 同时包含 idx_category_price。数据量小时优化器按代价自行选择属于正常现象，
-- 数据增长或分类选择性更高时会走 idx_category_price 的 (category_id, price) 范围扫描与有序读取。
-- 可强制验证联合索引有效性：
EXPLAIN SELECT * FROM product FORCE INDEX (idx_category_price)
WHERE category_id = 5 AND price BETWEEN 50 AND 500 ORDER BY price ASC;
```

> 说明：`Using filesort` 仅表示排序未直接利用所选索引顺序，不等于没走索引；调优时结合 `possible_keys`、`key` 与数据分布判断。
