package com.paflow.common.exception;

/*
 * [폴더] common/exception : 오류의 종류와, 오류를 응답으로 바꾸는 곳
 * [역할] 지금 상태에서 할 수 없는 일을 했을 때 던지는 오류 (예: 끝난 문서를 승인) → 409
 */
public class InvalidStatusException extends RuntimeException {

    // [역할] 오류 메시지를 받아서 부모 클래스에 넘김
    public InvalidStatusException(String message) {
        super(message);
    }
}
