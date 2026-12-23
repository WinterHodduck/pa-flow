// 서버가 보내는 상태 이름(영어) → 화면에 보일 한국어
// 객체를 사전처럼 사용: LABELS['PENDING'] → '결재 중'
const LABELS = {
  DRAFT: '작성 중',
  PENDING: '결재 중',
  APPROVED: '승인',
  REJECTED: '반려',
  CANCELED: '회수',
  WAITING: '대기',
  SKIPPED: '생략',
};

// 사용법: <StatusBadge status="PENDING" />
export default function StatusBadge({ status }) {
  return <span className={`badge badge-${status.toLowerCase()}`}>{LABELS[status]}</span>;
}
