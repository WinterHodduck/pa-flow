import { Link } from "react-router";

// 독에 놓을 아이콘 목록. 하나 늘리려면 여기에 한 묶음만 추가하면 됨
// icon: SVG(선으로 그리는 그림)의 선 좌표. 외우거나 직접 쓸 필요 없음
const APPS = [
  { to: "/documents/new", label: "새 문서", color: "ice", icon: "M12 5v14M5 12h14" },
  { to: "/documents", label: "내 문서", color: "sky", icon: "M7 3h7l5 5v13H7zM14 3v5h5M10 13h6M10 17h6" },
  { to: "/approvals", label: "결재함", color: "navy", icon: "M4 13l3-8h10l3 8v6H4zM4 13h5l1 3h4l1-3h5" },
  { to: "/budgets", label: "예산 현황", color: "teal", icon: "M5 20v-7M12 20V4M19 20v-11" },
];

// 화면 아래의 앱 아이콘 줄
// pendingCount: 결재할 문서 수. 결재함 아이콘에 숫자 배지로 표시
export default function Dock({ pendingCount }) {
  return (
    <nav className="dock" aria-label="바로가기">
      {APPS.map((app) => (
        <Link key={app.to} to={app.to}>
          <span className={`dock-icon dock-${app.color}`}>
            <svg viewBox="0 0 24 24" aria-hidden="true">
              <path d={app.icon} />
            </svg>
            {/* 조건 && 화면: 조건이 참일 때만 그림 */}
            {app.to === "/approvals" && pendingCount > 0 && (
              <b className="dock-badge">{pendingCount}</b>
            )}
          </span>
          {app.label}
        </Link>
      ))}
    </nav>
  );
}
