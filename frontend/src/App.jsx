import { useEffect, useState } from "react";
import { get, post } from "./api/client.js";
import HomePage from "./pages/HomePage.jsx";
import LoginPage from "./pages/LoginPage.jsx";
import { Route, Routes } from "react-router";
import Layout from "./components/Layout";
import PendingPage from "./pages/PendingPage";
import DocumentListPage from "./pages/DocumentListPage.jsx";
import DocumentFormPage from "./pages/DocumentFormPage.jsx";
import DocumentDetailPage from "./pages/DocumentDetailPage.jsx";
import BudgetPage from "./pages/BudgetPage.jsx";
import { useSlideLocation } from "./utils/useSlideLocation";

// 가장 바깥 컴포넌트: "로그인했나?"를 기억하고, 어떤 화면을 보여 줄지 고름
export default function App() {
  // state(상태): 컴포넌트가 기억하는 값. set...으로 바꾸면 React가 화면을 다시 그림
  // [현재 값, 바꾸는 함수] = useState(처음 값)
  const [user, setUser] = useState(null); // 로그인한 사람 정보. null이면 로그인 전
  const [period, setPeriod] = useState({ year: 2026, quarter: 4 }); // 알약과 홈 위젯이 함께 쓰는 연도와 분기
  const shownLocation = useSlideLocation();
  const [loading, setLoading] = useState(true); // 로그인 여부를 확인하는 중인가?

  // useEffect(할 일, []): 화면이 처음 나타날 때 한 번 실행
  // 새로고침하면 state는 사라지지만 세션 쿠키는 남아 있음 → 서버에 "나 누구야?"를 물어 복구
  useEffect(() => {
    get("/api/me")
      .then((me) => setUser(me)) // 성공: user 에정보가 있음 -> !user = false -> 맨 밑 return
      .catch(() => setUser(null)) // 실패: user = null -> !user = true -> LoginPage
      .finally(() => setLoading(false)); // 성공이든 실패든 false
  }, []);

  async function handleLogout() {
    await post("/api/auth/logout");
    setUser(null); // state가 바뀜 → React가 다시 그림 → 로그인 화면이 나옴
  }

  if (loading) {
    // 답이 오기전 loading은 true, 따라서 아래 return 실행
    return <p className="loading">불러오는 중...</p>;
  }

  // 로그인 전이면 로그인 화면. onLogin으로 "성공하면 이 함수를 불러 줘"를 넘김 (props)
  if (!user) {
    return <LoginPage onLogin={setUser} />;
  }

  return (
    <Layout
      user={user}
      onLogout={handleLogout}
      period={period}
      onPeriodChange={setPeriod}
    >
      <Routes location={shownLocation}>
        <Route path="/" element={<HomePage user={user} period={period} />} />
        <Route path="/approvals" element={<PendingPage />} />
        <Route path="/documents" element={<DocumentListPage />} />
        <Route path="/documents/new" element={<DocumentFormPage />} />
        <Route
          path="/documents/:id"
          element={<DocumentDetailPage user={user} />}
        />
        {/*:id = 여기에는 아무 값이나 올 수 있고, 그 값을 id라 부르겠다 */}
        {/*Spring의 @GetMapping("/{id}")와 같은 역할 */}
        <Route
          path="/budgets"
          element={<BudgetPage period={period} onPeriodChange={setPeriod} />}
        />
      </Routes>
    </Layout>
  );
}
