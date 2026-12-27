/*
 * [폴더] components : 여러 화면이 함께 쓰는 부품
 * [역할] 로그인한 뒤 모든 화면이 함께 쓰는 틀: 위쪽 메뉴 + 알약 + 로그아웃
 */
import { NavLink } from 'react-router';
import StatusIsland from './StatusIsland';

// [역할] 메뉴를 그리고, 그 아래 children 자리에 지금 화면을 넣음
export default function Layout({ user, onLogout, period, onPeriodChange, children }) {
  return (
    <>
      <header className="topbar">
        <strong className="brand">PA-Flow</strong>
        <nav className="menu">
          <NavLink to="/" end>
            홈
          </NavLink>
          <NavLink to="/documents">내 문서</NavLink>
          <NavLink to="/approvals">결재함</NavLink>
          <NavLink to="/budgets">예산 현황</NavLink>
        </nav>
        <StatusIsland period={period} onPeriodChange={onPeriodChange} />
        <div className="topbar-user">
          <span>
            {user.name} · {user.deptName}
          </span>
          <button type="button" className="secondary" onClick={onLogout}>
            로그아웃
          </button>
        </div>
      </header>
      <main className="content">{children}</main>
    </>
  );
}
