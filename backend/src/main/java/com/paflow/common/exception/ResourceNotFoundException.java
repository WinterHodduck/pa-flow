package com.paflow.common.exception;

public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message); // super 라는 메서드를 이용해서 message를 객체 안에 저장
    }
}
