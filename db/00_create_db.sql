/* 데이터베이스 생성 (한 번만 실행)
   utf8mb4: 한글·이모지를 모두 저장하는 문자 인코딩 (MySQL의 'utf8'은 불완전하니 반드시 utf8mb4)
   COLLATE: 문자열 비교·정렬 규칙 */
CREATE DATABASE paflow CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
