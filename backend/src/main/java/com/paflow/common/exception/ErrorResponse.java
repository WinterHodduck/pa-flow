package com.paflow.common.exception;

/*
 * [폴더] common/exception : 오류의 종류와, 오류를 응답으로 바꾸는 곳
 * [역할] 오류가 났을 때 화면에 보내는 공통 모양: 상태 번호, 오류 코드, 메시지
 */
public record ErrorResponse(int status, String code, String message) {

}
