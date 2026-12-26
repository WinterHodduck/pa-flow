import { useEffect, useState } from "react";
import { get } from "../api/client";
import { formatMoney } from "../utils/format";
import UsageBar from "../components/UsageBar";

// 예산 현황 화면 (주소: /budgets). 분기를 고르면 그 분기의 예산을 보여 줌
// ★ 1 ~ ★ 4 자리에 직접 코드를 씁니다. return 안의 화면은 완성되어 있습니다.
// 아래가 별1 자리
export default function BudgetPage({ period, onPeriodChange }) {
  const { year, quarter } = period; // 객체에서 두 값을 꺼냄
  const [budgets, setBudgets] = useState(null);
  // const [quarter, setQuarter] = useState(4);  ← 이 줄은 삭제
  const [errorMessage, setErrorMessage] = useState("");

  // ★ 2: 고른 분기의 예산 가져오기 (useEffect)
  useEffect(() => {
    let ignore = false; // true가 되면 늦게 도착한 이전 분기의 응답을 버림
    get(`/api/budgets?year=${year}&quarter=${quarter}`)
      .then((data) => {
        if (!ignore) setBudgets(data);
      })
      .catch((error) => {
        if (!ignore) setErrorMessage(error.message);
      });
    return () => {
      ignore = true;
    };
  }, [year, quarter]); // 연도나 분기가 바뀌면 다시 실행

  // 분기를 고르면 실행됨
  // ★ 3: 고른 분기를 기억하기
  function handleQuarterChange(event) {
    onPeriodChange({ ...period, quarter: Number(event.target.value) });
  }

  function handleYearChange(event) {
    onPeriodChange({ ...period, year: Number(event.target.value) });
  }

  if (errorMessage) {
    return <p className="error">{errorMessage}</p>;
  }
  if (!budgets) {
    return <p className="loading">불러오는 중...</p>;
  }

  // ★ 4: 합계 네 개 구하기 (아래 0 네 개를 바꾸기)
  // reduce: 배열을 돌며 값을 하나로 모음 (여기서는 합계)
  const totalAllocated = budgets.reduce(
    // reduce 메서드는 기본 제공 메서드. for문을 줄인 버전. budgets 배열에서 요소 하나하나를 꺼내 .allocatedAmount값을 sum에 더한다. 이 때, 시작값은 0.
    (sum, budget) => sum + budget.allocatedAmount,
    0,
  ); // 배정액 합계
  const totalReserved = budgets.reduce(
    (sum, budget) => sum + budget.reservedAmount,
    0,
  ); // 예약액 합계
  const totalUsed = budgets.reduce((sum, budget) => sum + budget.usedAmount, 0); // 집행액 합계
  const totalAvailable = budgets.reduce(
    (sum, budget) => sum + budget.availableAmount,
    0,
  ); // 사용 가능액 합계

  // ===== 여기부터는 화면. 고치지 않아도 됩니다 =====
  return (
    <>
      <div className="page-head">
        <h1>예산 현황</h1>
        <div className="field-inline">
          <select aria-label="연도" value={year} onChange={handleYearChange}>
            <option value="2025">2025년</option>
            <option value="2026">2026년</option>
            <option value="2027">2027년</option>
          </select>
          <select
            aria-label="분기"
            value={quarter}
            onChange={handleQuarterChange}
          >
            <option value="1">1분기</option>
            <option value="2">2분기</option>
            <option value="3">3분기</option>
            <option value="4">4분기</option>
          </select>
        </div>
      </div>

      {budgets.length === 0 ? (
        <p className="empty">이 분기에 배정된 예산이 없습니다</p>
      ) : (
        <>
          <dl className="stats">
            <div>
              <dt>배정액</dt>
              <dd>{formatMoney(totalAllocated)}</dd>
            </div>
            <div>
              <dt>예약액 (결재 중)</dt>
              <dd>{formatMoney(totalReserved)}</dd>
            </div>
            <div>
              <dt>집행액 (승인 완료)</dt>
              <dd>{formatMoney(totalUsed)}</dd>
            </div>
            <div>
              <dt>사용 가능액</dt>
              <dd>{formatMoney(totalAvailable)}</dd>
            </div>
          </dl>

          <p className="legend">
            <span className="used">집행</span>
            <span className="reserved">예약</span>
          </p>
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>프로젝트</th>
                  <th>계정과목</th>
                  <th className="num">배정액</th>
                  <th className="num">예약액</th>
                  <th className="num">집행액</th>
                  <th className="num">사용 가능액</th>
                  <th>소진율</th>
                </tr>
              </thead>
              <tbody>
                {budgets.map((budget) => (
                  <tr key={budget.id}>
                    <td>{budget.projectName}</td>
                    <td>{budget.categoryName}</td>
                    <td className="num">
                      {formatMoney(budget.allocatedAmount)}
                    </td>
                    <td className="num">
                      {formatMoney(budget.reservedAmount)}
                    </td>
                    <td className="num">{formatMoney(budget.usedAmount)}</td>
                    <td className="num">
                      {formatMoney(budget.availableAmount)}
                    </td>
                    <td>
                      <UsageBar budget={budget} />
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </>
      )}
    </>
  );
}
