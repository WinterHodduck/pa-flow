/*
 * [폴더] pages : 주소 하나에 보이는 화면 하나
 * [역할] 결재함 (주소: /approvals). 지금 내가 결재할 차례인 문서 목록
 */
import { useEffect, useState } from 'react';
import { Link } from 'react-router';
import { get } from '../api/client.js';
import { formatDateTime } from '../utils/format.js';

// [역할] 결재할 문서 목록을 그림
export default function PendingPage() {
  const [approvals, setApprovals] = useState(null);
  const [errorMessage, setErrorMessage] = useState('');

  // [역할] 처음 나타날 때 한 번: 결재할 문서를 가져옴
  useEffect(() => {
    get('/api/approvals/pending')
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
