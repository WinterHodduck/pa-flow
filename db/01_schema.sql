/* ============================================================
   PA-Flow 테이블 생성 스크립트 (MySQL 8.0 이상)
   실행 순서: 00_create_db -> 01_schema -> 02_seed -> 03_queries -> 04_analysis
   [용어]
   PK(기본키)      : 행 하나를 유일하게 구분하는 값
   FK(외래키)      : 다른 테이블의 PK를 가리킴. 없는 값은 넣을 수 없음
   UNIQUE          : 중복 금지
   CHECK           : 조건에 맞는 값만 허용 (DB가 마지막 방어선). MySQL 8.0.16부터 실제로 검사함
   AUTO_INCREMENT  : 행을 넣을 때마다 1씩 자동 증가하는 번호
   ENGINE=InnoDB   : 트랜잭션과 FK를 지원하는 저장 엔진 (MySQL 8 기본값)
   DATETIME        : 날짜+시간
   [주의] MySQL은 컬럼 옆에 'REFERENCES 테이블(컬럼)'만 쓰면 FK를 조용히 무시한다.
          반드시 'FOREIGN KEY (...) REFERENCES ...'를 따로 써야 FK가 만들어진다.
   ============================================================ */
USE paflow;

/* 부서. parent_dept_id가 자기 테이블을 가리키는 '자기 참조'로 조직 계층을 표현 */
CREATE TABLE department (
    dept_id        INT AUTO_INCREMENT PRIMARY KEY,
    dept_name      VARCHAR(50) NOT NULL UNIQUE,
    parent_dept_id INT NULL,                      -- 본부는 NULL
    head_emp_id    INT NULL,                      -- 부서장. FK는 아래에서 추가
    CONSTRAINT fk_dept_parent FOREIGN KEY (parent_dept_id) REFERENCES department(dept_id)
) ENGINE=InnoDB;

/* 직원. 비밀번호는 원문이 아니라 BCrypt 해시(되돌릴 수 없는 값)만 저장 */
CREATE TABLE employee (
    emp_id             INT AUTO_INCREMENT PRIMARY KEY,
    emp_no             VARCHAR(10)  NOT NULL UNIQUE,
    emp_name           VARCHAR(30)  NOT NULL,
    email              VARCHAR(100) NOT NULL UNIQUE,
    password_hash      VARCHAR(100) NOT NULL,
    dept_id            INT NOT NULL,
    position_code      VARCHAR(20) NOT NULL,
    status             VARCHAR(10) NOT NULL DEFAULT 'ACTIVE',
    failed_login_count INT NOT NULL DEFAULT 0,
    CONSTRAINT fk_emp_dept FOREIGN KEY (dept_id) REFERENCES department(dept_id),
    CONSTRAINT ck_emp_position CHECK (position_code IN ('STAFF','TEAM_LEAD','DIVISION_HEAD')),
    CONSTRAINT ck_emp_status   CHECK (status IN ('ACTIVE','LOCKED','RETIRED'))
) ENGINE=InnoDB;

/* 순환 참조(부서 <-> 직원)라서 두 테이블을 만든 뒤에 FK를 건다 */
ALTER TABLE department
    ADD CONSTRAINT fk_dept_head FOREIGN KEY (head_emp_id) REFERENCES employee(emp_id);

CREATE TABLE role (
    role_id   INT AUTO_INCREMENT PRIMARY KEY,
    role_name VARCHAR(30) NOT NULL UNIQUE          -- Spring Security 관례: ROLE_ 접두어
) ENGINE=InnoDB;

/* 직원-역할 다대다 연결. 두 컬럼을 합친 '복합 기본키'로 중복 부여를 막음 */
CREATE TABLE employee_role (
    emp_id  INT NOT NULL,
    role_id INT NOT NULL,
    PRIMARY KEY (emp_id, role_id),
    CONSTRAINT fk_er_emp  FOREIGN KEY (emp_id)  REFERENCES employee(emp_id),
    CONSTRAINT fk_er_role FOREIGN KEY (role_id) REFERENCES role(role_id)
) ENGINE=InnoDB;

