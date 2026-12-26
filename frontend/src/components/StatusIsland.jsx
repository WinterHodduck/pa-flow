import { useEffect, useRef, useState } from "react";
import { Link, useLocation } from "react-router";
import { get } from "../api/client";
import UsageBar from "./UsageBar";

// 선택 칸에 보여 줄 연도와 분기. 연도를 늘리려면 YEARS에 숫자만 추가
const YEARS = [2025, 2026, 2027];
const QUARTERS = [1, 2, 3, 4];

// 상단 메뉴의 알약 모양 현황판 (다이나믹 아일랜드 스타일)
// 평소에는 숫자만 보이고, 누르면 아래로 펼쳐져 문서 목록이 나옴
// period: 고른 연도와 분기 { year, quarter }. App이 기억하고 있고, 홈의 예산 위젯도 같은 값을 봄
// onPeriodChange: 연도나 분기를 바꿔 달라고 App에 알리는 함수
export default function StatusIsland({ period, onPeriodChange }) {
  const { year, quarter } = period; // 객체에서 두 값을 꺼냄 (구조 분해)
  const [pending, setPending] = useState([]); // 내가 결재할 차례인 문서
  const [inProgress, setInProgress] = useState([]); // 내가 올려서 결재가 진행 중인 문서
  const [budgets, setBudgets] = useState([]); // 고른 분기의 예산 전체
  const [open, setOpen] = useState(false); // 펼쳐졌나?
  const { pathname } = useLocation(); // 지금 주소. 화면을 옮기면 값이 바뀜
  const islandRef = useRef(null); // 실제 HTML 요소를 가리킴. 바깥을 눌렀는지 확인할 때 씀

  // 숫자 새로 가져오기: 화면을 옮길 때 + 상신·승인처럼 무언가 바꾼 직후
  useEffect(() => {
    function refresh() {
      get("/api/approvals/pending")
        .then(setPending)
        .catch(() => {}); // 현황판은 보조 기능이라, 실패해도 오류를 띄우지 않고 이전 숫자를 그대로 둠
      get("/api/documents?size=100") // 최근 문서 100건 안에서 결재 중인 것만 고름
        .then((page) =>
          setInProgress(page.content.filter((doc) => doc.status === "PENDING")),
        )
        .catch(() => {});
    }
    refresh();
    setOpen(false); // 다른 화면으로 옮겼으면 접음

    // client.js가 "바뀌었음" 신호를 보내면 다시 가져옴
    window.addEventListener("paflow:changed", refresh);
    // 정리 함수: 다음 실행 전이나 화면에서 사라질 때, 등록한 것을 해제
    return () => window.removeEventListener("paflow:changed", refresh);
  }, [pathname]);

  // 예산 가져오기: 위와 같은 때 + 연도나 분기를 바꿨을 때
  // 위 useEffect와 나눈 이유: 분기를 바꿀 때마다 문서까지 다시 가져오거나 알약이 접히지 않게 하려고
  useEffect(() => {
    let ignore = false; // true가 되면 늦게 도착한 응답을 버림
    function refreshBudgets() {
      get(`/api/budgets?year=${year}&quarter=${quarter}`)
        .then((data) => {
          if (!ignore) setBudgets(data);
        })
        .catch(() => {
          if (!ignore) setBudgets([]); // 다른 분기의 숫자가 남아 있지 않게 비움
        });
    }
    refreshBudgets();

    window.addEventListener("paflow:changed", refreshBudgets);
    return () => {
      ignore = true; // 분기를 빠르게 바꿔도 이전 분기의 응답이 새 값을 덮지 않음
      window.removeEventListener("paflow:changed", refreshBudgets);
    };
  }, [pathname, year, quarter]);

  // 펼쳐진 동안에만: 바깥을 누르거나 Esc를 누르면 접기
  useEffect(() => {
    if (!open) return;
    function closeOutside(event) {
      if (!islandRef.current.contains(event.target)) setOpen(false);
    }
    function closeByEsc(event) {
      if (event.key === "Escape") setOpen(false);
    }
    document.addEventListener("pointerdown", closeOutside);
    document.addEventListener("keydown", closeByEsc);
    return () => {
      document.removeEventListener("pointerdown", closeOutside);
      document.removeEventListener("keydown", closeByEsc);
    };
  }, [open]);

  // 전체 사용률(%) = (예약 + 집행) 합계 ÷ 배정 합계
  const allocated = budgets.reduce((sum, b) => sum + b.allocatedAmount, 0);
  const spent = budgets.reduce(
    (sum, b) => sum + b.reservedAmount + b.usedAmount,
    0,
  );
  // 예산이 없는 분기는 배정 합계가 0 → 0으로 나누지 않게 0으로 두고, 글자는 "-"로 보여 줌
  const usagePercent = allocated > 0 ? Math.round((spent / allocated) * 100) : 0;
  const usageText = allocated > 0 ? `${usagePercent}%` : "-";

  // 사용률이 높은 순서로 3개. sort는 원본 배열을 바꾸므로 [...budgets]로 복사한 뒤 정렬
  const topBudgets = [...budgets]
    .sort((a, b) => b.burnRate - a.burnRate)
    .slice(0, 3);

  return (
    <div className="island" ref={islandRef}>
      <button
        type="button"
        className="island-pill"
        aria-expanded={open}
        aria-label={`결재할 문서 ${pending.length}건, 결재 중인 내 문서 ${inProgress.length}건, ${year}년 ${quarter}분기 예산 사용률 ${usageText}`}
        onClick={() => setOpen(!open)}
      >
        <span className={pending.length > 0 ? "island-item on" : "island-item"}>
          {/* 겹친 문서 모양 아이콘 */}
          <svg viewBox="0 0 20 20" aria-hidden="true">
            <path d="M10 2 2 6l8 4 8-4-8-4Z" />
            <path d="m2 10 8 4 8-4M2 14l8 4 8-4" />
          </svg>
          {pending.length}
        </span>
        <span
          className={inProgress.length > 0 ? "island-item live" : "island-item"}
        >
          {/* 움직이는 막대 네 개: 진행 중이라는 표시 */}
          <span className="island-bars" aria-hidden="true">
            <i />
            <i />
            <i />
            <i />
          </span>
          {inProgress.length}
        </span>
        <span className="island-item live">
          {/* 예산 링: 80% 이상이면 노란색(high). --percent 값을 CSS가 읽어 그만큼 채움 */}
          <span
            className={usagePercent >= 80 ? "island-ring high" : "island-ring"}
            style={{ "--percent": usagePercent }}
            aria-hidden="true"
          />
          {usageText}
        </span>
      </button>

      {open && (
        <div className="island-panel">
          <IslandList
            title="결재할 문서"
            count={pending.length}
            moreTo="/approvals"
            items={pending.map((approval) => ({
              id: approval.documentId,
              title: approval.title,
              note: `${approval.drafterName} · ${approval.stepNo}차`,
            }))}
          />
          <IslandList
            title="결재 중인 내 문서"
            count={inProgress.length}
            moreTo="/documents"
            items={inProgress.map((doc) => ({
              id: doc.id,
              title: doc.title,
              note: doc.documentNo,
            }))}
          />
          <section>
            <Link className="island-title" to="/budgets">
              예산 사용률 <b>{usageText}</b>
            </Link>
            <div className="island-period">
              {/* 고른 값(event.target.value)은 글자라서 Number로 숫자로 바꿔 저장
                  { ...period, year: 새 값 }: period를 복사하고 year만 바꾼 새 객체 */}
              <select
                aria-label="연도"
                value={year}
                onChange={(event) =>
                  onPeriodChange({ ...period, year: Number(event.target.value) })
                }
              >
                {YEARS.map((y) => (
                  <option key={y} value={y}>
                    {y}년
                  </option>
                ))}
              </select>
              <select
                aria-label="분기"
                value={quarter}
                onChange={(event) =>
                  onPeriodChange({ ...period, quarter: Number(event.target.value) })
                }
              >
                {QUARTERS.map((q) => (
                  <option key={q} value={q}>
                    {q}분기
                  </option>
                ))}
              </select>
            </div>
            {budgets.length === 0 && <p>표시할 예산이 없습니다</p>}
            {topBudgets.map((budget) => (
              <div className="island-budget" key={budget.id}>
                <span>
                  {budget.projectName} · {budget.categoryName}
                </span>
                <UsageBar budget={budget} />
              </div>
            ))}
          </section>
        </div>
      )}
    </div>
  );
}

// 펼친 화면의 목록 하나. 같은 모양이 두 번 나와서 따로 뺌
function IslandList({ title, count, moreTo, items }) {
  return (
    <section>
      <Link className="island-title" to={moreTo}>
        {title} <b>{count}</b>
      </Link>
      {count === 0 && <p>없습니다</p>}
      {/* slice(0, 3): 앞에서 3개만. 나머지는 제목을 눌러 목록 화면에서 봄 */}
      {items.slice(0, 3).map((item) => (
        <Link key={item.id} to={`/documents/${item.id}`}>
          <span>{item.title}</span>
          <small>{item.note}</small>
        </Link>
      ))}
    </section>
  );
}
