/*
 * [폴더] pages : 주소 하나에 보이는 화면 하나
 * [역할] 로그인하면 처음 보이는 화면 (주소: /). 시계, 위젯 세 개, 바로가기
 */
import { useEffect, useState } from "react";
import { Link } from "react-router";
import { get } from "../api/client";
import Clock from "../components/Clock";
import Dock from "../components/Dock";
import StatusBadge from "../components/StatusBadge";
import { formatMoney } from "../utils/format";

// [역할] 세 위젯에 필요한 데이터를 가져와 나눠 줌
export default function HomePage({ user, period }) {
  const { year, quarter } = period;

  const [approvals, setApprovals] = useState(null);
  const [documents, setDocuments] = useState(null);
  const [budgets, setBudgets] = useState(null);
  const [errorMessage, setErrorMessage] = useState("");

  // [역할] 처음 나타날 때 한 번: 결재할 문서와 최근 내 문서를 가져옴
  useEffect(() => {
    const showError = (error) => setErrorMessage(error.message);
    get("/api/approvals/pending").then(setApprovals).catch(showError);
    get("/api/documents?size=3")
      .then((page) => setDocuments(page.content))
      .catch(showError);
  }, []);

  // [역할] 연도나 분기를 바꿀 때마다 그 분기의 예산을 가져옴
  useEffect(() => {
    let ignore = false;
    get(`/api/budgets?year=${year}&quarter=${quarter}`)
      .then((data) => {
        if (!ignore) setBudgets(data);
      })
      .catch((error) => {
        if (ignore) return;
        setBudgets(null);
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

      <Dock pendingCount={approvals?.length ?? 0} />
    </div>
  );
}

// [역할] 결재할 문서 수와 맨 앞 문서
function ApprovalWidget({ approvals }) {
  const first = approvals?.[0];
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

// [역할] 최근에 쓴 내 문서 3건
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

// [역할] 고른 분기의 예산 사용률과 사용 가능액
function BudgetWidget({ budgets, year, quarter }) {

  const list = budgets ?? [];
  const allocated = list.reduce((sum, b) => sum + b.allocatedAmount, 0);
  const available = list.reduce((sum, b) => sum + b.availableAmount, 0);

  const percent =
    allocated > 0 ? Math.round(((allocated - available) / allocated) * 100) : 0;

  return (
    <Link className="widget" to="/budgets">
      <h2>
        {year}년 {quarter}분기 예산
      </h2>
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
