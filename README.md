# shop-cs — B2C 智能客服原型

面向初中级同学的 B2C 购物商城智能客服教学原型。

- **第 1 周**：Spring Boot 分层骨架、统一返回体、全局异常、参数校验、SpringDoc、MyBatis-Plus + MySQL 查询链路、意图打分分流、FAQ 检索、VO 脱敏与售后服务校验。
- **第 2 周**：完整表结构（分类/用户/商品/订单/订单明细/物流/售后/FAQ）与索引、增量迁移脚本、商品/分类/用户/订单 RESTful 接口（复杂条件 + 分页 + 白名单排序）、统一分页响应与错误码、接口单元测试（Service + MockMvc）、Postman 集合、SpringDoc 补全。

## ⚠️ 原型安全声明（必读）

**本项目目前为「无鉴权演示」版本**：

- 订单、用户、售后、物流接口仅凭单号/用户 ID 即可查询，没有登录态与归属校验；`/api/users/{id}`、`/api/orders/user/{userId}` 直接按 ID 取数。
- `ResultCode` 中的 401 / 403 已定义但**尚未启用**，为后续扩展预留。
- 接口输出统一走 VO，不直接返回数据库实体：订单收货人姓名/手机号/地址、用户昵称/手机号/邮箱均在 VO 中做掩码（如 `张*`、`138****0001`、`北京市海淀区***`、`z***@example.com`）。
- 排序字段走 **Java 端白名单映射**，不接受原始 SQL 片段，避免 SQL 注入。

**后续正式化改造路径**：接入登录态（JWT/Session）→ 用户与当前登录人绑定校验 → 越权返回 403 → 敏感字段按需脱敏 → 关闭明文密码并上生产配置。

## 技术版本

| 组件 | 版本 |
|---|---|
| JDK | 17 |
| Spring Boot | 3.5.16 |
| MyBatis-Plus | 3.5.19（`mybatis-plus-spring-boot3-starter` + `mybatis-plus-jsqlparser` 分页插件依赖） |
| MySQL | 8.0.46，默认端口 **3307**（可通过 `DB_URL` 覆盖） |
| SpringDoc | 2.8.16 |

> Redis 依赖已移除：原型阶段未实际使用，避免配置误导。后续接入多轮会话上下文时再加回 `spring-boot-starter-data-redis`。

## 一、环境准备与启动顺序

1. **JDK 17**：`IDEA → Project Structure → Project SDK` 选 17。
2. **MySQL 8**：启动 MySQL 服务，确认默认端口 **3307** 可连（端口不同可通过 `DB_URL` 覆盖）。Redis 无需启动。
3. **数据库连接环境变量**：`application-dev.yml` 中三项连接参数均支持环境变量注入，密码不写入代码/Git。
   在 IDEA 运行配置 `CsApplication → 环境变量` 中至少添加 `DB_PASSWORD=<你的MySQL密码>`：

   | 变量 | 是否必填 | 默认值 | 说明 |
   |---|---|---|---|
   | `DB_PASSWORD` | **必填** | 无 | MySQL 密码，必须显式注入 |
   | `DB_USERNAME` | 可选 | `csuser` | 换账号时覆盖 |
   | `DB_URL` | 可选 | `jdbc:mysql://localhost:3307/shop_cs?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true` | 换主机/端口/库名时覆盖（完整 JDBC URL） |

   三个变量都配在同一行，用 `;` 分隔，例如：`DB_PASSWORD=xxx;DB_USERNAME=csuser;DB_URL=jdbc:mysql://localhost:3307/shop_cs?...`。
4. **建表 / 升级**（二选一，脚本均为幂等）：
   - **全新库**：`source <项目根目录>/init-database.sql`
   - **已有第 1 周库升级**：`source <项目根目录>/db/migration/V2__add_category_user_and_indexes.sql`

```sql
-- mysql 客户端中先确认库存在（首次需 CREATE DATABASE shop_cs ... / 建 csuser 授权）
USE shop_cs;
source <项目根目录>/db/migration/V2__add_category_user_and_indexes.sql
```

> `source` 命令使用**正斜杠路径、不加引号**。表结构、索引与关系说明见 `db/schema-design.md`。

