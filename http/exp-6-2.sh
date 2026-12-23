#!/bin/bash
# ============================================================
# 6-2 실험: 결재할 때 예산 금액이 규칙대로 움직이는지 확인
# 사용법 (pa-flow 폴더의 Git Bash / 터미널에서):
#   ./http/exp-6-2.sh        → 예산 45번으로 실험
#   ./http/exp-6-2.sh 30     → 다른 예산 번호로 실험
# 방법: 행동 전후의 예약액·집행액을 조회해서 "얼마나 변했는지"를 비교
# 주의: 실행할 때마다 문서가 5개 생기고, 예산도 실제로 바뀜
#       (승인 35만원은 집행, 2단계 문서 200만원은 예약 상태로 남음)
# ============================================================

DIR="$(cd "$(dirname "$0")" && pwd)"
PA="$DIR/pa.sh"
BUDGET="${1:-45}"
STAFF="web.staff1@example.com"
LEAD="web.lead@example.com"
PASS=0
FAIL=0

login() { "$PA" login "$1" > /dev/null; }

# 응답에서 숫자 칸 하나 꺼내기: field "$응답" reservedAmount
field() { echo "$1" | grep -o "\"$2\":[0-9]*" | head -1 | cut -d: -f2; }

# 현재 예약액(R), 집행액(U), 사용 가능액(A) 읽기
read_budget() {
    local out
    out=$("$PA" GET "/api/budgets/$BUDGET")
    R=$(field "$out" reservedAmount)
    U=$(field "$out" usedAmount)
    A=$(field "$out" availableAmount)
}

# 문서 작성 후 id만 출력: create 금액 제목
create() {
    local out
    out=$("$PA" POST /api/documents "{\"title\":\"exp-6-2 $2\",\"budgetId\":$BUDGET,\"amount\":$1,\"purpose\":\"6-2 test\",\"expenseDate\":\"2026-12-22\"}")
    field "$out" id
}

result() {   # result 성공여부(0이면 성공) "설명" "자세한 내용"
    if [ "$1" -eq 0 ]; then
        PASS=$((PASS + 1)); echo "✅ PASS  $2"
    else
        FAIL=$((FAIL + 1)); echo "❌ FAIL  $2"
    fi
    echo "         $3"
}

# step 기대상태코드 예약액변화 집행액변화 "설명" 주소 [본문]
step() {
    local want="$1" dr="$2" du="$3" label="$4" r0 u0 status ok=1
    shift 4
    read_budget; r0=$R; u0=$U
    LAST=$("$PA" POST "$@")
    status=$(echo "$LAST" | grep -o 'HTTP [0-9]*' | tail -1 | cut -d' ' -f2)
    read_budget
    [ "$status" = "$want" ] && [ $((R - r0)) -eq "$dr" ] && [ $((U - u0)) -eq "$du" ] && ok=0
    result $ok "$label" "HTTP $status / 예약액 변화 $((R - r0)) (기대 $dr) / 집행액 변화 $((U - u0)) (기대 $du)"
    [ $ok -ne 0 ] && echo "         응답: $(echo "$LAST" | head -1 | cut -c1-200)"
}

login "$STAFF"
read_budget
if [ -z "$R" ] || [ -z "$U" ] || [ -z "$A" ]; then
    echo "예산 $BUDGET 번을 읽지 못했어요. 서버가 켜져 있는지, 예산 번호가 맞는지 확인해 주세요."
    exit 1
fi
echo "시작: 예약액 $R / 집행액 $U / 사용 가능액 $A"

echo ""; echo "===== A. 상신 → 회수 ====="
D=$(create 350000 cancel)
step 200 350000 0  "A1 상신하면 예약액 +35만"        "/api/documents/$D/submit"
step 200 -350000 0 "A2 회수하면 예약액 -35만"        "/api/documents/$D/cancel"

echo ""; echo "===== B. 상신 → 최종 승인 ====="
D=$(create 350000 approve)
step 200 350000 0       "B1 상신하면 예약액 +35만"                 "/api/documents/$D/submit"
login "$LEAD"
step 200 -350000 350000 "B2 최종 승인하면 예약액 -35만, 집행액 +35만" "/api/documents/$D/approve" '{}'

echo ""; echo "===== C. 상신 → 반려 ====="
login "$STAFF"
D=$(create 350000 reject)
step 200 350000 0  "C1 상신하면 예약액 +35만"        "/api/documents/$D/submit"
login "$LEAD"
step 200 -350000 0 "C2 반려하면 예약액 -35만"        "/api/documents/$D/reject" '{"opinion":"missing receipt"}'

echo ""; echo "===== D. 2단계 결재의 중간 승인 ====="
login "$STAFF"
D=$(create 2000000 two-step)
step 200 2000000 0 "D1 상신하면 예약액 +200만"              "/api/documents/$D/submit"
login "$LEAD"
step 200 0 0       "D2 팀장만 승인한 단계에서는 예산 변화 없음" "/api/documents/$D/approve" '{}'

echo ""; echo "===== E. 잔액 부족 → 전부 취소(롤백) ====="
login "$STAFF"
read_budget
D=$(create $((A + 1)) too-much)
step 409 0 0 "E1 사용 가능액보다 1원 많으면 상신 409, 예산 변화 없음" "/api/documents/$D/submit"
echo "$LAST" | grep -q '"INSUFFICIENT_BUDGET"'
result $? "E2 오류 코드가 INSUFFICIENT_BUDGET" "$(echo "$LAST" | head -1 | cut -c1-200)"
"$PA" GET "/api/documents/$D" | grep -q '"status":"DRAFT"'
result $? "E3 문서는 DRAFT 그대로 (상태 변경도 함께 취소됨)" "문서 id = $D"

echo ""
echo "===== 합계: ✅ $PASS 개 통과 / ❌ $FAIL 개 실패 ====="
