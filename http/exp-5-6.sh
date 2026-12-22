#!/bin/bash
# ============================================================
# 5-6 결재 실패 실험 자동 실행 스크립트
# 사용법 (pa-flow 폴더의 Git Bash / 터미널에서):
#   ./http/exp-5-6.sh          → 예산 45번으로 실험
#   ./http/exp-5-6.sh 30       → 예산 번호를 바꿔서 실험
# 결과: 실험마다 ✅ PASS / ❌ FAIL 과 응답 앞부분을 보여 주고, 끝에 합계를 출력
# 주의: 실행할 때마다 문서가 4개씩 새로 생김 (제목이 exp-5-6 으로 시작)
# ============================================================

DIR="$(cd "$(dirname "$0")" && pwd)"   # 이 스크립트가 있는 폴더 (http/)
PA="$DIR/pa.sh"                          # 같은 폴더의 pa.sh 사용
BUDGET="${1:-45}"                        # 첫 번째 인자가 없으면 45
STAFF="web.staff1@example.com"           # 기안자 (안지훈)
LEAD="web.lead@example.com"              # 웹서비스팀장 (황채원)
PASS=0
FAIL=0

# 로그인 (응답은 숨김)
login() {
    "$PA" login "$1" > /dev/null
}

# 문서 작성 후 새 문서 id만 출력. 제목은 영어 (윈도우 인코딩 문제 피하기)
create() {
    local out
    out=$("$PA" POST /api/documents "{\"title\":\"exp-5-6 $2\",\"budgetId\":$BUDGET,\"amount\":$1,\"purpose\":\"5-6 test\",\"expenseDate\":\"2026-12-22\"}")
    echo "$out" | grep -o '"id":[0-9]*' | head -1 | cut -d: -f2
}

# run 기대상태코드 기대오류코드(없으면 -) "설명" 메서드 주소 [본문]
run() {
    local exp_status="$1" exp_code="$2" label="$3"
    shift 3
    local out status body
    out=$("$PA" "$@")
    status=$(echo "$out" | grep -o 'HTTP [0-9]*' | tail -1 | cut -d' ' -f2)
    body=$(echo "$out" | grep -v 'HTTP [0-9]*$' | tr -d '\n' | cut -c1-180)

    if [ "$status" = "$exp_status" ] && { [ "$exp_code" = "-" ] || echo "$body" | grep -q "\"$exp_code\""; }; then
        PASS=$((PASS + 1))
        echo "✅ PASS  $label  (HTTP $status)"
    else
        FAIL=$((FAIL + 1))
        echo "❌ FAIL  $label  (기대 $exp_status $exp_code / 실제 $status)"
    fi
    echo "         $body"
}

echo "===== A. 회수 흐름 (35만원, 팀장 1단계) ====="
login "$STAFF"
D1=$(create 350000 cancel)
echo "  새 문서 id = $D1"
run 409 INVALID_STATUS "A1 DRAFT 문서 승인 → 409"            POST "/api/documents/$D1/approve" '{}'
run 200 -              "A2 기안자 상신 → 200"                POST "/api/documents/$D1/submit"
run 409 INVALID_STATUS "A3 같은 문서 다시 상신 → 409"         POST "/api/documents/$D1/submit"
login "$LEAD"
run 400 INVALID_INPUT  "A4 팀장 반려, 사유 없음 → 400"        POST "/api/documents/$D1/reject" '{}'
run 403 FORBIDDEN      "A5 팀장이 회수 (기안자 아님) → 403"    POST "/api/documents/$D1/cancel"
login "$STAFF"
run 200 -              "A6 기안자 회수 (승인 전) → 200"        POST "/api/documents/$D1/cancel"
run 409 INVALID_STATUS "A7 회수된 문서 다시 회수 → 409"        POST "/api/documents/$D1/cancel"

echo ""
echo "===== B. 승인 흐름 (35만원) ====="
D2=$(create 350000 approve)
echo "  새 문서 id = $D2"
"$PA" POST "/api/documents/$D2/submit" > /dev/null
login "$LEAD"
run 200 -              "B1 팀장 승인 → 200 (마지막 결재자 → APPROVED)"  POST "/api/documents/$D2/approve" '{}'
run 409 INVALID_STATUS "B2 승인된 문서 다시 승인 → 409"                 POST "/api/documents/$D2/approve" '{}'
login "$STAFF"
run 409 INVALID_STATUS "B3 승인된 문서 회수 → 409"                      POST "/api/documents/$D2/cancel"

echo ""
echo "===== C. 2단계 결재 (200만원, 팀장 → 본부장) ====="
D3=$(create 2000000 two-step)
echo "  새 문서 id = $D3"
"$PA" POST "/api/documents/$D3/submit" > /dev/null
login "$LEAD"
run 200 -              "C1 팀장 승인 → 200 (문서는 아직 PENDING, 2번 줄이 PENDING)"  POST "/api/documents/$D3/approve" '{}'
run 403 FORBIDDEN      "C2 팀장이 또 승인 (이제 본부장 차례) → 403"                  POST "/api/documents/$D3/approve" '{}'
login "$STAFF"
run 409 INVALID_STATUS "C3 한 명이 승인한 문서 회수 → 409"                          POST "/api/documents/$D3/cancel"

echo ""
echo "===== D. 반려 흐름 (35만원) ====="
D4=$(create 350000 reject)
echo "  새 문서 id = $D4"
"$PA" POST "/api/documents/$D4/submit" > /dev/null
login "$LEAD"
run 200 -              "D1 팀장 반려 (사유 있음) → 200 REJECTED"  POST "/api/documents/$D4/reject" '{"opinion":"missing receipt"}'
login "$STAFF"
run 200 -              "D2 기안자가 반려된 문서 상세 조회 → 200"   GET "/api/documents/$D4"

echo ""
echo "===== E. 입력 · 조회 오류 ====="
run 400 INVALID_INPUT  "E1 금액 음수 → 400"           POST /api/documents "{\"title\":\"bad\",\"budgetId\":$BUDGET,\"amount\":-1,\"purpose\":\"x\",\"expenseDate\":\"2026-12-22\"}"
run 404 NOT_FOUND      "E2 없는 예산 → 404"           POST /api/documents '{"title":"bad","budgetId":999999,"amount":1000,"purpose":"x","expenseDate":"2026-12-22"}'
run 404 NOT_FOUND      "E3 없는 문서 상세 → 404"       GET /api/documents/999999
run 400 INVALID_JSON   "E4 깨진 JSON → 400 INVALID_JSON (Step 1 핸들러)"  POST /api/documents '{"title":'

echo ""
echo "===== 합계: ✅ $PASS 개 통과 / ❌ $FAIL 개 실패 ====="
