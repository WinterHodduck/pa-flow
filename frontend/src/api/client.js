/*
 * [폴더] api : 백엔드에 요청을 보내는 곳
 * [역할] 모든 화면이 백엔드에 요청할 때 거치는 창구. JSON 변환, CSRF 토큰, 오류 처리를 한 곳에서 함
 */
// [역할] 쿠키에서 이름이 같은 값을 꺼냄. 없으면 undefined
function getCookie(name) {
  return document.cookie
    .split('; ')
    .find((row) => row.startsWith(`${name}=`))
    ?.split('=')[1];
}

// [역할] 실제로 요청을 보냄. 실패하면 오류를 던지고, 무언가 바꾸는 요청이 성공하면 "바뀌었음" 신호를 보냄
async function request(method, path, body) {
  const headers = {};

  if (method !== 'GET') {

    if (!getCookie('XSRF-TOKEN')) {
      await fetch('/api/me');
    }

    headers['X-XSRF-TOKEN'] = getCookie('XSRF-TOKEN');
    headers['Content-Type'] = 'application/json';
  }

  const response = await fetch(path, {
    method,
    headers,

    body: body ? JSON.stringify(body) : undefined,
  });

  if (response.status === 204) {
    return null;
  }

  const data = await response.json().catch(() => null);

  if (!response.ok) {

    const error = new Error(data?.message ?? '서버에 연결할 수 없습니다. 서버가 켜져 있는지 확인해주세요');
    error.status = response.status;
    error.code = data?.code;
    throw error;
  }

  if (method !== 'GET') {
    window.dispatchEvent(new Event('paflow:changed'));
  }
  return data;
}

// [역할] 조회 요청
export const get = (path) => request('GET', path);
// [역할] 바꾸는 요청 (작성, 상신, 승인 등)
export const post = (path, body) => request('POST', path, body);