CREATE TABLE project (
    project_id   INT AUTO_INCREMENT PRIMARY KEY,
    project_code VARCHAR(20) NOT NULL UNIQUE,
    project_name VARCHAR(50) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE expense_category (
    category_id   INT AUTO_INCREMENT PRIMARY KEY,
    category_name VARCHAR(30) NOT NULL UNIQUE
) ENGINE=InnoDB;

/* 분기 예산. 마지막 CHECK 덕분에 (예약+집행)이 배정액을 넘는 저장은 DB가 거부 */
CREATE TABLE budget (
    budget_id        INT AUTO_INCREMENT PRIMARY KEY,
    fiscal_year      INT NOT NULL,
    fiscal_quarter   INT NOT NULL,
    project_id       INT NOT NULL,
    category_id      INT NOT NULL,
    allocated_amount DECIMAL(15,0) NOT NULL,                  -- 원 단위. 돈은 FLOAT 말고 DECIMAL
    reserved_amount  DECIMAL(15,0) NOT NULL DEFAULT 0,
    used_amount      DECIMAL(15,0) NOT NULL DEFAULT 0,
    version          INT NOT NULL DEFAULT 0,                  -- 낙관적 락
    CONSTRAINT uq_budget UNIQUE (fiscal_year, fiscal_quarter, project_id, category_id),
    CONSTRAINT fk_budget_project  FOREIGN KEY (project_id)  REFERENCES project(project_id),
    CONSTRAINT fk_budget_category FOREIGN KEY (category_id) REFERENCES expense_category(category_id),
    CONSTRAINT ck_budget_quarter  CHECK (fiscal_quarter BETWEEN 1 AND 4),
    CONSTRAINT ck_budget_amounts  CHECK (allocated_amount >= 0 AND reserved_amount >= 0 AND used_amount >= 0),
    CONSTRAINT ck_budget_limit    CHECK (reserved_amount + used_amount <= allocated_amount)
) ENGINE=InnoDB;

/* 결재 문서(모든 결재 유형의 공통 정보) */
CREATE TABLE approval_document (
    document_id  INT AUTO_INCREMENT PRIMARY KEY,
    document_no  VARCHAR(20)  NOT NULL UNIQUE,
    title        VARCHAR(100) NOT NULL,
    drafter_id   INT NOT NULL,
    status       VARCHAR(10) NOT NULL DEFAULT 'DRAFT',
    created_at   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    submitted_at DATETIME NULL,
    completed_at DATETIME NULL,
    version      INT NOT NULL DEFAULT 0,
    CONSTRAINT fk_doc_drafter FOREIGN KEY (drafter_id) REFERENCES employee(emp_id),
    CONSTRAINT ck_doc_status  CHECK (status IN ('DRAFT','PENDING','APPROVED','REJECTED','CANCELED'))
) ENGINE=InnoDB;

/* 지출 상세. document_id가 PK이면서 FK => 문서와 1:1 */
CREATE TABLE expense_request (
    document_id  INT PRIMARY KEY,
    budget_id    INT NOT NULL,
    amount       DECIMAL(15,0) NOT NULL,
    purpose      VARCHAR(500) NOT NULL,
    expense_date DATE NOT NULL,
    CONSTRAINT fk_exp_doc    FOREIGN KEY (document_id) REFERENCES approval_document(document_id),
    CONSTRAINT fk_exp_budget FOREIGN KEY (budget_id)   REFERENCES budget(budget_id),
    CONSTRAINT ck_exp_amount CHECK (amount > 0)
) ENGINE=InnoDB;

/* 결재선. WAITING=차례 전, PENDING=지금 차례, SKIPPED=반려·회수로 처리 안 함 */
CREATE TABLE approval_line (
    line_id     INT AUTO_INCREMENT PRIMARY KEY,
    document_id INT NOT NULL,
    step_no     INT NOT NULL,
    approver_id INT NOT NULL,
    status      VARCHAR(10) NOT NULL,
    acted_at    DATETIME NULL,
    opinion     VARCHAR(200) NULL,
    CONSTRAINT uq_line_step   UNIQUE (document_id, step_no),
    CONSTRAINT fk_line_doc    FOREIGN KEY (document_id) REFERENCES approval_document(document_id),
    CONSTRAINT fk_line_emp    FOREIGN KEY (approver_id) REFERENCES employee(emp_id),
    CONSTRAINT ck_line_status CHECK (status IN ('WAITING','PENDING','APPROVED','REJECTED','SKIPPED'))
) ENGINE=InnoDB;

/* 결재선 생성 규칙. 금액이 min_amount 이상인 모든 행이 결재 단계가 됨 */
CREATE TABLE approval_rule (
    rule_id       INT AUTO_INCREMENT PRIMARY KEY,
    min_amount    DECIMAL(15,0) NOT NULL,
    step_no       INT NOT NULL UNIQUE,
    approver_type VARCHAR(20) NOT NULL,
    CONSTRAINT ck_rule_type CHECK (approver_type IN ('TEAM_LEAD','DIVISION_HEAD','FINANCE_HEAD'))
) ENGINE=InnoDB;

/* 예산 원장. 기록은 추가만 하고 수정·삭제하지 않는 것이 원칙 */
CREATE TABLE budget_transaction (
    tx_id       INT AUTO_INCREMENT PRIMARY KEY,
    budget_id   INT NOT NULL,
    document_id INT NOT NULL,
    tx_type     VARCHAR(10) NOT NULL,
    amount      DECIMAL(15,0) NOT NULL,
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_tx_budget FOREIGN KEY (budget_id)   REFERENCES budget(budget_id),
    CONSTRAINT fk_tx_doc    FOREIGN KEY (document_id) REFERENCES approval_document(document_id),
    CONSTRAINT ck_tx_type   CHECK (tx_type IN ('RESERVE','SPEND','RELEASE')),
    CONSTRAINT ck_tx_amount CHECK (amount > 0)
) ENGINE=InnoDB;

/* 감사 로그. emp_id가 NULL인 경우 = 로그인 전 실패 등 사용자를 모를 때 */
CREATE TABLE audit_log (
    log_id      INT AUTO_INCREMENT PRIMARY KEY,
    emp_id      INT NULL,
    action      VARCHAR(30) NOT NULL,
    target_type VARCHAR(30) NULL,
    target_id   INT NULL,
    ip_address  VARCHAR(45) NULL,          -- IPv6까지 담는 길이
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_audit_emp FOREIGN KEY (emp_id) REFERENCES employee(emp_id)
) ENGINE=InnoDB;

/* 펄어비스 공개 실적(3Q26 Earnings Letter, 단위: 억원, 계속영업 기준) */
CREATE TABLE ir_quarterly (
    quarter_code      CHAR(4) PRIMARY KEY,
    revenue           INT NOT NULL,
    operating_expense INT NOT NULL,
    labor_cost        INT NOT NULL,
    commission_fee    INT NOT NULL,
    advertising_cost  INT NOT NULL,
    depreciation      INT NOT NULL,
    other_cost        INT NOT NULL,
    headcount         INT NOT NULL
) ENGINE=InnoDB;

/* 인덱스: 책의 '찾아보기'처럼 검색을 빠르게 함. 자주 WHERE에 쓰는 컬럼에 생성 */
CREATE INDEX ix_line_approver ON approval_line (approver_id, status);      -- 내 결재 대기함
CREATE INDEX ix_doc_drafter   ON approval_document (drafter_id, status);   -- 내 문서함
CREATE INDEX ix_tx_budget     ON budget_transaction (budget_id);
CREATE INDEX ix_audit_created ON audit_log (created_at);
