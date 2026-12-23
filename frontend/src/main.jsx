import { StrictMode } from "react";
import { createRoot } from "react-dom/client";
import App from "./App.jsx";
import "./styles.css";
import { BrowserRouter } from "react-router";

// 시작점: index.html의 <div id="root">를 찾아 그 안에 App 컴포넌트를 그림 (한 번 쓰고 거의 안 건드리는 파일)
// StrictMode: 개발 중에 실수를 찾아 주는 도우미. 개발할 때만 useEffect를 일부러 두 번 실행함
//   → 개발자 도구 Network에 /api/me가 두 번 보여도 정상
createRoot(document.getElementById("root")).render(
  <StrictMode>
    <BrowserRouter>
      <App />
    </BrowserRouter>
  </StrictMode>,
);
