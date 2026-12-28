# Git 分支与目录规范

> 第一周任务 4 交付物（第二周补充 week2 分支节奏、db/ 与 postman/ 目录）
> 适用项目：shop-cs（B2C 智能客服教学原型）

---

## 一、分支模型

教学原型不引入 GitFlow 等复杂模型，采用**单主线 + 任务分支**：

- **`main`**：主线，始终保持"可运行"状态。每个任务完成并验证后合并进来。
- **`feature/任务名`**：功能分支，从 `main` 切出，做完合并回 `main`，然后删除。

### 分支命名约定

| 类型 | 格式 | 示例 |
|---|---|---|
| 主线 | `main` | `main` |
| 功能分支 | `feature/简短任务名` | `feature/week1-skeleton`、`feature/week1-api` |
| 修复分支 | `fix/简短问题描述` | `fix/faq-score` |

命名用小写字母、数字和连字符 `-`，不用中文和空格。

### 分支节奏

```
main
  ├── feature/week1-skeleton   → 分层骨架、统一返回体、全局异常、参数校验
  ├── feature/week1-api        → 商品/订单/售后/FAQ 接口与问答三分支
  └── feature/week1-doc        → 架构图、接口设计文档、Git 规范

main（打标签 week1-done）
  ├── feature/week2-schema     → 分类/用户表、索引、V2 迁移脚本、schema-design.md
  ├── feature/week2-query      → PageQuery/PageResult、复杂条件查询与分页排序接口
  ├── feature/week2-test       → 服务层/接口层单元测试、参数校验与错误码
  └── feature/week2-docs       → Postman 集合、SpringDoc 补全、接口文档 v2.0
```

每个分支做完 → 提交 → 合并回 `main` → 打标签（`week1-done`、`week2-done`）。

---

## 二、目录规范

### 2.1 包结构（src/main/java）

```
com.microsoft.shop.cs
├── CsApplication.java        启动类
├── common/                   Result<T>、ResultCode、BusinessException、全局异常处理、SensitiveMask
│                             PageQuery（分页排序基类）、PageResult<T>（统一分页响应）
├── config/                   SpringDoc、MybatisPlusConfig（@MapperScan + 分页插件）、IntentRuleProperties
├── controller/               REST 接口层（Chat/Product/Category/User/Order/AfterSale/Faq）
├── service/                  业务接口
│   └── impl/                 业务实现
├── mapper/                   MyBatis-Plus Mapper 接口
├── domain/
│   ├── entity/               数据库实体（Category/User/Product/Order/OrderItem/Logistics/AfterSale/Faq）
│   ├── dto/                  请求对象（ProductQuery/OrderQuery/UserQuery/ChatRequest/AfterSaleApplyRequest）
│   ├── vo/                   响应对象（ProductVO/ProductDetailVO/CategoryVO/UserVO/OrderVO/OrderItemVO 等）
│   └── enums/                枚举（IntentType / OrderStatus / AfterSaleType / AfterSaleStatus）
└── resources/
    ├── application.yml       配置
    └── mapper/               MyBatis XML（如有）
```

**依赖规则**：`Controller → Service → Mapper`，禁止跨层调用；Controller 不直接调 Mapper，Mapper 不写业务逻辑。

### 2.2 文档与脚本

```
shop-cs/
├── db/
│   ├── schema-design.md                            表关系、索引设计与 EXPLAIN 说明
│   └── migration/
│       ├── V1__baseline_week1.sql                  第 1 周基线归档
│       └── V2__add_category_user_and_indexes.sql   增量迁移（幂等）
├── docs/
│   ├── 接口设计文档.md
│   └── Git分支与目录规范.md
├── postman/
│   ├── shop-cs.postman_collection.json             接口集合（含断言）
│   └── shop-cs.postman_environment.json            本地环境变量
├── init-database.sql         完整建表 + 索引 + 演示数据（第 2 周版）
├── README.md                 导入、环境、运行说明
└── .gitignore                版本控制忽略规则
```

### 2.3 .gitignore 忽略项

| 忽略 | 原因 |
|---|---|
| `target/` | 编译产物，可重新生成，体积大 |
| `.idea/`、`*.iml` | IDEA 个人配置，含本机路径与运行配置 |
| `*.log` | 运行日志 |
| `.env`、`*.local` | 本地环境变量与密钥 |

**必须入库**：`pom.xml`、`src/`、`docs/`、`db/`、`postman/`、`init-database.sql`、`README.md`、`.gitignore`。

> `db/migration/V2__add_category_user_and_indexes.sql` 与 `postman/` 下的环境文件不含数据库密码（密码仅通过 IDEA 环境变量 `DB_PASSWORD` 注入；`DB_USERNAME`/`DB_URL` 可选覆盖且不写入本机配置），可以安全提交。

---

## 三、提交信息规范

格式：`类型: 简短描述`

| 类型 | 用途 | 示例 |
|---|---|---|
| `feat` | 新功能 | `feat: 添加订单查询接口` |
| `fix` | 修复 | `fix: 修正FAQ关键词打分` |
| `docs` | 文档 | `docs: 编写接口设计文档` |
| `chore` | 构建/配置 | `chore: 配置Git忽略规则` |

---

## 四、常用命令速查

```bash
# 初始化仓库（项目根目录执行一次）
git init
git add .
git commit -m "chore: 初始化项目骨架"

# 从 main 切功能分支
git checkout -b feature/week1-api

# 查看状态 / 提交
git status
git add .
git commit -m "feat: 添加FAQ检索接口"

# 合并回主线
git checkout main
git merge feature/week1-api
git branch -d feature/week1-api

# 打标签
git tag week1-done

# 关联远程仓库（如有）
git remote add origin <仓库地址>
git push -u origin main
```

---

## 五、安全提醒

`src/main/resources/application-dev.yml` 中数据库连接参数已改为环境变量占位符，真实密码不写入代码与 Git：

1. 密码通过 IDEA 运行配置或系统环境变量 `DB_PASSWORD` 强制注入（无默认值）；`DB_USERNAME`、`DB_URL` 提供本地默认值，可按环境可选覆盖；
2. 本地 `.idea/` 已在 `.gitignore` 中忽略，避免个人运行配置入库；
3. 若将来部署到服务器/容器，用部署平台的环境变量或密钥管理注入 `DB_PASSWORD`（按需覆盖 `DB_USERNAME`/`DB_URL`），不要回退为明文。
