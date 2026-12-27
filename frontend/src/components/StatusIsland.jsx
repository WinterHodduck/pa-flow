/*
 * [폴더] components : 여러 화면이 함께 쓰는 부품
 * [역할] 상단 메뉴의 검은 알약: 결재할 문서, 진행 중인 내 문서, 예산 사용률. 누르면 펼쳐짐
 */
import { useEffect, useRef, useState } from "react";
import { Link, useLocation } from "react-router";
import { get } from "../api/client";
import UsageBar from "./UsageBar";

// [역할] 고를 수 있는 연도
const YEARS = [2025, 2026, 2027];
// [역할] 고를 수 있는 분기
const QUARTERS = [1, 2, 3, 4];

// [역할] 알약과 펼친 화면을 그림
export default function StatusIsland({ period, onPeriodChange }) {
  const { year, quarter } = period;
  const [pending, setPending] = useState([]);
  const [inProgress, setInProgress] = useState([]);
  const [budgets, setBudgets] = useState([]);
  const [open, setOpen] = useState(false);
  const { pathname } = useLocation();
  const islandRef = useRef(null);

  // [역할] 화면을 옮길 때와 "바뀌었음" 신호가 올 때 문서 숫자를 새로 가져오고, 화면을 옮기면 접음
  useEffect(() => {
    // [역할] 결재할 문서와 진행 중인 내 문서를 새로 가져옴
    function refresh() {
      get("/api/approvals/pending")
        .then(setPending)
        .catch(() => {});
      get("/api/documents?size=100")
        .then((page) =>
          setInProgress(page.content.filter((doc) => doc.status === "PENDING")),
        )
        .catch(() => {});
    }
    refresh();
    setOpen(false);

    window.addEventListener("paflow:changed", refresh);

    return () => window.removeEventListener("paflow:changed", refresh);
  }, [pathname]);

  // [역할] 연도나 분기를 바꿀 때도 예산을 새로 가져옴. 늦게 온 이전 응답은 버림
  useEffect(() => {
    let ignore = false;
    // [역할] 고른 분기의 예산을 새로 가져옴
    function refreshBudgets() {
      get(`/api/budgets?year=${year}&quarter=${quarter}`)
        .then((data) => {
          if (!ignore) setBudgets(data);
        })
        .catch(() => {
          if (!ignore) setBudgets([]);
        });
    }
    refreshBudgets();

    window.addEventListener("paflow:changed", refreshBudgets);
    return () => {
      ignore = true;
      window.removeEventListener("paflow:changed", refreshBudgets);
    };
  }, [pathname, year, quarter]);

  // [역할] 펼쳐진 동안에만 바깥 누르기와 Esc를 지켜봄
  useEffect(() => {
    if (!open) return;
    // [역할] 알약 바깥을 누르면 접음
    function closeOutside(event) {
      if (!islandRef.current.contains(event.target)) setOpen(false);
    }
    // [역할] Esc를 누르면 접음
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

  const allocated = budgets.reduce((sum, b) => sum + b.allocatedAmount, 0);
  const spent = budgets.reduce(
    (sum, b) => sum + b.reservedAmount + b.usedAmount,
    0,
  );

  const usagePercent = allocated > 0 ? Math.round((spent / allocated) * 100) : 0;
  const usageText = allocated > 0 ? `${usagePercent}%` : "-";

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
          <svg viewBox="0 0 20 20" aria-hidden="true">
            <path d="M10 2 2 6l8 4 8-4-8-4Z" />
            <path d="m2 10 8 4 8-4M2 14l8 4 8-4" />
          </svg>
          {pending.length}
        </span>
        <span
          className={inProgress.length > 0 ? "island-item live" : "island-item"}
        >
          <span className="island-bars" aria-hidden="true">
            <i />
            <i />
            <i />
            <i />
          </span>
          {inProgress.length}
        </span>
        <span className="island-item live">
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

// [역할] 펼친 화면의 문서 목록 하나. 3개까지만 보여 줌
function IslandList({ title, count, moreTo, items }) {
  return (
    <section>
      <Link className="island-title" to={moreTo}>
        {title} <b>{count}</b>
      </Link>
      {count === 0 && <p>없습니다</p>}
      {items.slice(0, 3).map((item) => (
        <Link key={item.id} to={`/documents/${item.id}`}>
          <span>{item.title}</span>
          <small>{item.note}</small>
        </Link>
      ))}
    </section>
  );
}