## 二、导入 IDEA 与运行

1. IDEA → `File → Open` 选本目录，Maven 自动加载 `pom.xml`（没有弹窗则右键 `pom.xml → Add as Maven Project`）。
2. `Project SDK` 选 17，Language level 17；`Annotation Processors` 勾选启用。
3. 默认 profile 为 `dev`（加载 `application-dev.yml`，端口 8081）。
4. 运行 `com.microsoft.shop.cs.CsApplication`。

## 三、验证接口

- Swagger：`http://localhost:8081/swagger-ui.html`
- OpenAPI JSON：`http://localhost:8081/v3/api-docs`
- Postman：导入 `postman/shop-cs.postman_collection.json` 与环境 `postman/shop-cs.postman_environment.json`（baseUrl `http://127.0.0.1:8081`）

### 3.1 第 2 周新增接口

| 场景 | 请求 | 预期 |
|---|---|---|
| 商品分页+排序 | GET `/api/products?pageNum=1&pageSize=3&sortBy=price&sortOrder=asc` | `PageResult<ProductVO>`，5 条共 2 页 |
| 商品复杂条件 | GET `/api/products?keyword=鼠标&categoryId=5&minPrice=50&maxPrice=500&status=1&onlyInStock=true` | 命中 1 条「演示商品-鼠标」 |
| 商品详情 | GET `/api/products/1` | `ProductDetailVO`，含 `categoryName`、`description` |
| 分类树 | GET `/api/categories` | 一级分类含 `children` 子分类 |
| 用户分页 | GET `/api/users?sortBy=username&sortOrder=asc` | 3 个用户，手机号/邮箱脱敏 |
| 用户详情 | GET `/api/users/1001` | `phoneMasked=138****0001` 等 |
| 订单分页+复杂条件 | GET `/api/orders?userId=1001&status=已发货&minAmount=100&maxAmount=10000&startTime=2026-12-01T00:00:00&endTime=2026-12-31T23:59:59&sortBy=totalAmount&sortOrder=desc` | 命中 `SO20261215001`，脱敏 `OrderVO` |

### 3.2 错误码与参数校验

| 场景 | 请求 | 实测结果 |
|---|---|---|
| 页码非法 | GET `/api/products?pageNum=0` | HTTP 400，`code=400`，`pageNum: 页码不能小于 1` |
| 分页超限 | GET `/api/products?pageSize=101` | HTTP 400，`code=400` |
| 排序方向非法 | GET `/api/orders?sortOrder=up` | HTTP 400，`code=400` |
| 价格区间倒挂 | GET `/api/products?minPrice=500&maxPrice=100` | HTTP 400，`code=400`，`最低价不能高于最高价` |
| 排序字段不在白名单 | GET `/api/products?sortBy=evil` | HTTP 200，`code=400`，提示可选字段 |
| 订单状态非法 | GET `/api/orders?status=瞎写` | HTTP 200，`code=400`，列出合法枚举 |
| 资源不存在 | GET `/api/products/999` | HTTP 200，`code=404` |
| 未知路径 | GET `/api/not-exist` | HTTP 404，`code=404` |
| 方法不支持 | POST `/api/products` | HTTP 405，`code=405` |
| 路径参数非法 | GET `/api/orders/SO123` | HTTP 400，`code=400` |

### 3.3 第 1 周接口回归

| 场景 | 请求 | 预期 |
|---|---|---|
| 商品按名模糊查 | GET `/api/products/name/鼠标` | 返回 `List<ProductVO>` |
| 订单详情（脱敏） | GET `/api/orders/SO20261215001` | 收货信息掩码、明细为 VO、含物流 |
| 订单查库分支 | POST `/api/chat/ask` `{"question":"我的订单 SO20261215001 什么状态"}` | intent=ORDER_QUERY，source=DATABASE |
| 转人工独立意图 | POST `/api/chat/ask` `{"question":"我要转人工"}` | intent=HUMAN_AGENT |
| 混合意图分流 | POST `/api/chat/ask` `{"question":"退物流"}` | intent=LOGISTICS_QUERY |
| FAQ 检索 | GET `/api/faqs/search?keyword=退款` | 按得分降序 |
| 申请售后 | POST `/api/aftersales` `{"orderNo":"SO20261216002","type":"仅退款","reason":"测试"}` | code=0，退款额按明细计算 |
| 重复申请拦截 | 再对 `SO20261215001` 申请售后 | code=400，已有处理中售后单 |

