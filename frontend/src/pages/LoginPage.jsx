import { useState } from 'react';
import { post } from '../api/client.js';

// props: 부모(App)가 넘겨준 값. { onLogin }은 props 상자에서 onLogin만 바로 꺼내는 문법(구조 분해)
export default function LoginPage({ onLogin }) {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [errorMessage, setErrorMessage] = useState('');
  const [submitting, setSubmitting] = useState(false); // 요청을 보내는 중인가?

  // 로그인 버튼을 누르거나 Enter를 치면 실행
  async function handleSubmit(event) {
    event.preventDefault(); // form의 기본 동작(페이지 새로고침)을 막음
    setErrorMessage(''); // 이전 오류 지우기
    setSubmitting(true);
    try {
      const me = await post('/api/auth/login', { email, password }); // { email: email, ... }의 줄임
      onLogin(me); // App의 setUser(me)가 실행됨 → 화면이 HomePage로 바뀜
    } catch (error) {
      setErrorMessage(error.message); // 서버가 보낸 메시지를 그대로 보여 줌
      setSubmitting(false);
    }
  }

  return (
    <main className="login">
      <form className="login-card" onSubmit={handleSubmit}>
        <h1>PA-Flow</h1>
        <p className="muted">사내 지출결의와 예산을 한곳에서</p>

        {/* value + onChange: 입력창의 값을 state가 가짐. 글자를 칠 때마다 state가 바뀌고 화면도 바뀜 */}
        <label htmlFor="email">이메일</label>
        <input
          id="email"
          type="email"
          autoComplete="username"
          required
          value={email}
          onChange={(event) => setEmail(event.target.value)}
        />

        <label htmlFor="password">비밀번호</label>
        <input
          id="password"
          type="password"
          autoComplete="current-password"
          required
          value={password}
          onChange={(event) => setPassword(event.target.value)}
        />

        {/* 조건 && 화면: 앞이 참일 때만 뒤를 그림. 오류가 없으면('') 아무것도 안 나옴 */}
        {errorMessage && (
          <p className="error" role="alert">
            {errorMessage}
          </p>
        )}

        {/* 보내는 중에는 버튼을 잠가 더블클릭을 막음 (서버의 @Version은 마지막 방어선) */}
        <button type="submit" disabled={submitting}>
          {submitting ? '로그인 중...' : '로그인'}
        </button>
      </form>
    </main>
  );
}
