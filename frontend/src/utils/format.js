/*
 * [폴더] utils : 여러 곳에서 쓰는 작은 도구
 * [역할] 날짜와 금액을 보기 좋은 글자로 바꾸는 도구
 */
// [역할] 날짜와 시각을 분까지만 보여 줌. 값이 없으면 "-"
export function formatDateTime(value) {
  if (!value) {
    return '-';
  }
  return value.slice(0, 16).replace('T', ' ');
}

// [역할] 금액에 쉼표와 "원"을 붙임
export function formatMoney(value) {
  return `${value.toLocaleString('ko-KR')}원`;
}
