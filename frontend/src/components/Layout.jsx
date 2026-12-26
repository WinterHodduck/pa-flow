import { NavLink } from 'react-router';
import StatusIsland from './StatusIsland';

// 로그인한 뒤 모든 화면이 함께 쓰는 틀: 위쪽 막대 + 메뉴
// children: <Layout> 와 </Layout> 사이에 넣은 화면. 주소에 따라 이 자리만 바뀜
// period, onPeriodChange: 여기서 쓰지 않고 StatusIsland로 그대로 넘겨줌
export default function Layout({ user, onLogout, period, onPeriodChange, children }) {
  return (
    <>
      <header className="topbar">
        <strong className="brand">PA-Flow</strong>
        {/* NavLink: 누르면 새로고침 없이 주소만 바꾸는 링크. 지금 보고 있는 메뉴에는 active 표시가 붙음 */}
        <nav className="menu">
          {/* end: 주소가 정확히 "/"일 때만 active (없으면 모든 주소가 /로 시작해서 항상 켜짐) */}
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
