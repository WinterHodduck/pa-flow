#!/bin/bash
# =====================================================================
# PA-Flow API 테스트 도우미 (REST Client 대신 터미널에서 요청 보내기)
# CSRF 토큰과 쿠키(JSESSIONID, XSRF-TOKEN)를 자동으로 챙겨 줌
#
# 사용법 (pa-flow 폴더에서):
#   ./http/pa.sh login web.staff1@example.com      로그인 (비밀번호 기본값 paflow1234!)
#   ./http/pa.sh GET /api/me                        GET 요청
#   ./http/pa.sh POST /api/documents '{"title":"회식비", ...}'   본문 있는 요청
#   ./http/pa.sh reset                              쿠키 전부 지우고 새로 시작
# =====================================================================

HOST="http://127.0.0.1:8080"

# 쿠키 보관 파일. curl이 브라우저처럼 여기에 쿠키를 저장(-c)하고 다시 보냄(-b)
# 프로젝트 폴더 밖(임시 폴더)에 두어서 Git에 올라갈 걱정이 없음
JAR="${TMPDIR:-/tmp}/paflow-cookies.txt"

# CSRF 토큰 쿠키가 없으면 받아 오기
# 서버는 "토큰 쿠키 없이 온 POST"에 403과 함께 Set-Cookie로 새 토큰을 내려 줌 (4-5에서 확인한 동작)
ensure_csrf() {
    if ! grep -q "XSRF-TOKEN" "$JAR" 2>/dev/null; then
        curl -s -o /dev/null -b "$JAR" -c "$JAR" \
            -X POST "$HOST/api/auth/login" \
            -H "Content-Type: application/json" -d '{}'
    fi
}

# 쿠키 파일에서 XSRF-TOKEN 값만 꺼내기
# 쿠키 파일은 한 줄에 쿠키 하나, 칸은 탭으로 구분: 도메인 / ... / 6번째 칸 = 이름 / 7번째 칸 = 값
csrf_token() {
    awk -F'\t' '$6 == "XSRF-TOKEN" { print $7 }' "$JAR"
}

# 요청 보내기: call 메서드 주소 [본문JSON]
call() {
    ensure_csrf
    # args: curl에 넘길 옵션 목록(배열)
    #   -s  진행 표시 숨김 / -b, -c  쿠키 보내기·저장 / -X  메서드
    #   -H  헤더 (CSRF 토큰을 X-XSRF-TOKEN 헤더에 자동으로 넣음)
    #   -w  응답 본문 뒤에 상태 코드를 한 줄 더 찍음
    local args=(-s -b "$JAR" -c "$JAR" -X "$1" "$HOST$2"
        -H "X-XSRF-TOKEN: $(csrf_token)"
        -w "\n→ HTTP %{http_code}\n")
    # 세 번째 값(본문)이 있으면 JSON 본문으로 붙임
    if [ -n "$3" ]; then
        args+=(-H "Content-Type: application/json" -d "$3")
    fi
    curl "${args[@]}"
}

case "$1" in
    login)
        # ${3:-paflow1234!}: 세 번째 값이 없으면 paflow1234! 사용
        call POST /api/auth/login "{\"email\":\"$2\",\"password\":\"${3:-paflow1234!}\"}"
        ;;
    reset)
        rm -f "$JAR"
        echo "쿠키를 지웠어요. 다음 요청 때 토큰을 새로 받아요."
        ;;
    GET|POST|PUT|PATCH|DELETE)
        call "$1" "$2" "$3"
        ;;
    *)
        echo "사용법:"
        echo "  ./http/pa.sh login 이메일 [비밀번호]"
        echo "  ./http/pa.sh GET /api/me"
        echo "  ./http/pa.sh POST /api/documents '{\"title\":\"...\"}'"
        echo "  ./http/pa.sh reset"
        ;;
esac
