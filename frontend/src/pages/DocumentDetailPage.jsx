import { useEffect, useState } from "react";
import { useLocation, useParams } from "react-router";
import { get, post } from "../api/client";
import { formatDateTime, formatMoney } from "../utils/format";
import StatusBadge from "../components/StatusBadge";

// 문서 상세 화면 (주소: /documents/문서번호). 상신·회수·승인·반려를 모두 여기서 함
// ★ 1 ~ ★ 4 자리에 직접 코드를 씁니다. return 안의 화면은 완성되어 있습니다.
export default function DocumentDetailPage({ user }) {
  // 주소에서 문서 번호 꺼내기. /documents/184 → id는 "184"
  const { id } = useParams();

  // 작성 화면이 이동하면서 건네준 오류 메시지가 있으면 처음 값으로 사용, 없으면 ""
  // ?. : 앞의 값이 없으면 멈추고 undefined / ?? : 앞의 값이 없으면(null, undefined) 뒤의 값
  const location = useLocation();
  const [errorMessage, setErrorMessage] = useState(
    location.state?.errorMessage ?? "",
  );

  // ★ 1: state 세 개 (detail, opinion, processing)
  const [detail, setDetail] = useState(null);
  const [opinion, setOpinion] = useState("");
  const [processing, setProcessing] = useState(false);

  // ★ 2: 문서 상세 가져오기 (useEffect)
  useEffect(() => {
    get(`/api/documents/${id}`)
      .then((data) => setDetail(data))
      .catch((error) => setErrorMessage(error.message));
  }, [id]);

  // 버튼 네 개가 함께 쓰는 함수
  // action: "submit" | "cancel" | "approve" | "reject" (주소의 마지막 단어)
  // body: 함께 보낼 값. 상신·회수는 없음
  async function handleAction(action, body) {
    // ★ 4: 요청 보내고, 돌려받은 최신 문서로 화면 바꾸기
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

  // 아직 문서가 없음: 오류가 있으면 오류를, 없으면 "불러오는 중"
  if (!detail) {
    return errorMessage ? (
      <p className="error">{errorMessage}</p>
    ) : (
      <p className="loading">불러오는 중...</p>
    );
  }

  const doc = detail.document; // 문서 정보
  const lines = detail.lines; // 결재선 (배열)

  // ★ 3: 어떤 버튼을 보여 줄지 정하기 (아래 false 세 개를 바꾸기)
  // some: 하나라도 맞으면 true 자바의 anyMatch와 같음
  const anyApproved = lines.some((line) => line.status === "APPROVED");
  const isDrafter = doc.drafterId === user.employeeId;
  const canSubmit = isDrafter && doc.status === "DRAFT"; // 상신할 수 있나
  const canCancel = isDrafter && doc.status === "PENDING" && !anyApproved; // 회수할 수 있나
  const isMyTurn = lines.some(
    (line) => line.status === "PENDING" && line.approverId === user.employeeId,
  ); // 내가 결재할 차례인가

  // ===== 여기부터는 화면. 고치지 않아도 됩니다 =====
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

      {/* 작성 중인 문서는 아직 결재선이 없어서 이 표를 숨김 */}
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
