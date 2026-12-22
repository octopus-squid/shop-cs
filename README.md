# shop-cs — 智能客服原型骨架

B2C 购物商城智能客服原型的第一周骨架（任务 3）。已落地：分层结构、统一返回体、全局异常处理、参数校验、SpringDoc、MyBatis-Plus + MySQL 查询链路。

## 技术版本

| 组件 | 版本 |
|---|---|
| JDK | 17（本机 `E:\jdk17`，17.0.12） |
| Spring Boot | 3.5.16 |
| MyBatis-Plus | 3.5.19（`mybatis-plus-spring-boot3-starter`） |
| MySQL | 8.0.46，端口 3307 |
| SpringDoc | 2.8.16 |

## 一、导入 IDEA

1. IDEA → `File → Open` → 选择本目录 `shop-cs`。
2. 弹出 `Load Maven Project` 时点 **Load**（没有就右键 `pom.xml` → `Add as Maven Project`）。
3. `File → Project Structure → Project`：
   - SDK 选 `17`（若列表为空，点 `Add JDK` 选 `E:\jdk17`）。
   - Language level 选 `17`。
4. `Settings → Build → Compiler → Annotation Processors` → 勾选 **Enable annotation processing**（Lombok 需要）。
5. 装 Lombok 插件：`Settings → Plugins` 搜 `Lombok`，装完重启 IDEA。

## 二、配置数据库密码

`src/main/resources/application.yml` 里的密码用环境变量占位：

```yaml
spring:
  datasource:
    password: ${DB_PASSWORD:changeit}
```

两种任选其一：

- **方式 A（推荐）**：在 IDEA 运行配置里加环境变量 `DB_PASSWORD=cs123456`。
  `Run → Edit Configurations → CsApplication → Environment variables` 填入。
- **方式 B**：直接把 `application.yml` 里的 `${DB_PASSWORD:changeit}` 改成 `cs123456`（本地开发可接受，别提交到 Git）。

## 三、初始化数据库表

在 mysql 客户端（`mysql -ucsuser -p -P3307 shop_cs`）执行：

```sql
source C:/Users/octop/WorkBuddy/spaces/2026_12_15_01-13-04/docs/sql/init-product.sql
```

建 `product` 表并插入两条演示数据。

## 四、运行与验证

1. 运行主类 `com.microsoft.shop.cs.CsApplication`。
2. 接口文档：`http://localhost:8080/swagger-ui.html`
3. 测试接口（可用 IDEA HTTP Client 或 Postman）：

   - 提问成功：
     ```
     POST http://localhost:8080/api/chat/ask
     Content-Type: application/json

     {"question": "怎么退货？", "sessionId": "s001"}
     ```
   - 参数校验（question 为空，应返回 400 + 校验信息）：
     ```
     POST http://localhost:8080/api/chat/ask
     Content-Type: application/json

     {"question": ""}
     ```
   - 业务异常（应返回统一错误体）：
     ```
     POST http://localhost:8080/api/chat/ask
     Content-Type: application/json

     {"question": "错误演示"}
     ```
   - 数据库查询（返回商品）：
     ```
     GET http://localhost:8080/api/products/1
     ```

## 五、目录结构

```
com.microsoft.shop.cs
├── CsApplication.java        启动类
├── common/                   Result<T>、ResultCode、BusinessException、全局异常处理
├── config/                   SpringDoc 配置
├── controller/               ChatController、ProductController
├── service/                  ChatService 接口 + impl 实现
├── mapper/                   ProductMapper（MyBatis-Plus BaseMapper）
└── domain/
    ├── entity/               Product
    ├── dto/                  ChatRequest（含 @Valid 校验注解）
    └── vo/                   ChatResponse
```

依赖方向：`Controller → Service → Mapper`，禁止跨层调用。
