/*
 * [폴더] pages : 주소 하나에 보이는 화면 하나
 * [역할] 내가 쓴 문서 목록 (주소: /documents). 페이지로 나눠 보여 줌
 */
import { useEffect, useState } from "react";
import { get } from "../api/client";
import { formatDateTime } from "../utils/format";
import StatusBadge from "../components/StatusBadge";
import { Link } from "react-router";

// [역할] 문서 목록과 이전·다음 버튼을 그림
export default function DocumentListPage() {
  const [result, setResult] = useState(null);
  const [errorMessage, setErrorMessage] = useState("");
  const [page, setPage] = useState(0);

  // [역할] 페이지 번호가 바뀔 때마다 그 페이지의 문서를 가져옴
  useEffect(() => {
    get(`/api/documents?page=${page}`)
      .then((data) => {
        setResult(data);
      })
      .catch((error) => setErrorMessage(error.message));
  }, [page]);

  if (errorMessage) {
    return <p className="error">{errorMessage}</p>;
  }

  if (!result) {
    return <p className="loading">불러오는 중...</p>;
  }
  return (
    <>
      <div className="page-head">
        <h1>내 문서</h1>
        <Link className="button-link" to="/documents/new">
          새 문서
        </Link>
      </div>
      <p className="muted">전체 {result.totalElements}건</p>
      <div className="table-wrap">
        <table>
          <thead>
            <tr>
              <th>번호</th>
              <th>제목</th>
              <th>상태</th>
              <th>작성일시</th>
            </tr>
          </thead>
          <tbody>
            {result.content.map((document) => (
              <tr key={document.id}>
                <td>{document.id}</td>
                <td>
                  <Link to={`/documents/${document.id}`}>{document.title}</Link>
                </td>
                <td>
                  <StatusBadge status={document.status} />
                </td>
                <td>{formatDateTime(document.createdAt)}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
      <div className="pager">
        <button
          type="button"
          className="secondary"
          disabled={result.first}
          onClick={() => setPage(page - 1)}
        >
          이전
        </button>
        <span>
          {page + 1} / {result.totalPages}
        </span>
        <button
          type="button"
          className="secondary"
          disabled={result.last}
          onClick={() => setPage(page + 1)}
        >
          다음
        </button>
      </div>
    </>
  );
}
