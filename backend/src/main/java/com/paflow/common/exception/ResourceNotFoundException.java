package com.paflow.common.exception;

/*
 * [폴더] common/exception : 오류의 종류와, 오류를 응답으로 바꾸는 곳
 * [역할] 찾는 데이터가 없을 때 던지는 오류 → 404
 */
public class ResourceNotFoundException extends RuntimeException {

    // [역할] 오류 메시지를 받아서 부모 클래스에 넘김
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
