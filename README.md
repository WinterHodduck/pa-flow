# PA-Flow

**한국어** · [English](README.en.md) · [简体中文](README.zh-CN.md) · [日本語](README.ja.md)

**지출 한 건이 신청 → 결재 → 예산 반영 → 분석까지 가는 흐름을 구현한 사내 지출결재·예산관리 ERP**

▶️ **[시연 영상 보기](https://youtu.be/G_N8IfkGxYw)**

메뉴를 많이 만드는 대신 이 흐름 하나를 깊게 만들었습니다. 금액이 틀리지 않고, 권한이 새지 않고, 누가 언제 처리했는지 남는 것을 목표로 했습니다.

> 펄어비스의 공개 자료를 참고해 만든 **개인 포트폴리오**이며, 회사의 실제 시스템과 무관합니다. 직원·조직·예산·결재 데이터는 모두 가상입니다. `ir_quarterly` 테이블만 공개된 3Q26 Earnings Letter의 수치입니다.

| 문서 상세와 결재                     | 예산 현황                            |
| ------------------------------------ | ------------------------------------ |
| ![문서 상세](docs/images/detail.png) | ![예산 현황](docs/images/budget.png) |

## 핵심 기능

- **전자결재**: 지출결의서 작성, 상신, 승인, 반려, 회수. 금액에 따라 결재선을 자동으로 만듭니다.
- **예산**: 상신하면 예약, 최종 승인하면 집행, 반려·회수하면 예약을 해제합니다. 남은 예산보다 큰 금액은 상신할 수 없습니다.
- **권한**: 세션 로그인, 역할별 접근 제한, 로그인 5회 실패 시 계정 잠금. 문서는 기안자와 결재선에 있는 사람만 볼 수 있습니다.
- **분석**: 결재가 늦어지는 단계를 SQL과 Python으로 분석했습니다. → [분석 보고서](analysis/README.md)

| 금액            | 결재선                   |
| --------------- | ------------------------ |
| 100만 원 미만   | 팀장                     |
| 100만 원 이상   | 팀장 → 본부장            |
| 1,000만 원 이상 | 팀장 → 본부장 → 재무팀장 |

## 기술 스택

| 영역       | 사용 기술                                                     |
| ---------- | ------------------------------------------------------------- |
| 백엔드     | Java 17, Spring Boot 4.2, Spring Security, Spring Data JPA    |
| DB         | MySQL 8.4                                                     |
| 프론트엔드 | React 19, Vite 8, React Router                                |
| 분석       | SQL(CTE, 윈도우 함수), pandas, matplotlib, Google Analytics 4 |
| 테스트     | JUnit, AssertJ                                                |
| 실행 환경  | Docker Compose, nginx                                         |

## 해결한 문제

### 1. 두 사람이 같은 예산을 동시에 쓰면?

남은 예산의 60%짜리 문서 두 건을 동시에 상신하면, 둘 다 "아직 충분하다"고 판단해 예산을 넘길 수 있습니다.

- `Budget`에 `@Version`을 둔 **낙관적 락**으로, 늦게 저장한 요청은 409로 거절합니다.
- 처음에는 데드락이 났습니다. 원장 INSERT가 예산 행을 먼저 잠근 뒤 서로의 UPDATE를 기다린 것이 원인이었습니다. `flush()`로 예산 UPDATE를 먼저 보내도록 순서를 바꿔 해결했습니다.
- 동시 상신과 더블클릭 상황을 [통합 테스트](backend/src/test/java/com/paflow/budget/BudgetConcurrencyTest.java)로 만들어 한 건만 반영되는지 확인합니다.

### 2. 예산 금액이 맞다는 것을 어떻게 증명하나?

예산 합계와 별도로 예약·집행·해제를 모두 **원장**(`budget_transaction`)에 남깁니다. 문서, 결재선, 예산, 원장은 한 트랜잭션이라 함께 저장되거나 함께 취소됩니다. [점검 SQL](db/05_ledger_check.sql)로 합계와 원장이 다른 예산을 찾으며, 0건이어야 정상입니다.

### 3. 상태가 잘못 바뀌는 것을 어떻게 막나?

"승인된 문서를 다시 상신" 같은 요청을 막기 위해, 가능한 상태 변화를 `DocumentStatus` enum 한 곳에 모았습니다. 규칙에 없는 변화는 모두 409로 거절합니다. 실제로 화면의 실수로 상신이 두 번 전송됐을 때 이 검사가 두 번째 요청을 막았습니다.

### 4. 상신만 실패하면 문서가 계속 늘어나는 문제

작성은 성공하고 상신만 실패했을 때, 사용자가 다시 누르면 문서가 새로 생겼습니다. 저장한 뒤 상세 화면으로 이동해 이미 만든 문서를 다시 상신하도록 바꿨습니다.

## 구조

```mermaid
flowchart LR
    U[브라우저<br/>React] -->|/api| S[Spring Security<br/>로그인·CSRF 검사]
    S --> C[Controller] --> V[Service<br/>권한·상태·예산 규칙] --> R[Repository] --> D[(MySQL)]
    D --> A[SQL + Python<br/>병목 분석]
```

```
pa-flow/
├─ backend/     Spring Boot API (approval, budget, employee, security, common)
├─ frontend/    React 화면
├─ db/          테이블, 더미 데이터, 점검·분석 SQL
├─ analysis/    Python 분석과 보고서
├─ docker-compose.yml   DB·백엔드·화면을 한 번에 실행
├─ project-documents/01_ERP_spec.md   업무 규칙과 API 목록
└─ project-documents/02_ERD.md        ERD와 설계 이유
```

## 실행 방법

### 한 번에 실행하기 (Docker)

[Docker Desktop](https://www.docker.com/products/docker-desktop/)만 있으면 DB, 백엔드, 화면이 함께 켜집니다. 처음에는 필요한 파일을 내려받아 몇 분 걸립니다.

```bash
docker compose up --build
```

http://localhost:3000 에 접속해 아래 [계정](#4-로그인해-보기)으로 로그인합니다. 끌 때는 `Ctrl+C`, 데이터까지 처음으로 되돌릴 때는 `docker compose down -v`를 실행합니다.

### 직접 설치해 실행하기 (개발용)

**필요한 것**: JDK 17, MySQL 8.0 이상, Node.js 22.22 이상

### 1. DB 만들기

프로젝트 폴더에서 순서대로 실행합니다. `00`~`02`는 처음 한 번만 실행합니다.

```bash
mysql -u root -p --default-character-set=utf8mb4 < db/00_create_db.sql
mysql -u root -p --default-character-set=utf8mb4 < db/01_schema.sql
mysql -u root -p --default-character-set=utf8mb4 < db/02_seed.sql
```

앱이 사용할 계정을 만듭니다. root로 접속해 비밀번호를 정해 실행하세요.

```sql
CREATE USER 'paflow_app'@'localhost' IDENTIFIED BY 'change_me';
GRANT SELECT, INSERT, UPDATE, DELETE ON paflow.* TO 'paflow_app'@'localhost';
```

### 2. 백엔드 켜기

```bash
cd backend
cp application-local.properties.example src/main/resources/application-local.properties
# 복사한 파일에서 비밀번호(필요하면 포트)를 고친 뒤
./gradlew bootRun        # 윈도우: gradlew.bat bootRun
```

### 3. 화면 켜기

새 터미널에서 실행하고 http://127.0.0.1:5173 에 접속합니다.

```bash
cd frontend
npm install
npm run dev
```

### 4. 로그인해 보기

모든 계정의 비밀번호는 `paflow1234!`입니다(로컬 연습 전용).

| 계정                     | 역할            | 해 볼 것                           |
| ------------------------ | --------------- | ---------------------------------- |
| web.staff1@example.com   | 웹서비스팀 사원 | 지출결의서 작성, 상신, 회수        |
| web.lead@example.com     | 웹서비스팀장    | 결재함에서 승인, 반려              |
| finance.lead@example.com | 재무팀장        | 1,000만 원 이상 문서의 마지막 결재 |

### 테스트

MySQL이 켜져 있고 위의 1, 2번 설정을 마친 상태에서 실행합니다.

```bash
cd backend
./gradlew test
```

## 아직 하지 않은 것

- 감사 로그는 테이블만 설계했고 기록 기능은 없습니다.
- 예산 편성은 화면 없이 SQL로 넣습니다.
- 재무팀이 모든 문서를 조회하는 권한은 설계에만 있습니다.
- 임시 저장한 문서는 상신만 할 수 있고, 수정과 삭제는 없습니다.
