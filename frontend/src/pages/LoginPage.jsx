import { useState } from "react";
import { post } from "../api/client";

export default function LoginPage({ onLogin }) {
  const [email, setEmail] = useState(""); // React야, 지금 email이라는 변수는 setEmail에 넣은 값으로
  // 변경될거야. 일단, 처음 값은 빈값이라는 것을 기억해줘. useState자체가 객체이므로 이 객체가 참조하는 주소를
  // 고정시키겠다는 뜻, 참고로 ""자체가 이미 String. 단지 값이 비어있을 뿐이다

  const [password, setPassword] = useState("");
  const [errorMessage, setErrorMessage] = useState("");
  async function handleSubmit(event) {
    event.preventDefault(); // form의 원래 동작(페이지 새로고침)을 막음
    setErrorMessage(""); // 이전 에러 메시지 초기화
    try {
      const me = await post("/api/auth/login", { email, password }); // post는 client.js에 있는 함수
      // {email:email, passowrd:password}의 줄임말
      onLogin(me); // App의 setUser(me)가 실행됨 → 화면이 HomePage로 바뀜
    } catch (error) {
      setErrorMessage(error.message); // error는 client.js가 던진 오류 상자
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
  ); // A && 화면은 A가 있을때만 화면을 보여준다
}
