# PA-Flow 시작하기 (v2: MySQL)

| 파일 | 내용 |
|---|---|
| 01_ERP_spec.md | 방향, 기술 선택, 업무 규칙, 진행 순서 |
| 02_ERD.md | ERD 지도와 설계 이유 |
| db/00~02 | DB 생성, 테이블, 더미 데이터 |
| db/03_queries.sql | 확인 쿼리, 저장 프로시저 |
| db/04_analysis.sql | 분석 쿼리(ANSI SQL), MySQL↔MS-SQL 차이표 |

## 1. MySQL 준비 (둘 중 하나)
- **설치형**: MySQL Community Server 8.0 이상과 MySQL Workbench(또는 DBeaver)
- **Docker**:
  `docker run --name paflow-mysql -e MYSQL_ROOT_PASSWORD=원하는_강한_비밀번호 -p 3306:3306 -d mysql:8.4`
  - `-e` 환경 변수 설정, `-p 3306:3306` 내 PC 포트와 컨테이너 포트 연결, `-d` 백그라운드 실행

## 2. 실행
Workbench 등에서 `00 → 01 → 02 → 03 → 04` 순서로 파일을 열어 실행합니다. 터미널을 쓴다면:

```
mysql -u root -p --default-character-set=utf8mb4 < db/00_create_db.sql
mysql -u root -p --default-character-set=utf8mb4 < db/01_schema.sql
mysql -u root -p --default-character-set=utf8mb4 < db/02_seed.sql
```
- `<`는 "파일 내용을 입력으로 넣어라"라는 뜻입니다.
- 01, 02는 빈 DB에 한 번만 실행합니다. 다시 하려면 `DROP DATABASE paflow;` 후 00부터 실행하세요.
- 클라이언트에서 한글이 `???`로 보이면 데이터가 아니라 **화면(클라이언트) 인코딩** 문제인 경우가 많습니다. `--default-character-set=utf8mb4`를 붙여 보세요.

## 3. 테스트 계정
`db/02_seed.sql`의 모든 계정 비밀번호는 `paflow1234!`입니다(로컬 연습 전용).
Spring에서는 `new BCryptPasswordEncoder()`를 PasswordEncoder 빈으로 등록해야 맞습니다.

| 계정 | 역할 |
|---|---|
| admin@example.com | 관리자 |
| finance.lead@example.com | 재무팀장 |
| web.lead@example.com | 웹서비스팀장 (결재 대기 문서 있음) |
| web.staff1@example.com | 웹서비스팀 사원 |

## 4. 주의
- 직원·조직·예산·결재 데이터는 가상입니다. `ir_quarterly`만 3Q26 Earnings Letter의 공개 수치입니다.
- 비밀번호나 DB 접속 정보는 GitHub에 올리지 않습니다.

## 5. 검증 내역
- SQL 문법 분석기(sqlfluff, MySQL 방언)로 00~04 파일 5개를 검사해 문법 오류가 없음을 확인했습니다.
- **실제 MySQL 서버에서는 아직 실행해 보지 못했습니다.** 1단계에서 직접 실행하며 확인할 예정이고, 오류가 나면 메시지를 그대로 알려주세요.
- 이 폴더에는 프로그램(Spring, React, Python) 코드가 없습니다. 각 단계를 시작할 때 작성합니다.
