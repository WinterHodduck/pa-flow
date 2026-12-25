// ============================================================
// GA4(구글 애널리틱스)에 사용자의 행동을 보내는 창구
// 화면은 구글의 함수를 직접 부르지 않고 이 파일의 trackEvent만 부름 (api/client.js와 같은 생각)
// 보내지 않는 것: 이름, 이메일, 제목, 금액, 목적 (개인 정보와 업무 정보)
// ============================================================

// .env.local 파일에 적은 측정 ID(G-로 시작)를 읽음. 파일이 없으면 undefined
const GA_ID = import.meta.env.VITE_GA_ID;

// dataLayer: 구글에 보낼 내용을 쌓아 두는 줄(대기열). 구글 스크립트가 하나씩 꺼내서 보냄
window.dataLayer = window.dataLayer ?? [];

// 구글이 정해 준 모양 그대로 써야 하는 함수. arguments = 이 함수가 받은 인자 전부
function gtag() {
  window.dataLayer.push(arguments);
}

// 측정 ID가 있을 때만 구글 스크립트를 불러옴 (이 파일이 처음 import될 때 한 번 실행)
if (GA_ID) {
  const script = document.createElement("script");
  script.async = true; // 화면이 그려지는 것을 막지 않고 따로 불러옴
  script.src = `https://www.googletagmanager.com/gtag/js?id=${GA_ID}`;
  document.head.appendChild(script);

  const options = { send_page_view: false }; // 화면 조회는 보내지 않고, 우리가 정한 이벤트만 보냄
  if (import.meta.env.DEV) {
    options.debug_mode = true; // 개발 중(npm run dev)에만 GA4의 DebugView에 바로 보이게 함
  }
  gtag("js", new Date());
  gtag("config", GA_ID, options);
}

// 이벤트 하나를 보냄. 예: trackEvent("expense_submit")
// params = {} : 두 번째 값을 안 주면 빈 객체를 씀 (기본값)
export function trackEvent(name, params = {}) {
  if (import.meta.env.DEV) {
    console.log("[GA4]", name, params); // 개발 중에는 Console에서도 확인
  }
  if (GA_ID) {
    gtag("event", name, params);
  }
}
