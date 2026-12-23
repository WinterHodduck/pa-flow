-- ============================================================
-- 05_ledger_check.sql : 예산 원장 점검 (6-5)
-- 읽기만 하는 SELECT라 몇 번 실행해도 데이터가 바뀌지 않음
-- 두 쿼리 모두 결과가 0건이어야 정상 ("틀린 것만" 찾는 쿼리)
-- ============================================================
USE paflow;

-- ------------------------------------------------------------
-- 점검 1. 예산 금액 = 원장 합계인가?
--   통장 잔액(budget)과 거래 내역의 합계(budget_transaction)를 맞춰 보는 것
-- ------------------------------------------------------------
SELECT b.budget_id,
       b.reserved_amount,
       -- 예약액: RESERVE는 더하고, SPEND와 RELEASE는 뺌 (둘 다 예약을 풀어 주므로)
       COALESCE(SUM(CASE WHEN t.tx_type = 'RESERVE' THEN t.amount
                         ELSE -t.amount END), 0) AS ledger_reserved,
       b.used_amount,
       -- 집행액: SPEND만 더함
       COALESCE(SUM(CASE WHEN t.tx_type = 'SPEND' THEN t.amount
                         ELSE 0 END), 0) AS ledger_used
FROM budget b
-- LEFT JOIN: 원장이 한 줄도 없는 예산도 결과에 남김 (INNER JOIN이면 빠져서 점검이 안 됨)
LEFT JOIN budget_transaction t ON t.budget_id = b.budget_id
GROUP BY b.budget_id, b.reserved_amount, b.used_amount
-- HAVING: 합계를 낸 "다음에" 거르는 조건 (WHERE는 합계 전에 거름)
HAVING reserved_amount <> ledger_reserved
    OR used_amount <> ledger_used;

-- ------------------------------------------------------------
-- 점검 2. 문서 상태와 원장 줄이 맞는가?
--   PENDING           → RESERVE 1줄
--   APPROVED          → RESERVE 1줄 + SPEND 1줄
--   REJECTED/CANCELED → RESERVE 1줄 + RELEASE 1줄
--   DRAFT             → 없음
-- 5단계(예산 연결 전)에 끝난 문서는 원장이 없는 게 당연하므로 제외함
-- ------------------------------------------------------------
SELECT d.document_id,
       d.status,
       COALESCE(SUM(t.tx_type = 'RESERVE'), 0) AS reserve_cnt, -- MySQL에서 참은 1, 거짓은 0 → 더하면 개수
       COALESCE(SUM(t.tx_type = 'SPEND'), 0)   AS spend_cnt,
       COALESCE(SUM(t.tx_type = 'RELEASE'), 0) AS release_cnt
FROM approval_document d
LEFT JOIN budget_transaction t ON t.document_id = d.document_id
GROUP BY d.document_id, d.status
HAVING (COUNT(t.tx_id) > 0 OR d.status = 'PENDING') -- 원장이 있는 문서 + 진행 중인 문서만 검사
   AND (   reserve_cnt <> (d.status <> 'DRAFT')
        OR spend_cnt   <> (d.status = 'APPROVED')
        OR release_cnt <> (d.status IN ('REJECTED', 'CANCELED')));
