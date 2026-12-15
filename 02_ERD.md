# PA-Flow ERD

```mermaid
erDiagram
    department ||--o{ department : "상위-하위"
    department ||--o{ employee : "소속"
    employee |o--o{ department : "부서장"
    employee ||--o{ employee_role : "보유"
    role ||--o{ employee_role : "부여"
    employee ||--o{ audit_log : "행위"
    employee ||--o{ approval_document : "기안"
    approval_document ||--|| expense_request : "지출 상세"
    approval_document ||--o{ approval_line : "결재선"
    employee ||--o{ approval_line : "결재자"
    project ||--o{ budget : "IP별"
    expense_category ||--o{ budget : "계정별"
    budget ||--o{ expense_request : "차감 대상"
    budget ||--o{ budget_transaction : "원장"
    approval_document ||--o{ budget_transaction : "발생 원인"

    department {
        int dept_id PK
        varchar dept_name UK
        int parent_dept_id FK
        int head_emp_id FK
    }
    employee {
        int emp_id PK
        varchar emp_no UK
        varchar emp_name
        varchar email UK
        varchar password_hash
        int dept_id FK
        varchar position_code
        varchar status
        int failed_login_count
    }
    role {
        int role_id PK
        varchar role_name UK
    }
    employee_role {
        int emp_id PK, FK
        int role_id PK, FK
    }
    project {
        int project_id PK
        varchar project_code UK
        varchar project_name
    }
    expense_category {
        int category_id PK
        varchar category_name UK
    }
    budget {
        int budget_id PK
        int fiscal_year
        int fiscal_quarter
        int project_id FK
        int category_id FK
        decimal allocated_amount
        decimal reserved_amount
        decimal used_amount
        int version
    }
    approval_document {
        int document_id PK
        varchar document_no UK
        varchar title
        int drafter_id FK
        varchar status
        datetime created_at
        datetime submitted_at
        datetime completed_at
        int version
    }
    expense_request {
        int document_id PK, FK
        int budget_id FK
        decimal amount
        varchar purpose
        date expense_date
    }
    approval_line {
        int line_id PK
        int document_id FK
        int step_no
        int approver_id FK
        varchar status
        datetime acted_at
        varchar opinion
    }
    approval_rule {
        int rule_id PK
        decimal min_amount
        int step_no
        varchar approver_type
    }
    budget_transaction {
        int tx_id PK
        int budget_id FK
        int document_id FK
        varchar tx_type
        decimal amount
        datetime created_at
    }
    audit_log {
        int log_id PK
        int emp_id FK
        varchar action
        varchar target_type
        int target_id
        varchar ip_address
        datetime created_at
    }
    ir_quarterly {
        char quarter_code PK
        int revenue
        int operating_expense
        int labor_cost
        int commission_fee
        int advertising_cost
        int depreciation
        int other_cost
        int headcount
    }
```

`approval_rule`은 규칙표, `ir_quarterly`는 공개 실적 참고표라서 다른 테이블과 FK가 없습니다.

## 기호 읽는 법
`||` 정확히 1 · `|o` 0 또는 1 · `o{` 0개 이상. 예: `department ||--o{ employee`는 "부서 1개에 직원 0명 이상, 직원은 부서 1개에 소속".

## 설계 이유 (면접 대비)

| 질문 | 답 |
|---|---|
| employee_role이 왜 따로 있나 | 직원과 역할은 다대다(N:M)라서 중간 테이블이 필요합니다. |
| 문서와 지출 상세를 왜 나눴나 | 결재 흐름(공통)과 지출 내용(유형별)을 분리하면 휴가·구매 문서를 추가하기 쉽습니다. |
| budget에 합계가 있는데 원장은 왜 있나 | 합계는 빠른 조회용, 원장은 "왜 이 금액인가"의 증거입니다. 둘을 비교해 오류를 찾습니다. |
| 합계 컬럼은 중복 아닌가 | 맞습니다. 조회 속도를 위한 **반정규화**이며, 같은 트랜잭션에서 함께 갱신해 일치시킵니다. |
| version 컬럼은 | 낙관적 락용입니다. 수정할 때마다 1 증가합니다. |
| 금액이 왜 DECIMAL인가 | FLOAT는 소수를 근사값으로 저장해 돈 계산에 부적합합니다. Java에서는 `BigDecimal`을 씁니다. |
| department와 employee가 서로 참조 | 순환 참조라 테이블을 먼저 만들고 부서장 FK는 `ALTER TABLE`로 나중에 겁니다. |
| MySQL에서 조심할 점 | 컬럼 옆에 `REFERENCES`만 쓰면 FK가 조용히 무시됩니다. `FOREIGN KEY (...) REFERENCES ...`를 따로 써야 합니다. 이 DB에는 FK 15개가 만들어집니다. |
