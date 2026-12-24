// 예산 한 줄의 막대: 진한 색 = 집행, 연한 색 = 예약, 회색 = 남은 금액
// 사용법: <UsageBar budget={budget} />
export default function UsageBar({ budget }) {
  // 배정액이 0이면 나눌 수 없어서 백엔드가 burnRate를 null로 보냄 → 막대 대신 "-"
  if (budget.burnRate === null) {
    return "-";
  }
  // 배정액에서 차지하는 비율(%)을 구해 막대의 너비로 사용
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
