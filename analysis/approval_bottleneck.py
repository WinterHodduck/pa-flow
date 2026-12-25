# bottleneck.py : 결재 병목 분석 결과를 그래프로 그리기 (8-2)
# 흐름: ① 준비 → ② DB 접속 → ③ SQL 결과를 표로 받기 → ④ 표 정리 → ⑤ 그래프 그리기

# ===== ① 준비: 도구 불러오기 (자바의 import와 같음) =====
import platform
from getpass import getpass
from pathlib import Path

import matplotlib.pyplot as plt  # as plt: 앞으로 plt라는 짧은 이름으로 부르겠다
import pandas as pd
from sqlalchemy import URL, create_engine

# 그래프의 기본 글꼴에는 한글이 없어서 □로 깨짐. 컴퓨터에 있는 한글 글꼴로 바꿈
if platform.system() == "Darwin":  # Darwin = 맥
    plt.rcParams["font.family"] = "AppleGothic"
else:  # 윈도우
    plt.rcParams["font.family"] = "Malgun Gothic"

# 그래프를 저장할 폴더. 이 파일이 있는 폴더 안에 output을 만듦 (이미 있으면 그대로 둠)
OUTPUT = Path(__file__).parent / "output"
OUTPUT.mkdir(exist_ok=True)

BLUE = "#125f93"  # 강조할 막대
GRAY = "#b4c8d6"  # 나머지 막대

# ===== ② DB 접속 (check_setup.py와 같음) =====
url = URL.create(
    "mysql+mysqlconnector",
    username="paflow_app",
    password=getpass("paflow_app 비밀번호: "),
    host="127.0.0.1",
    port=3307,
    database="paflow",
)
engine = create_engine(url)

# ===== ③ SQL 결과를 표로 받기 =====
# """ 세 개로 감싸면 여러 줄짜리 문자열이 됨. 내용은 05_bottleneck.sql과 같은 WITH
STEP_TIME = """
WITH step_time AS (
    SELECT l.step_no, l.approver_id, l.acted_at,
           TIMESTAMPDIFF(
               MINUTE,
               COALESCE(LAG(l.acted_at) OVER (PARTITION BY l.document_id ORDER BY l.step_no),
                        d.submitted_at),
               l.acted_at
           ) AS minutes
    FROM approval_line l
    JOIN approval_document d ON d.document_id = l.document_id
)
"""

# ★ 2에서 쓴 쿼리: 단계별 평균 시간
SQL_STEP = STEP_TIME + """
SELECT step_no, COUNT(*) AS cnt, ROUND(AVG(minutes) / 60, 1) AS avg_hours
FROM step_time
WHERE acted_at < '2026-12-15'
GROUP BY step_no
ORDER BY step_no
"""

# ★ 3에서 쓴 쿼리: 결재자별 평균 시간
SQL_APPROVER = STEP_TIME + """
SELECT s.step_no, e.emp_name, COUNT(*) AS cnt, ROUND(AVG(s.minutes) / 60, 1) AS avg_hours
FROM step_time s
JOIN employee e ON e.emp_id = s.approver_id
WHERE s.acted_at < '2026-12-15'
GROUP BY s.step_no, e.emp_name
"""

steps = pd.read_sql(SQL_STEP, engine)
approvers = pd.read_sql(SQL_APPROVER, engine)

# ===== ④ 표 정리 (pandas) =====
# 새 칸 만들기: 모든 행에 한꺼번에 계산됨 (for문이 필요 없음)
# astype(str): 숫자를 글자로 바꿈. 글자끼리만 +로 이어 붙일 수 있음
steps["label"] = (
    steps["step_no"].astype(str) + "차\n(" + steps["cnt"].astype(str) + "건)"
)
approvers["label"] = approvers["step_no"].astype(str) + "차 " + approvers["emp_name"]

# 정렬: 단계 순서대로, 같은 단계 안에서는 시간이 짧은 순서대로
approvers = approvers.sort_values(["step_no", "avg_hours"])

print(steps)
print(approvers)

# ===== ⑤-1 그래프 1: 단계별 평균 처리 시간 =====
slowest = steps["avg_hours"].max()  # 가장 긴 시간
# 가장 긴 막대만 파란색, 나머지는 회색 (행마다 하나씩 색을 정해 목록으로 만듦)
colors = [BLUE if hours == slowest else GRAY for hours in steps["avg_hours"]]

