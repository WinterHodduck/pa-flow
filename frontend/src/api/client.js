// ============================================================
// 백엔드에 요청을 보내는 창구. 모든 화면은 fetch를 직접 쓰지 않고 이 파일의 함수를 부름
// 여기서 한 번에 처리하는 것: ① JSON 변환 ② CSRF 토큰 ③ 오류 응답
// (pa.sh가 해 주던 일을 자바스크립트로 옮긴 것)
// ============================================================

// 쿠키 문자열("a=1; XSRF-TOKEN=abc")에서 이름이 name인 값만 꺼냄. 없으면 undefined
function getCookie(name) {
  return document.cookie
    .split('; ')
    .find((row) => row.startsWith(`${name}=`)) // 백틱(`) 문자열: ${ } 안에 변수를 끼워 넣음
    ?.split('=')[1]; // ?. : 앞의 값이 없으면 멈추고 undefined (오류 안 남)
}

// 실제로 요청을 보내는 함수. 바깥에서는 아래의 get, post만 씀
// async 함수: 안에서 await(기다리기)를 쓸 수 있는 함수
async function request(method, path, body) {
  const headers = {};

  if (method !== 'GET') {
    // 처음 접속했거나 방금 로그아웃해서 토큰 쿠키가 없으면, 조회 요청을 한 번 보내 새로 받음
    if (!getCookie('XSRF-TOKEN')) {
      await fetch('/api/me');
    }
    // 4단계의 CSRF 규칙: 쿠키의 값을 꺼내 헤더에도 넣어 보냄
    headers['X-XSRF-TOKEN'] = getCookie('XSRF-TOKEN');
    headers['Content-Type'] = 'application/json';
  }

  // await: 서버의 응답이 올 때까지 기다렸다가 다음 줄로 감
  const response = await fetch(path, {
    method,
    headers,
    // JSON.stringify: 자바스크립트 객체 → JSON 글자. (서버의 @RequestBody가 받음)
    body: body ? JSON.stringify(body) : undefined,
  });

  // 204(로그아웃 등)는 본문이 비어 있음
  if (response.status === 204) {
    return null;
  }

  // JSON이 아닌 응답이면(예: Spring 서버가 꺼져 있을 때) null
  const data = await response.json().catch(() => null);

  // 주의: fetch는 401, 409, 500이 와도 예외를 던지지 않음 → response.ok(200번대인가)를 직접 확인
  if (!response.ok) {
    // GlobalExceptionHandler가 보낸 {status, code, message}를 오류 객체에 옮겨 담음
    const error = new Error(data?.message ?? '서버에 연결할 수 없습니다. 서버가 켜져 있는지 확인해주세요');
    error.status = response.status;
    error.code = data?.code;
    throw error; // 자바와 같음: 부른 쪽의 catch로 감
  }

  // 작성·상신·승인처럼 무언가 바꾸는 요청이 성공하면 "바뀌었음" 신호를 보냄 → StatusIsland가 듣고 숫자를 새로 가져옴
  if (method !== 'GET') {
    window.dispatchEvent(new Event('paflow:changed'));
  }
  return data;
}

// export: 다른 파일에서 import해서 쓸 수 있게 공개 (자바의 public과 비슷)
export const get = (path) => request('GET', path);
export const post = (path, body) => request('POST', path, body);
