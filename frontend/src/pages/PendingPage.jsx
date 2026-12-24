import { useEffect, useState } from 'react';
import { Link } from 'react-router';
import { get } from '../api/client.js';
import { formatDateTime } from '../utils/format.js';

// 결재함: 지금 "내 차례"인 문서 목록. DocumentListPage와 같은 모양이고 페이지 나누기만 없음
export default function PendingPage() {
  const [approvals, setApprovals] = useState(null); // null = 아직 답이 안 옴, [] = 답이 왔는데 비어 있음
  const [errorMessage, setErrorMessage] = useState('');

  useEffect(() => {
    get('/api/approvals/pending') // 이 API는 PageResponse가 아니라 배열을 바로 돌려줌
      .then((data) => setApprovals(data))
      .catch((error) => setErrorMessage(error.message));
  }, []);

  if (errorMessage) {
    return <p className="error">{errorMessage}</p>;
  }
  if (!approvals) {
    return <p className="loading">불러오는 중...</p>;
  }

  return (
    <>
      <h1>결재함</h1>
      <p className="muted">내가 결재할 차례인 문서 {approvals.length}건</p>
      {approvals.length === 0 ? (
        <p className="empty">결재할 문서가 없습니다</p>
      ) : (
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>문서번호</th>
                <th>제목</th>
                <th>기안자</th>
                <th>결재 단계</th>
                <th>상신일시</th>
              </tr>
            </thead>
            <tbody>
              {approvals.map((approval) => (
                <tr key={approval.documentId}>
                  <td>{approval.documentNo}</td>
                  <td>
                    <Link to={`/documents/${approval.documentId}`}>{approval.title}</Link>
                  </td>
                  <td>{approval.drafterName}</td>
                  <td>{approval.stepNo}차</td>
                  <td>{formatDateTime(approval.submittedAt)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </>
  );
}
