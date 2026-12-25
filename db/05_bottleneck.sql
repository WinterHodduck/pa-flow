/* =====================================================================
05_bottleneck.sql : 결재 병목 분석 (8-1)
질문: "결재가 어느 단계에서 늦어지는가?"

사용법: 쿼리를 하나씩 선택해서 실행합니다.
★ 표시는 직접 쓰는 곳입니다. 쓰기 전에도 오류 없이 실행됩니다.
===================================================================== */
USE paflow;

/* ---------------------------------------------------------------------
1) 문서 두 개만 골라 '바로 앞 단계의 처리 시각'을 옆에 붙여 보기
LAG(칸)               : 바로 앞 행의 값
PARTITION BY 문서번호 : 문서마다 따로 계산 (앞 문서의 값이 섞이지 않게)
ORDER BY 단계         : 1차, 2차, 3차 순서로 늘어놓고 '앞'을 정함
--------------------------------------------------------------------- */
SELECT
   document_id,
   step_no,
   acted_at,
   -- ★ 1: 윗줄 끝에 쉼표를 붙이고, 이 줄에 LAG 칸을 추가 (이름: prev_acted_at)
   LAG(acted_at) OVER (
      PARTITION BY
         document_id
      ORDER BY
         step_no
   ) AS prev_acted_at
FROM
   approval_line
WHERE
   document_id IN (2, 5)
ORDER BY
   document_id,
   step_no;

/* ---------------------------------------------------------------------
2) 단계별 평균 처리 시간  ← 이번 분석의 핵심
[WITH 안쪽] 결재 한 건마다 '시작 시각'과 '처리 시각'을 나란히 놓음
COALESCE(A, B) : A가 NULL이면 B를 씀.
1차는 앞 단계가 없어 LAG가 NULL이므로 상신 시각을 시작으로 봄
TIMESTAMPDIFF(MINUTE, 시작, 끝) : 두 시각의 차이를 분으로 구함
[바깥쪽] 그 결과를 단계별로 묶어 평균을 냄
--------------------------------------------------------------------- */
WITH
   step_time AS (
      SELECT
         l.step_no,
         l.acted_at,
         TIMESTAMPDIFF(
            MINUTE,
            COALESCE(
               LAG(l.acted_at) OVER (
                  PARTITION BY
                     l.document_id
                  ORDER BY
                     l.step_no
               ),
               d.submitted_at
            ),
            l.acted_at
         ) AS minutes
      FROM
         approval_line l
         JOIN approval_document d ON d.document_id = l.document_id
   )
SELECT
   step_no,
   COUNT(*) AS cnt,
   ROUND(AVG(minutes) / 60, 1) AS avg_hours,
   ROUND(MAX(minutes) / 60, 1) AS max_hours -- ★ 2-1: * 를 지우고 단계, 건수, 평균 시간, 최대 시간 네 칸으로 바꾸기
FROM
   step_time
WHERE
   acted_at < '2026-12-15' -- 처리가 끝난 결재만(NULL은 자동으로 빠짐). 화면에서 직접 테스트한 결재도 제외
   -- ★ 2-2: 이 줄에 GROUP BY 추가
GROUP BY
   step_no
ORDER BY
   step_no;

/* ---------------------------------------------------------------------
3) 결재자별 평균 처리 시간: 사람 때문인가, 단계 때문인가?
2)와 같은 WITH에 approver_id(결재자 번호)만 더 담았음
--------------------------------------------------------------------- */
WITH
   step_time AS (
      SELECT
         l.step_no,
         l.approver_id,
         l.acted_at,
         TIMESTAMPDIFF(
            MINUTE,
            COALESCE(
               LAG(l.acted_at) OVER (
                  PARTITION BY
                     l.document_id
                  ORDER BY
                     l.step_no
               ),
               d.submitted_at
            ),
            l.acted_at
         ) AS minutes
      FROM
         approval_line l
         JOIN approval_document d ON d.document_id = l.document_id
   )
SELECT
   s.step_no,
   e.emp_name,
   COUNT(*) AS cnt,
   ROUND(AVG(s.minutes) / 60, 1) AS avg_hours -- ★ 3-1: 단계, 결재자 이름, 건수, 평균 시간 네 칸으로 바꾸기
FROM
   step_time s
   -- ★ 3-2: 이 줄에 employee(별칭 e) JOIN 추가
   JOIN employee e ON e.emp_id = s.approver_id
WHERE
   s.acted_at < '2026-12-15'
   -- ★ 3-3: 이 줄에 GROUP BY 추가 (단계와 이름, 두 개로 묶기)
GROUP BY
   step_no,
   e.emp_name
ORDER BY
   s.step_no;

/* ---------------------------------------------------------------------
4) 단계별 반려율
CASE WHEN 조건 THEN 1 ELSE 0 END : 조건에 맞으면 1, 아니면 0
SUM으로 더하면 '건수', AVG로 평균 내면 '비율'이 됨
--------------------------------------------------------------------- */
SELECT
   step_no,
   COUNT(*) AS cnt,
   SUM(
      CASE
         WHEN status = "REJECTED" THEN 1
         ELSE 0
      END
   ) AS rejected,
   ROUND(
      100 * SUM(
         CASE
            WHEN status = "REJECTED" THEN 1
            ELSE 0
         END
      ) / count(*),
      1
   ) AS reject_pct -- ★ 4-1: 단계, 처리 건수, 반려 건수, 반려율 네 칸으로 바꾸기
FROM
   approval_line
WHERE
   acted_at < '2026-12-15'
   -- ★ 4-2: 이 줄에 GROUP BY 추가
GROUP BY
   step_no
ORDER BY
   step_no;
