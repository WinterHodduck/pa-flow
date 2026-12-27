/*
 * [폴더] components : 여러 화면이 함께 쓰는 부품
 * [역할] 예산 사용률 막대: 집행과 예약을 다른 색으로 보여 줌
 */
// [역할] 집행과 예약의 비율을 구해 막대를 그림. 배정액이 0이면 "-"
export default function UsageBar({ budget }) {

  if (budget.burnRate === null) {
    return "-";
  }

  const usedPercent = (budget.usedAmount / budget.allocatedAmount) * 100;
  const reservedPercent = (budget.reservedAmount / budget.allocatedAmount) * 100;

  return (
    <div className="usage">
      <span className="usage-track" aria-hidden="true">
        {usedPercent > 0 && <i className="usage-used" style={{ width: `${usedPercent}%` }} />}
        {reservedPercent > 0 && (
          <i className="usage-reserved" style={{ width: `${reservedPercent}%` }} />
        )}
      </span>
      <b>{budget.burnRate}%</b>
    </div>
  );
}
