/*
 * [폴더] components : 여러 화면이 함께 쓰는 부품
 * [역할] 문서 상태를 색깔 있는 작은 표시로 보여 줌
 */
// [역할] 서버의 영어 상태 → 화면에 보일 한국어
const LABELS = {
  DRAFT: '작성 중',
  PENDING: '결재 중',
  APPROVED: '승인',
  REJECTED: '반려',
  CANCELED: '회수',
  WAITING: '대기',
  SKIPPED: '생략',
};

// [역할] 상태에 맞는 글자와 색으로 표시를 그림
export default function StatusBadge({ status }) {
  return <span className={`badge badge-${status.toLowerCase()}`}>{LABELS[status]}</span>;
}
