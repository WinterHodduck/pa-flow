/*
 * [폴더] src : 화면의 시작점
 * [역할] 가장 바깥 컴포넌트. 로그인한 사람과 고른 분기를 기억하고, 주소에 맞는 화면을 보여 줌
 */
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

// [역할] 로그인 전이면 로그인 화면, 로그인했으면 메뉴와 화면을 보여 줌
export default function App() {

  const [user, setUser] = useState(null);
  const [period, setPeriod] = useState({ year: 2026, quarter: 4 });
  const shownLocation = useSlideLocation();
  const [loading, setLoading] = useState(true);

  // [역할] 처음 나타날 때 한 번: 서버에 "나는 누구?"를 물어 로그인 상태를 되살림
  useEffect(() => {
    get("/api/me")
      .then((me) => setUser(me))
      .catch(() => setUser(null))
      .finally(() => setLoading(false));
  }, []);

  // [역할] 로그아웃하고 로그인 화면으로 돌아감
  async function handleLogout() {
    await post("/api/auth/logout");
    setUser(null);
  }

  if (loading) {

    return <p className="loading">불러오는 중...</p>;
  }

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
        <Route
          path="/budgets"
          element={<BudgetPage period={period} onPeriodChange={setPeriod} />}
        />
      </Routes>
    </Layout>
  );
}
