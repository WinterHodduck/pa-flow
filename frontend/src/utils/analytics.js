/*
 * [폴더] utils : 여러 곳에서 쓰는 작은 도구
 * [역할] GA4에 사용자의 행동을 기록하는 도구. 이름, 금액 같은 정보는 보내지 않음
 */
// [역할] .env.local에 적은 측정 ID. 없으면 기록하지 않음
const GA_ID = import.meta.env.VITE_GA_ID;

window.dataLayer = window.dataLayer ?? [];

// [역할] 구글이 정한 방식으로 보낼 내용을 줄에 쌓음
function gtag() {
  window.dataLayer.push(arguments);
}

if (GA_ID) {
  const script = document.createElement("script");
  script.async = true;
  script.src = `https://www.googletagmanager.com/gtag/js?id=${GA_ID}`;
  document.head.appendChild(script);

  const options = { send_page_view: false };
  if (import.meta.env.DEV) {
    options.debug_mode = true;
  }
  gtag("js", new Date());
  gtag("config", GA_ID, options);
}

// [역할] 이벤트 하나를 기록함
export function trackEvent(name, params = {}) {
  if (import.meta.env.DEV) {
    console.log("[GA4]", name, params);
  }
  if (GA_ID) {
    gtag("event", name, params);
  }
}
