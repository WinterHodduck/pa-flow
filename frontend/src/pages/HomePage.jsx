import { useEffect, useState } from "react";
import { Link } from "react-router";
import { get } from "../api/client";
import Clock from "../components/Clock";
import Dock from "../components/Dock";
import StatusBadge from "../components/StatusBadge";
import { formatMoney } from "../utils/format";

// 로그인한 뒤의 첫 화면: 시계 + 위젯 세 개 + 독
// period: 상단 알약에서 고른 연도와 분기 { year, quarter }
export default function HomePage({ user, period }) {
  const { year, quarter } = period; // 객체에서 두 값을 꺼냄 (구조 분해)
  // null = 아직 답이 안 옴, [] = 답이 왔는데 비어 있음
  const [approvals, setApprovals] = useState(null); // 내가 결재할 차례인 문서
  const [documents, setDocuments] = useState(null); // 최근에 쓴 내 문서 3건
  const [budgets, setBudgets] = useState(null); // 고른 분기의 예산
  const [errorMessage, setErrorMessage] = useState("");

  // 처음 나타날 때 한 번: 두 요청을 동시에 보내고, 먼저 도착한 위젯부터 채움
  useEffect(() => {
    const showError = (error) => setErrorMessage(error.message);
    get("/api/approvals/pending").then(setApprovals).catch(showError);
    get("/api/documents?size=3") // 백엔드가 최신순으로 정렬해서 보내 줌
      .then((page) => setDocuments(page.content))
      .catch(showError);
  }, []);

  // 처음 나타날 때 + 알약에서 연도나 분기를 바꿀 때마다: 그 분기의 예산을 가져옴
  useEffect(() => {
    let ignore = false; // true가 되면 늦게 도착한 이전 분기의 응답을 버림
    get(`/api/budgets?year=${year}&quarter=${quarter}`)
      .then((data) => {
        if (!ignore) setBudgets(data);
      })
      .catch((error) => {
        if (ignore) return;
        setBudgets(null); // 다른 분기의 숫자가 남아 있지 않게 비움
        setErrorMessage(error.message);
      });
    return () => {
      ignore = true;
    };
  }, [year, quarter]);

  return (
    <div className="home">
      <Clock name={user.name} />

      {errorMessage && <p className="error">{errorMessage}</p>}

      <div className="widgets">
        <ApprovalWidget approvals={approvals} />
        <DocumentWidget documents={documents} />
        <BudgetWidget budgets={budgets} year={year} quarter={quarter} />
      </div>

      {/* ?. 와 ?? : approvals가 아직 null이면 개수를 0으로 봄 */}
      <Dock pendingCount={approvals?.length ?? 0} />
    </div>
  );
}

// ===== 위젯 세 개. 이 화면에서만 쓰여서 같은 파일에 둠 =====

function ApprovalWidget({ approvals }) {
  const first = approvals?.[0]; // 가장 앞의 문서. 없으면 undefined
  return (
    <Link className="widget" to="/approvals">
      <h2>결재할 문서</h2>
      <strong className="widget-number">{approvals ? approvals.length : "-"}</strong>
      {first && (
        <p>
          {first.title}
          <small>{first.drafterName}님이 올림</small>
        </p>
      )}
      {approvals?.length === 0 && <p>모두 처리했어요</p>}
    </Link>
  );
}

function DocumentWidget({ documents }) {
  return (
    <section className="widget">
      <h2>최근 내 문서</h2>
      {documents?.length === 0 && <p>아직 작성한 문서가 없어요</p>}
      {documents?.map((document) => (
        <Link className="widget-row" key={document.id} to={`/documents/${document.id}`}>
          <span>{document.title}</span>
          <StatusBadge status={document.status} />
        </Link>
      ))}
    </section>
  );
}

function BudgetWidget({ budgets, year, quarter }) {
  // 아직 답이 안 왔으면 빈 배열로 계산 → 합계가 모두 0
  const list = budgets ?? [];
  const allocated = list.reduce((sum, b) => sum + b.allocatedAmount, 0); // 배정액 합계
  const available = list.reduce((sum, b) => sum + b.availableAmount, 0); // 사용 가능액 합계
  // 사용률 = (배정 - 사용 가능) ÷ 배정. 배정이 0이면 나눌 수 없어서 0으로 둠
  const percent =
    allocated > 0 ? Math.round(((allocated - available) / allocated) * 100) : 0;

  return (
    <Link className="widget" to="/budgets">
      <h2>
        {year}년 {quarter}분기 예산
      </h2>
      {/* style로 넘긴 --percent를 CSS가 읽어 그만큼 링을 채움 */}
      <span className="widget-ring" style={{ "--percent": percent }}>
        <b>{allocated > 0 ? `${percent}%` : "-"}</b>
      </span>
      {budgets?.length === 0 && <p>배정된 예산이 없어요</p>}
      {budgets?.length > 0 && (
        <p>
          {formatMoney(available)}
          <small>사용 가능</small>
        </p>
      )}
    </Link>
  );
}
