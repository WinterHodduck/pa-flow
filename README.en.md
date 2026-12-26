# PA-Flow

[한국어](README.md) · **English** · [简体中文](README.zh-CN.md) · [日本語](README.ja.md)

**An in-house expense approval and budget management ERP that follows a single expense from request → approval → budget update → analysis**

▶️ **[Watch the demo video (Korean)](https://youtu.be/G_N8IfkGxYw)**

Instead of building many menus, I built this one flow in depth. The goals: amounts are never wrong, permissions never leak, and there is always a record of who did what and when.

> This is a **personal portfolio project** based on Pearl Abyss's public materials. It is not related to the company's actual systems. All employee, organization, budget and approval data is fictional. Only the `ir_quarterly` table uses figures from the public 3Q26 Earnings Letter.

The app's interface, the code comments and the linked documents are in Korean. Korean button names are shown in parentheses where you need them.

| Document details and approval | Budget overview |
|---|---|
| ![Document details](docs/images/detail.png) | ![Budget overview](docs/images/budget.png) |

## Key features

- **Approval workflow**: create, submit, approve, reject and withdraw expense requests. The approval line is generated automatically from the amount.
- **Budget**: submitting reserves the amount, final approval spends it, and rejection or withdrawal releases it. A request larger than the remaining budget cannot be submitted.
- **Access control**: session login, role-based access, and account lockout after 5 failed logins. Only the drafter and the people on the approval line can view a document.
- **Analysis**: I used SQL and Python to find which approval step causes delays. → [Analysis report (Korean)](analysis/README.md)

| Amount (KRW) | Approval line |
|---|---|
| Under 1,000,000 | Team lead |
| 1,000,000 or more | Team lead → Division head |
| 10,000,000 or more | Team lead → Division head → Finance team lead |

## Tech stack

| Area | Technology |
|---|---|
| Backend | Java 17, Spring Boot 4.2, Spring Security, Spring Data JPA |
| Database | MySQL 8.4 |
| Frontend | React 19, Vite 8, React Router |
| Analysis | SQL (CTEs, window functions), pandas, matplotlib, Google Analytics 4 |
| Testing | JUnit, AssertJ |
| Runtime | Docker Compose, nginx |

## Problems I solved

### 1. What if two people use the same budget at the same time?

If two requests, each worth 60% of the remaining budget, are submitted at the same moment, both can decide there is still enough and overspend the budget.

- **Optimistic locking** with `@Version` on `Budget` rejects the later save with a 409.
- At first this caused a deadlock. The ledger INSERT locked the budget row first, and then each transaction waited for the other's UPDATE. I fixed it by calling `flush()` so that the budget UPDATE is sent first.
- [Integration tests](backend/src/test/java/com/paflow/budget/BudgetConcurrencyTest.java) cover simultaneous submissions and double clicks, and check that only one of them takes effect.

### 2. How can I prove the budget amounts are correct?

Besides the budget totals, every reservation, spend and release is recorded in a **ledger** (`budget_transaction`). The document, approval line, budget and ledger share one transaction, so they are saved together or rolled back together. A [check query](db/05_ledger_check.sql) finds budgets whose totals differ from the ledger. The expected result is 0 rows.

### 3. How are invalid status changes prevented?

To block requests such as "submit an already approved document again", all allowed status changes are defined in one place, the `DocumentStatus` enum. Any other change is rejected with a 409. When a mistake in the UI once sent the same submission twice, this check blocked the second request.

### 4. Duplicate documents when only the submission fails

When a document was created but its submission failed, clicking again created another document. Now the app moves to the detail page after saving, so the user submits the document that already exists.

## Architecture

```mermaid
flowchart LR
    U[Browser<br/>React] -->|/api| S[Spring Security<br/>login and CSRF checks]
    S --> C[Controller] --> V[Service<br/>permission, status and budget rules] --> R[Repository] --> D[(MySQL)]
    D --> A[SQL + Python<br/>bottleneck analysis]
```

```
pa-flow/
├─ backend/     Spring Boot API (approval, budget, employee, security, common)
├─ frontend/    React UI
├─ db/          Tables, dummy data, check and analysis SQL
├─ analysis/    Python analysis and report
├─ docker-compose.yml   Runs the DB, backend and UI together
├─ project-documents/01_ERP_spec.md   Business rules and API list (Korean)
└─ project-documents/02_ERD.md        ERD and design decisions (Korean)
```

## Getting started

### Run everything at once (Docker)

With [Docker Desktop](https://www.docker.com/products/docker-desktop/) installed, one command starts the DB, backend and UI. The first run takes a few minutes because it downloads the required files.

```bash
docker compose up --build
```

Open http://localhost:3000 and log in with one of the [accounts](#4-log-in) below. Press `Ctrl+C` to stop. To reset the data as well, run `docker compose down -v`.

### Install and run manually (for development)

**Requirements**: JDK 17, MySQL 8.0 or later, Node.js 22.22 or later

### 1. Create the database

Run these in order from the project folder. Run `00`–`02` only once.

```bash
mysql -u root -p --default-character-set=utf8mb4 < db/00_create_db.sql
mysql -u root -p --default-character-set=utf8mb4 < db/01_schema.sql
mysql -u root -p --default-character-set=utf8mb4 < db/02_seed.sql
```

Create the account the app will use. Connect as root and choose your own password.

```sql
CREATE USER 'paflow_app'@'localhost' IDENTIFIED BY 'change_me';
GRANT SELECT, INSERT, UPDATE, DELETE ON paflow.* TO 'paflow_app'@'localhost';
```

### 2. Start the backend

```bash
cd backend
cp application-local.properties.example src/main/resources/application-local.properties
# Edit the password (and the port if needed) in the copied file, then:
./gradlew bootRun        # Windows: gradlew.bat bootRun
```

### 3. Start the UI

Run this in a new terminal, then open http://127.0.0.1:5173.

```bash
cd frontend
npm install
npm run dev
```

### 4. Log in

The password for every account is `paflow1234!` (for local practice only).

| Account | Role | Things to try |
|---|---|---|
| web.staff1@example.com | Web Service team member | Create an expense request, submit (상신), withdraw (회수) |
| web.lead@example.com | Web Service team lead | Approve (승인) or reject (반려) from the approval inbox (결재함) |
| finance.lead@example.com | Finance team lead | Final approval for requests of 10,000,000 KRW or more |

### Tests

Run these with MySQL running and steps 1 and 2 above completed.

```bash
cd backend
./gradlew test
```

## Not done yet

- Audit log: only the table is designed; nothing is recorded yet.
- Budget allocation is entered with SQL; there is no screen for it.
- Permission for the finance team to view all documents exists only in the design.