## 四、目录结构

```
shop-cs
├── init-database.sql          完整建表+索引+演示数据（全新库）
├── db/
│   ├── schema-design.md       表关系、索引设计与 EXPLAIN 说明
│   └── migration/
│       ├── V1__baseline_week1.sql                第 1 周基线归档
│       └── V2__add_category_user_and_indexes.sql 增量迁移（分类/用户/扩列/索引/演示数据）
├── postman/
│   ├── shop-cs.postman_collection.json           接口集合（含断言脚本）
│   └── shop-cs.postman_environment.json          环境变量
├── docs/                      接口设计文档、Git 分支与目录规范
└── src/main/java/com/microsoft/shop/cs
    ├── CsApplication.java
    ├── common/                Result / ResultCode / BusinessException / GlobalExceptionHandler
    │                          PageQuery / PageResult / SensitiveMask
    ├── config/                SpringDocConfig / MybatisPlusConfig(@MapperScan+分页插件) / IntentRuleProperties
    ├── controller/            Chat / Product / Category / User / Order / AfterSale / Faq
    ├── service/               Chat / Product / Category / User / Order / AfterSale / Faq / IntentClassifier
    │   └── impl/              业务实现（复杂查询、白名单排序、VO 脱敏、分类名批量映射）
    ├── mapper/                MyBatis-Plus BaseMapper 接口
    └── domain/
        ├── entity/            Category / User / Product / Order / OrderItem / Logistics / AfterSale / Faq
        ├── dto/               ProductQuery / OrderQuery / UserQuery / ChatRequest / AfterSaleApplyRequest
        ├── vo/                ProductVO / ProductDetailVO / CategoryVO / UserVO / OrderVO / OrderItemVO ...
        └── enums/             IntentType / OrderStatus / AfterSaleType / AfterSaleStatus
```

依赖方向：`Controller → Service → Mapper`；Controller 只返回 VO/PageResult，不返回数据库实体。

## 五、分页与排序约定

- 所有分页接口返回 `PageResult<T>`：`records / total / pageNum / pageSize / totalPages`。
- 通用请求参数（`PageQuery`）：`pageNum`（默认 1，≥1）、`pageSize`（默认 10，1~100）、`sortBy`（各接口白名单）、`sortOrder`（`asc`/`desc`，默认 `desc`）。
- 白名单：商品 `id/price/stock/createTime/updateTime`；订单 `id/orderNo/totalAmount/createTime`；用户 `id/username/createTime`。
- 排序统一追加 `id` 兜底，保证分页翻页结果稳定不重复。
- 分页依赖 `MybatisPlusConfig` 注册的 `PaginationInnerInterceptor`（`mybatis-plus-jsqlparser` 依赖）。

## 六、已知局限（后续迭代方向）

- **无鉴权**：见顶部安全声明，401/403 待接入登录态后启用。
- **深分页**：当前为 `LIMIT offset, size` 物理分页，超大页码性能差，后续可改游标分页或限制最大页码。
- **FAQ 检索**：全表捞取后关键词打分，无中文分词，不支持近义词与错别字；数据量大时需换分词检索或 Embedding。
- **意图识别**：外置关键词加权打分，非大模型意图识别。
- **Redis / 多轮上下文**：本期未启用，后续接入会话存储与热点缓存。

## 七、测试

```bash
mvn test
```

共 **76** 个用例全部通过：

- Service 层（Mockito）：意图分流、FAQ 打分、售后校验、订单详情/分页、商品分页/排序白名单/404、用户脱敏/分页、分类树组装等。
- 通用层：`PageQueryTest`（默认值/排序方向/白名单防注入）、`PageResultTest`（总页数计算）。
- Controller 层（`@WebMvcTest` + MockMvc）：商品/订单/用户/分类接口的参数绑定、`@Valid` 校验错误码、路径参数校验、脱敏 JSON 与 404/405 映射。
