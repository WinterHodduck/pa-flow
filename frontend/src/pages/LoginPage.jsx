/*
 * [폴더] pages : 주소 하나에 보이는 화면 하나
 * [역할] 로그인 화면
 */
import { useState } from "react";
import { post } from "../api/client";

// [역할] 이메일과 비밀번호를 기억하고 입력 칸을 그림
export default function LoginPage({ onLogin }) {
  const [email, setEmail] = useState("");

  const [password, setPassword] = useState("");
  const [errorMessage, setErrorMessage] = useState("");
  // [역할] 로그인 버튼을 누르면 실행. 성공하면 App에 알리고, 실패하면 오류를 보여 줌
  async function handleSubmit(event) {
    event.preventDefault();
    setErrorMessage("");
    try {
      const me = await post("/api/auth/login", { email, password });

      onLogin(me);
    } catch (error) {
      setErrorMessage(error.message);
    }
  }

  return (
    <main className="login">
      <form className="login-card" onSubmit={handleSubmit}>
        <h1>PA-Flow</h1>
        <label htmlFor="email">이메일</label>
        <input
          id="email"
          type="email"
          value={email}
          onChange={(event) => setEmail(event.target.value)}
        />
        <label htmlFor="password">비밀번호</label>
        <input
          id="password"
          type="password"
          value={password}
          onChange={(event) => setPassword(event.target.value)}
        />
        {errorMessage && <p className="error">{errorMessage}</p>}
        <button type="submit">로그인</button>
      </form>
    </main>
  );
}
