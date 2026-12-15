/* ============================================================
   데이터 분석 쿼리 (ANSI SQL 위주). 데이터분석 직무 대비용
   여기 쿼리는 CTE, 윈도우 함수, CASE 등 표준 SQL이라 MS-SQL Server에서도 거의 그대로 동작함.
   (달라지는 함수는 맨 아래 표 참고)
   ============================================================ */
USE paflow;

/* A) 월별 집행 추이 + 누적 합계
   SUM() OVER (ORDER BY ...): 정렬 순서대로 '지금까지의 합'을 구하는 누적 합계 윈도우 함수 */
WITH monthly AS (
    SELECT EXTRACT(MONTH FROM d.completed_at) AS mon,   -- EXTRACT: 날짜에서 월만 꺼냄 (ANSI 표준)
           SUM(x.amount) AS spent
    FROM approval_document d
    JOIN expense_request x ON x.document_id = d.document_id
    WHERE d.status = 'APPROVED'
    GROUP BY EXTRACT(MONTH FROM d.completed_at)
)
SELECT mon, spent, SUM(spent) OVER (ORDER BY mon) AS running_total
FROM monthly
ORDER BY mon;

/* B) IP별 집행액 순위
   RANK(): 동점이면 같은 순위를 주고 다음 순위를 건너뜀 (1,2,2,4)
   DENSE_RANK(): 동점이어도 건너뛰지 않음 (1,2,2,3) */
SELECT p.project_name,
       SUM(x.amount) AS spent,
       RANK() OVER (ORDER BY SUM(x.amount) DESC) AS spent_rank
FROM approval_document d
JOIN expense_request x ON x.document_id = d.document_id
JOIN budget b          ON b.budget_id   = x.budget_id
JOIN project p         ON p.project_id  = b.project_id
WHERE d.status = 'APPROVED'
GROUP BY p.project_name;

/* C) 비용 계정별 반려율
   조건부 집계: CASE로 '반려인 건만 1'로 만들어 더하면 건수가 됨
   AVG(CASE ...): 1과 0의 평균 = 비율 */
SELECT c.category_name,
       COUNT(*) AS submitted,
       SUM(CASE WHEN d.status = 'REJECTED' THEN 1 ELSE 0 END) AS rejected,
       ROUND(100.0 * AVG(CASE WHEN d.status = 'REJECTED' THEN 1.0 ELSE 0.0 END), 1) AS reject_pct
FROM approval_document d
JOIN expense_request x   ON x.document_id = d.document_id
JOIN budget b            ON b.budget_id   = x.budget_id
JOIN expense_category c  ON c.category_id = b.category_id
WHERE d.status <> 'DRAFT'
GROUP BY c.category_name
ORDER BY reject_pct DESC;

/* D) 부서별 지출 상위 3건
   ROW_NUMBER() OVER (PARTITION BY 부서 ORDER BY 금액 DESC): 부서마다 따로 1,2,3.. 번호를 매김
   바깥 SELECT에서 rn <= 3 으로 거름 (윈도우 함수는 WHERE에 바로 못 쓰기 때문) */
SELECT *
FROM (
    SELECT dp.dept_name, d.document_no, x.amount,
           ROW_NUMBER() OVER (PARTITION BY dp.dept_id ORDER BY x.amount DESC) AS rn
    FROM approval_document d
    JOIN expense_request x ON x.document_id = d.document_id
    JOIN employee e        ON e.emp_id      = d.drafter_id
    JOIN department dp     ON dp.dept_id    = e.dept_id
    WHERE d.status = 'APPROVED'
) t
WHERE rn <= 3
ORDER BY dept_name, rn;

/* E) 3Q26 실적: 비용 항목이 영업비용에서 차지하는 비중(%)
   공개 자료와 같은 방식으로 분기별 구성비를 계산 */
SELECT quarter_code,
       ROUND(100.0 * labor_cost       / operating_expense, 1) AS labor_pct,
       ROUND(100.0 * commission_fee   / operating_expense, 1) AS commission_pct,
       ROUND(100.0 * advertising_cost / operating_expense, 1) AS advertising_pct,
       ROUND(100.0 * other_cost       / operating_expense, 1) AS other_pct
FROM ir_quarterly
ORDER BY RIGHT(quarter_code,2), LEFT(quarter_code,1);

/* ------ MySQL <-> MS-SQL Server 차이 (자주 헷갈리는 것만) ------
   시간 차이   MySQL TIMESTAMPDIFF(MINUTE, a, b)   | MS-SQL DATEDIFF(MINUTE, a, b)
   상위 N개    MySQL ... LIMIT 5                    | MS-SQL SELECT TOP 5 ...
   문자 결합   MySQL CONCAT(a, b)                   | MS-SQL a + b 또는 CONCAT
   자동 증가   MySQL AUTO_INCREMENT                 | MS-SQL IDENTITY(1,1)
   현재 시각   MySQL NOW()                          | MS-SQL SYSDATETIME() / GETDATE()
   한글 문자열 MySQL 'utf8mb4' 설정                 | MS-SQL NVARCHAR 타입 + N'...'
   프로시저    MySQL DELIMITER + CREATE PROCEDURE   | MS-SQL CREATE OR ALTER PROCEDURE ... GO */
