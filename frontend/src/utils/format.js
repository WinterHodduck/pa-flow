// "2026-12-23T10:21:12.345" → "2026-12-23 10:21"  (값이 없으면 "-")
export function formatDateTime(value) {
  if (!value) {
    return '-';
  }
  return value.slice(0, 16).replace('T', ' '); // 앞에서 16글자만 자르고, 가운데 T를 띄어쓰기로
}

// 350000 → "350,000원"  (toLocaleString: 세 자리마다 쉼표를 찍어 줌)
export function formatMoney(value) {
  return `${value.toLocaleString('ko-KR')}원`;
}