fig, ax = plt.subplots(figsize=(7, 4.5))  # fig = 도화지, ax = 그 위의 그래프 칸
bars = ax.bar(
    steps["label"], steps["avg_hours"], color=colors, width=0.55
)  # bar(가로축, 높이)
ax.bar_label(bars, fmt="%.1f시간", padding=4)  # 막대 위에 숫자 쓰기
ax.set_title(
    "2차 결재가 평균 14.6시간으로 가장 오래 걸림", loc="left", fontsize=14, pad=16
)
ax.set_yticks([])  # 막대마다 숫자를 썼으니 세로축 눈금은 지움
ax.spines[["top", "right", "left"]].set_visible(False)  # 테두리 선 지우기
fig.text(0.01, 0.01, "더미 데이터 · 처리가 끝난 결재만", fontsize=9, color="#5b6b78")
fig.tight_layout(rect=(0, 0.04, 1, 1))  # 글자가 잘리지 않게 여백 맞춤
fig.savefig(OUTPUT / "step_hours.png", dpi=200)  # 이미지로 저장

# ===== ⑤-2 그래프 2: 결재자별 평균 처리 시간 =====
# 1차와 3차를 모두 맡은 최하은만 파란색으로 강조
colors = [BLUE if name == "최하은" else GRAY for name in approvers["emp_name"]]

fig, ax = plt.subplots(figsize=(8, 5.5))
bars = ax.barh(
    approvers["label"], approvers["avg_hours"], color=colors
)  # barh = 가로 막대
ax.bar_label(bars, fmt="%.1f", padding=4)
ax.invert_yaxis()  # 가로 막대는 아래부터 그려지므로 뒤집어서 1차가 위로 오게 함
ax.set_title(
    "같은 사람도 1차보다 3차에서 약 4배 오래 걸림", loc="left", fontsize=14, pad=16
)
ax.set_xticks([])
ax.spines[["top", "right", "bottom"]].set_visible(False)
fig.text(
    0.01,
    0.01,
    "평균 처리 시간(시간) · 더미 데이터 · 처리가 끝난 결재만",
    fontsize=9,
    color="#5b6b78",
)
fig.tight_layout(rect=(0, 0.04, 1, 1))
fig.savefig(OUTPUT / "approver_hours.png", dpi=200)

print("저장 완료:", OUTPUT)

# ===== ⑥ 직접 해보기: 단계별 반려율 그래프 =====
# ★ 1: SQL_REJECT 라는 이름으로 05_bottleneck.sql의 4번 쿼리를 """ 안에 넣기 (끝의 ;은 빼기)
SQL_REJECT = """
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
   step_no"""

# ★ 2: pd.read_sql로 실행해서 rejects 라는 이름의 표로 받기
rejects = pd.read_sql(SQL_REJECT, engine)

# ★ 3: label 칸 만들기 (steps["label"]을 만든 줄에서 steps를 rejects로)
rejects["label"] = (
    rejects["step_no"].astype(str) + "차\n(" + rejects["cnt"].astype(str) + "건)"
)

# ★ 4: ⑤-1을 복사해서 반려율 그래프로 바꾸기
highest = rejects["reject_pct"].max()  # 가장 높은 반려율
colors = [BLUE if pct == highest else GRAY for pct in rejects["reject_pct"]]

fig, ax = plt.subplots(figsize=(7, 4.5))  # 새 도화지를 꺼냄
bars = ax.bar(rejects["label"], rejects["reject_pct"], color=colors, width=0.55)
ax.bar_label(bars, fmt="%.1f%%", padding=4)  # 막대 위에 5.0%처럼 쓰기
ax.set_title("3차 결재의 반려율이 7.4%로 가장 높음", loc="left", fontsize=14, pad=16)
ax.set_yticks([])
ax.spines[["top", "right", "left"]].set_visible(False)
fig.text(0.01, 0.01, "더미 데이터 · 처리가 끝난 결재만", fontsize=9, color="#5b6b78")
fig.tight_layout(rect=(0, 0.04, 1, 1))
fig.savefig(OUTPUT / "reject_rate.png", dpi=200)
