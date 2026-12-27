/*
 * [폴더] pages : 주소 하나에 보이는 화면 하나
 * [역할] 예산 현황 화면 (주소: /budgets). 고른 분기의 합계와 예산 목록
 */
import { useEffect, useState } from "react";
import { get } from "../api/client";
import { formatMoney } from "../utils/format";
import UsageBar from "../components/UsageBar";

// [역할] 합계 네 개를 계산하고 예산 표를 그림
export default function BudgetPage({ period, onPeriodChange }) {
  const { year, quarter } = period;
  const [budgets, setBudgets] = useState(null);

  const [errorMessage, setErrorMessage] = useState("");

  // [역할] 연도나 분기를 바꿀 때마다 예산을 가져옴. 늦게 온 이전 응답은 버림
  useEffect(() => {
    let ignore = false;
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
  }, [year, quarter]);

  // [역할] 분기를 고르면 App에 알림
  function handleQuarterChange(event) {
    onPeriodChange({ ...period, quarter: Number(event.target.value) });
  }

  // [역할] 연도를 고르면 App에 알림
  function handleYearChange(event) {
    onPeriodChange({ ...period, year: Number(event.target.value) });
  }

  if (errorMessage) {
    return <p className="error">{errorMessage}</p>;
  }
  if (!budgets) {
    return <p className="loading">불러오는 중...</p>;
  }

  const totalAllocated = budgets.reduce(

    (sum, budget) => sum + budget.allocatedAmount,
    0,
  );
  const totalReserved = budgets.reduce(
    (sum, budget) => sum + budget.reservedAmount,
    0,
  );
  const totalUsed = budgets.reduce((sum, budget) => sum + budget.usedAmount, 0);
  const totalAvailable = budgets.reduce(
    (sum, budget) => sum + budget.availableAmount,
    0,
  );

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
