import { useEffect, useState } from "react";
import { get, post } from "./api/client.js";
import HomePage from "./pages/HomePage.jsx";
import LoginPage from "./pages/LoginPage.jsx";
import { Route, Routes } from "react-router";
import Layout from "./components/Layout";
import PendingPage from "./pages/PendingPage";
import DocumentListPage from "./pages/DocumentListPage.jsx";

// 가장 바깥 컴포넌트: "로그인했나?"를 기억하고, 어떤 화면을 보여 줄지 고름
export default function App() {
  // state(상태): 컴포넌트가 기억하는 값. set...으로 바꾸면 React가 화면을 다시 그림
  // [현재 값, 바꾸는 함수] = useState(처음 값)
  const [user, setUser] = useState(null); // 로그인한 사람 정보. null이면 로그인 전
  const [loading, setLoading] = useState(true); // 로그인 여부를 확인하는 중인가?

  // useEffect(할 일, []): 화면이 처음 나타날 때 한 번 실행
  // 새로고침하면 state는 사라지지만 세션 쿠키는 남아 있음 → 서버에 "나 누구야?"를 물어 복구
  useEffect(() => {
    get("/api/me")
      .then((me) => setUser(me)) // 성공: 이미 로그인된 상태
      .catch(() => setUser(null)) // 실패: 로그인 전 (정상적인 상황)
      .finally(() => setLoading(false)); // 성공이든 실패든 false
    // 로그인 성공을 했거나 실패를 했다면 결과값이 이미 나왔다는 의미
    // 따라서, !user = false 이므로 맨 밑 return 실행
    // 반면, 성공 혹은 실패 어떠한 값도 나오기 전에는 loading값이 아직 true 이므로 첫번째 if문 실행
    // 그래서 로그인 중 화면에 "불러오는중..." 문구가 보임
  }, []);

  async function handleLogout() {
    await post("/api/auth/logout");
    setUser(null); // state가 바뀜 → React가 다시 그림 → 로그인 화면이 나옴
  }

  if (loading) {
    return <p className="loading">불러오는 중...</p>;
  }

  // 로그인 전이면 로그인 화면. onLogin으로 "성공하면 이 함수를 불러 줘"를 넘김 (props)
  if (!user) {
    return <LoginPage onLogin={setUser} />;
  }

  return (
    <Layout user={user} onLogout={handleLogout}>
      <Routes>
        <Route path="/" element={<HomePage user={user} />} />
        <Route path="/approvals" element={<PendingPage />} />
        <Route path="/documents" element={<DocumentListPage />} />
      </Routes>
    </Layout>
  );
}
