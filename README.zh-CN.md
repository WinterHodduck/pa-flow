# PA-Flow

[한국어](README.md) · [English](README.en.md) · **简体中文** · [日本語](README.ja.md)

**一套公司内部的支出审批与预算管理 ERP，完整实现一笔支出从申请 → 审批 → 更新预算 → 分析的流程**

▶️ **[观看演示视频（韩语）](https://youtu.be/G_N8IfkGxYw)**

我没有堆砌大量菜单，而是把这一条流程做深。目标是：金额不出错，权限不泄露，并且始终能查到谁在什么时候做了什么。

> 这是参考 Pearl Abyss 公开资料制作的**个人作品集项目**，与该公司的实际系统无关。员工、组织、预算和审批数据均为虚构，只有 `ir_quarterly` 表使用了公开的 3Q26 Earnings Letter 中的数据。

应用界面、代码注释和链接的文档均为韩语。需要操作的按钮，会在括号中标注韩语名称。

| 单据详情与审批 | 预算概览 |
|---|---|
| ![单据详情](docs/images/detail.png) | ![预算概览](docs/images/budget.png) |

## 核心功能

- **电子审批**：支出申请单的创建、提交、批准、驳回和撤回。系统会根据金额自动生成审批流程。
- **预算**：提交时预留金额，最终批准时转为已使用，驳回或撤回时释放预留。金额超过剩余预算的申请无法提交。
- **权限**：会话登录、按角色限制访问、连续 5 次登录失败后锁定账号。只有申请人和审批流程中的人员可以查看单据。
- **分析**：使用 SQL 和 Python 分析审批在哪个环节变慢。→ [分析报告（韩语）](analysis/README.md)

| 金额（韩元） | 审批流程 |
|---|---|
| 不足 1,000,000 | 组长 |
| 1,000,000 及以上 | 组长 → 本部长 |
| 10,000,000 及以上 | 组长 → 本部长 → 财务组长 |

## 技术栈

| 领域 | 使用技术 |
|---|---|
| 后端 | Java 17、Spring Boot 4.2、Spring Security、Spring Data JPA |
| 数据库 | MySQL 8.4 |
| 前端 | React 19、Vite 8、React Router |
| 分析 | SQL（CTE、窗口函数）、pandas、matplotlib、Google Analytics 4 |
| 测试 | JUnit、AssertJ |
| 运行环境 | Docker Compose、nginx |

## 解决的问题

### 1. 两个人同时使用同一笔预算怎么办？

如果同时提交两张各占剩余预算 60% 的申请单，两边都可能判断“余额还够”，从而导致预算超支。

- 在 `Budget` 上使用 `@Version` 实现**乐观锁**，较晚保存的请求会以 409 拒绝。
- 最初出现了死锁。原因是写入台账的 INSERT 先锁住了预算行，随后两个事务互相等待对方的 UPDATE。我通过 `flush()` 让预算的 UPDATE 先执行，解决了这个问题。
- 针对同时提交和重复点击编写了[集成测试](backend/src/test/java/com/paflow/budget/BudgetConcurrencyTest.java)，确认只有一次生效。

### 2. 如何证明预算金额是正确的？

除预算合计外，每一次预留、使用和释放都会记录到**台账**（`budget_transaction`）中。单据、审批流程、预算和台账处于同一个事务，要么一起保存，要么一起回滚。[检查 SQL](db/05_ledger_check.sql) 用于查找合计与台账不一致的预算，正常结果应为 0 行。

### 3. 如何防止状态被错误更改？

为了阻止“再次提交已批准的单据”这类请求，所有允许的状态变化都集中定义在 `DocumentStatus` 枚举中，其他变化一律以 409 拒绝。开发中曾因界面的错误导致同一次提交被发送两次，正是这项检查拦截了第二次请求。

### 4. 仅提交失败时，单据不断增加的问题

单据创建成功但提交失败时，用户再次点击会生成新的单据。现在保存后会跳转到详情页，让用户重新提交已经创建的单据。

## 架构

```mermaid
flowchart LR
    U[浏览器<br/>React] -->|/api| S[Spring Security<br/>登录与 CSRF 检查]
    S --> C[Controller] --> V[Service<br/>权限、状态、预算规则] --> R[Repository] --> D[(MySQL)]
    D --> A[SQL + Python<br/>瓶颈分析]
```

```
pa-flow/
├─ backend/     Spring Boot API (approval, budget, employee, security, common)
├─ frontend/    React 界面
├─ db/          数据表、虚拟数据、检查与分析 SQL
├─ analysis/    Python 分析与报告
├─ docker-compose.yml   一次启动数据库、后端和界面
├─ project-documents/01_ERP_spec.md   业务规则与 API 列表（韩语）
└─ project-documents/02_ERD.md        ERD 与设计理由（韩语）
```

## 运行方法

### 一次全部启动（Docker）

只需安装 [Docker Desktop](https://www.docker.com/products/docker-desktop/)，即可同时启动数据库、后端和界面。首次运行需要下载所需文件，大约几分钟。

```bash
docker compose up --build
```

打开 http://localhost:3000 ，使用下方的[账号](#4-登录体验)登录。按 `Ctrl+C` 停止；如果还想把数据恢复到初始状态，请运行 `docker compose down -v`。

### 手动安装并运行（用于开发）

**所需环境**：JDK 17、MySQL 8.0 及以上、Node.js 22.22 及以上

### 1. 创建数据库

在项目文件夹中按顺序运行。`00`～`02` 只需在首次运行时执行一次。

```bash
mysql -u root -p --default-character-set=utf8mb4 < db/00_create_db.sql
mysql -u root -p --default-character-set=utf8mb4 < db/01_schema.sql
mysql -u root -p --default-character-set=utf8mb4 < db/02_seed.sql
```

创建应用使用的账号。请以 root 登录，并自行设置密码。

```sql
CREATE USER 'paflow_app'@'localhost' IDENTIFIED BY 'change_me';
GRANT SELECT, INSERT, UPDATE, DELETE ON paflow.* TO 'paflow_app'@'localhost';
```

### 2. 启动后端

```bash
cd backend
cp application-local.properties.example src/main/resources/application-local.properties
# 修改复制后文件中的密码（必要时修改端口），然后运行
./gradlew bootRun        # Windows: gradlew.bat bootRun
```

### 3. 启动界面

在新的终端中运行，然后打开 http://127.0.0.1:5173 。

```bash
cd frontend
npm install
npm run dev
```

### 4. 登录体验

所有账号的密码均为 `paflow1234!`（仅供本地练习）。

| 账号 | 角色 | 可以尝试 |
|---|---|---|
| web.staff1@example.com | 网页服务组员工 | 创建支出申请单、提交（상신）、撤回（회수） |
| web.lead@example.com | 网页服务组组长 | 在待审批列表（결재함）中批准（승인）或驳回（반려） |
| finance.lead@example.com | 财务组长 | 对 10,000,000 韩元及以上的单据进行最终审批 |

### 测试

请在 MySQL 已启动，并完成上述第 1、2 步设置后运行。

```bash
cd backend
./gradlew test
```

## 尚未完成

- 审计日志只设计了数据表，尚未实现记录功能。
- 预算编制没有界面，需要通过 SQL 录入。
- 财务组查看所有单据的权限仅停留在设计阶段。
