#!/bin/bash
# ============================================================
# 6-3 실험: 같은 예산을 쓰는 문서 10개를 "동시에" 상신
# 사용법 (pa-flow 폴더의 Git Bash / 터미널에서):
#   ./http/exp-6-3.sh        → 예산 45번으로 실험
# 확인하는 것:
#   ① 응답이 200(성공) 또는 409(충돌)뿐인가? 500이 있으면 실패
#   ② 늘어난 예약액 = 성공한 개수 x 1000원 인가? (숫자가 틀어지지 않았는지)
# 주의: 실행할 때마다 1000원짜리 문서가 10개 생김 (끝나면 성공한 문서는 자동으로 회수)
# ============================================================

DIR="$(cd "$(dirname "$0")" && pwd)"
PA="$DIR/pa.sh"
HOST="http://127.0.0.1:8080"                 # pa.sh와 같은 주소
JAR="${TMPDIR:-/tmp}/paflow-cookies.txt"     # pa.sh가 쓰는 쿠키 파일
BUDGET="${1:-45}"
COUNT=10
AMOUNT=1000

field() { echo "$1" | grep -o "\"$2\":[0-9]*" | head -1 | cut -d: -f2; }
reserved() { field "$("$PA" GET "/api/budgets/$BUDGET")" reservedAmount; }

"$PA" login web.staff1@example.com > /dev/null

# 1) 문서 10개를 미리 작성 (아직 DRAFT)
IDS=()
URLS=()
for ((i = 1; i <= COUNT; i++)); do
    OUT=$("$PA" POST /api/documents "{\"title\":\"exp-6-3 $i\",\"budgetId\":$BUDGET,\"amount\":$AMOUNT,\"purpose\":\"6-3 test\",\"expenseDate\":\"2026-12-23\"}")
    ID=$(field "$OUT" id)
    if [ -z "$ID" ]; then echo "문서를 만들지 못했어요: $OUT"; exit 1; fi
    IDS+=("$ID")
    URLS+=("$HOST/api/documents/$ID/submit")
done
echo "문서 $COUNT 개 작성 완료: ${IDS[*]}"

BEFORE=$(reserved)
TOKEN=$(awk -F'\t' '$6 == "XSRF-TOKEN" { print $7 }' "$JAR")

# 2) 10개를 동시에 상신. --parallel: curl 하나가 여러 요청을 한꺼번에 보냄
RESULT=$(curl -s --parallel --parallel-immediate --parallel-max "$COUNT" -b "$JAR" \
    -X POST -H "X-XSRF-TOKEN: $TOKEN" -w "\nSTATUS=%{http_code}\n" "${URLS[@]}")

OK=$(echo "$RESULT" | grep -c "STATUS=200")
CONFLICT=$(echo "$RESULT" | grep -c "STATUS=409")
OTHER=$((COUNT - OK - CONFLICT))
AFTER=$(reserved)
DIFF=$((AFTER - BEFORE))

echo ""
echo "성공(200): $OK 개 / 충돌(409): $CONFLICT 개 / 그 외(500 등): $OTHER 개"
echo "예약액 변화: $DIFF 원 (기대: 성공 $OK 개 x $AMOUNT = $((OK * AMOUNT)) 원)"
echo ""

[ "$OTHER" -eq 0 ] && echo "✅ PASS  ① 500 없음" || echo "❌ FAIL  ① 200·409가 아닌 응답이 있음 → 서버 로그 확인"
[ "$DIFF" -eq $((OK * AMOUNT)) ] && echo "✅ PASS  ② 예약액이 성공한 개수와 정확히 일치" || echo "❌ FAIL  ② 예약액이 맞지 않음"
if [ "$CONFLICT" -gt 0 ]; then
    echo "✅ PASS  ③ 충돌이 실제로 일어났고 409로 응답함"
    echo "         $(echo "$RESULT" | grep -o '{"status":409[^}]*}' | head -1)"
else
    echo "➖ 확인 못 함  ③ 이번에는 우연히 충돌이 없었음 → 한 번 더 실행해 보세요"
fi

# 3) 정리: 상신된 문서를 회수해서 예약액을 되돌림
for ID in "${IDS[@]}"; do
    "$PA" POST "/api/documents/$ID/cancel" > /dev/null
done
echo ""
echo "정리 후 예약액: $(reserved) 원 (실험 전: $BEFORE 원)"
