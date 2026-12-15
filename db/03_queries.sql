/* 확인 쿼리 (MySQL). 하나씩 선택해서 실행해 보세요. */
USE paflow;

/* 1) 내 결재 대기함 (emp_id=16 = 웹서비스팀장)
   JOIN: 두 테이블을 공통 값으로 이어 붙임 */
SELECT d.document_no, d.title, e.emp_name AS drafter, x.amount, l.step_no
FROM approval_line l
JOIN approval_document d ON d.document_id = l.document_id
JOIN expense_request  x ON x.document_id = d.document_id
JOIN employee         e ON e.emp_id      = d.drafter_id
WHERE l.approver_id = 16 AND l.status = 'PENDING';

/* 2) 예산 소진율
   NULLIF(a, 0): a가 0이면 NULL로 바꿔 '0으로 나누기' 오류를 방지 */
SELECT p.project_name, c.category_name, b.allocated_amount, b.reserved_amount, b.used_amount,
       CAST(100.0 * (b.reserved_amount + b.used_amount) / NULLIF(b.allocated_amount, 0)
            AS DECIMAL(5,1)) AS burn_rate
FROM budget b
JOIN project p          ON p.project_id  = b.project_id
JOIN expense_category c ON c.category_id = b.category_id
WHERE b.fiscal_year = 2026 AND b.fiscal_quarter = 4
ORDER BY burn_rate DESC;

/* 3) 무결성 점검: budget 합계와 원장이 다른 행 찾기. 결과가 0건이어야 정상
   CASE: SQL의 if문 / LEFT JOIN: 원장이 없는 예산도 남김 / HAVING: 집계 후 조건 */
SELECT b.budget_id
FROM budget b
LEFT JOIN budget_transaction t ON t.budget_id = b.budget_id
GROUP BY b.budget_id, b.reserved_amount, b.used_amount
HAVING b.reserved_amount <> COALESCE(SUM(CASE t.tx_type WHEN 'RESERVE' THEN t.amount
                                                        ELSE -t.amount END), 0)
    OR b.used_amount <> COALESCE(SUM(CASE WHEN t.tx_type = 'SPEND' THEN t.amount ELSE 0 END), 0);

/* 4) 결재 병목: 결재 단계별 평균 처리 시간(시간 단위)
   LAG(): 윈도우 함수. 같은 문서 안에서 '이전 단계의 처리 시각'을 가져옴
   WITH ~ AS: 임시 결과에 이름을 붙임(CTE)
   TIMESTAMPDIFF(단위, 시작, 끝): 두 시각의 차이 (MS-SQL의 DATEDIFF에 해당) */
WITH step_time AS (
    SELECT l.step_no, l.acted_at,
           COALESCE(LAG(l.acted_at) OVER (PARTITION BY l.document_id ORDER BY l.step_no),
                    d.submitted_at) AS started_at
    FROM approval_line l
    JOIN approval_document d ON d.document_id = l.document_id
)
SELECT step_no,
       COUNT(*) AS processed,
       ROUND(AVG(TIMESTAMPDIFF(MINUTE, started_at, acted_at)) / 60.0, 1) AS avg_hours
FROM step_time
WHERE acted_at IS NOT NULL
GROUP BY step_no
ORDER BY step_no;

/* 5) 공개 실적: 영업이익률과 전분기 대비 매출 증감률
   quarter_code('3Q25')는 글자순 정렬이 시간순이 아니므로 (연도, 분기) 순으로 정렬 */
SELECT quarter_code,
       revenue - operating_expense AS operating_profit,
       CAST(100.0 * (revenue - operating_expense) / revenue AS DECIMAL(5,1)) AS margin_pct,
       CAST(100.0 * revenue / LAG(revenue) OVER (ORDER BY RIGHT(quarter_code,2), LEFT(quarter_code,1))
            - 100 AS DECIMAL(6,1)) AS revenue_qoq_pct
FROM ir_quarterly
ORDER BY RIGHT(quarter_code,2), LEFT(quarter_code,1);

/* 6) 저장 프로시저: SQL에 이름을 붙여 DB에 저장하고 인자를 받아 실행
   DELIMITER: mysql 클라이언트는 ';'에서 명령을 끝내므로, 프로시저 본문 안의 ';'와 구분하려고
              잠시 '$$'를 명령 끝 표시로 바꾼다. (문법이 아니라 클라이언트 명령)
   IN p_year: 입력 인자 */
DROP PROCEDURE IF EXISTS usp_budget_summary;
DELIMITER $$
CREATE PROCEDURE usp_budget_summary(IN p_year INT, IN p_quarter INT)
BEGIN
    SELECT p.project_name,
           SUM(b.allocated_amount) AS allocated,
           SUM(b.reserved_amount)  AS reserved,
           SUM(b.used_amount)      AS used
    FROM budget b
    JOIN project p ON p.project_id = b.project_id
    WHERE b.fiscal_year = p_year AND b.fiscal_quarter = p_quarter
    GROUP BY p.project_name;
END$$
DELIMITER ;
CALL usp_budget_summary(2026, 4);
