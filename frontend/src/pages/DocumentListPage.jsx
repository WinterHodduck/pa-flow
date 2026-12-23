import { useEffect, useState } from "react";
import { get } from "../api/client";
import { formatDateTime } from "../utils/format";
import StatusBadge from "../components/StatusBadge";

export default function DocumentListPage() {
  const [result, setResult] = useState(null);
  const [errorMessage, setErrorMessage] = useState("");
  const [page, setPage] = useState(0);

  useEffect(() => {
    get(`/api/documents?page=${page}`)
      .then((data) => {
        console.log(data);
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
      <h1>내 문서</h1>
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
                <td>{document.title}</td>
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
