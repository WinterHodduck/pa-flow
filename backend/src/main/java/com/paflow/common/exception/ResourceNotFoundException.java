package com.paflow.common.exception;

public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message); // 받은 인자값 message를 부모 클래스에게 넘겨주겠다
    }
}
