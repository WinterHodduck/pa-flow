/*
 * [폴더] pages : 주소 하나에 보이는 화면 하나
 * [역할] 문서 상세 화면 (주소: /documents/문서번호). 상신, 회수, 승인, 반려를 여기서 함
 */
import { useEffect, useState } from "react";
import { useLocation, useParams } from "react-router";
import { get, post } from "../api/client";
import { formatDateTime, formatMoney } from "../utils/format";
import StatusBadge from "../components/StatusBadge";

// [역할] 문서와 결재선을 그리고, 지금 이 사람이 할 수 있는 버튼만 보여 줌
export default function DocumentDetailPage({ user }) {

  const { id } = useParams();

  const location = useLocation();
  const [errorMessage, setErrorMessage] = useState(
    location.state?.errorMessage ?? "",
  );

  const [detail, setDetail] = useState(null);
  const [opinion, setOpinion] = useState("");
  const [processing, setProcessing] = useState(false);

  // [역할] 문서 번호가 바뀔 때마다 그 문서를 가져옴
  useEffect(() => {
    get(`/api/documents/${id}`)
      .then((data) => setDetail(data))
      .catch((error) => setErrorMessage(error.message));
  }, [id]);

  // [역할] 버튼 네 개가 함께 씀. 요청을 보내고, 받은 최신 문서로 화면을 바꿈
  async function handleAction(action, body) {

    setErrorMessage("");
    setProcessing(true);
    try {
      const updated = await post(`/api/documents/${id}/${action}`, body);
      setDetail(updated);
      setOpinion("");
    } catch (error) {
      setErrorMessage(error.message);
    } finally {
      setProcessing(false);
    }
  }

  if (!detail) {
    return errorMessage ? (
      <p className="error">{errorMessage}</p>
    ) : (
      <p className="loading">불러오는 중...</p>
    );
  }

  const doc = detail.document;
  const lines = detail.lines;

  const anyApproved = lines.some((line) => line.status === "APPROVED");
  const isDrafter = doc.drafterId === user.employeeId;
  const canSubmit = isDrafter && doc.status === "DRAFT";
  const canCancel = isDrafter && doc.status === "PENDING" && !anyApproved;
  const isMyTurn = lines.some(
    (line) => line.status === "PENDING" && line.approverId === user.employeeId,
  );

  return (
    <>
      <div className="page-head">
        <h1>{doc.title}</h1>
        <StatusBadge status={doc.status} />
      </div>
      <p className="muted">{doc.documentNo}</p>

      <section className="detail-card">
        <h2>지출 내역</h2>
        <dl className="detail-list">
          <dt>기안자</dt>
          <dd>{doc.drafterName}</dd>
          <dt>금액</dt>
          <dd>{formatMoney(doc.amount)}</dd>
          <dt>지출일</dt>
          <dd>{doc.expenseDate}</dd>
          <dt>목적</dt>
          <dd>{doc.purpose}</dd>
          <dt>작성일시</dt>
          <dd>{formatDateTime(doc.createdAt)}</dd>
        </dl>
      </section>

      {lines.length > 0 && (
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>순서</th>
                <th>결재자</th>
                <th>상태</th>
                <th>처리일시</th>
                <th>의견</th>
              </tr>
            </thead>
            <tbody>
              {lines.map((line) => (
                <tr key={line.lineId}>
                  <td>{line.stepNo}차</td>
                  <td>{line.approverName}</td>
                  <td>
                    <StatusBadge status={line.status} />
                  </td>
                  <td>{formatDateTime(line.actedAt)}</td>
                  <td className="wrap">{line.opinion ?? "-"}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {errorMessage && (
        <p className="error" role="alert">
          {errorMessage}
        </p>
      )}

      {canSubmit && (
        <div className="form-actions">
          <button
            type="button"
            disabled={processing}
            onClick={() => handleAction("submit")}
          >
            상신
          </button>
        </div>
      )}

      {canCancel && (
        <div className="form-actions">
          <button
            type="button"
            className="secondary"
            disabled={processing}
            onClick={() => handleAction("cancel")}
          >
            회수
          </button>
        </div>
      )}

      {isMyTurn && (
        <section className="form-card">
          <label htmlFor="opinion">의견 (반려할 때는 꼭 입력)</label>
          <textarea
            id="opinion"
            maxLength={200}
            value={opinion}
            onChange={(event) => setOpinion(event.target.value)}
          />
          <div className="form-actions">
            <button
              type="button"
              className="secondary"
              disabled={processing}
              onClick={() => handleAction("reject", { opinion })}
            >
              반려
            </button>
            <button
              type="button"
              disabled={processing}
              onClick={() => handleAction("approve", { opinion })}
            >
              승인
            </button>
          </div>
        </section>
      )}
    </>
  );
}
