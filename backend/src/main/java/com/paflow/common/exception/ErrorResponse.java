package com.paflow.common.exception;

// 오류 응답의 모양을 하나로 정해 두면, 프론트는 어떤 오류든 message를 꺼내 화면에 띄우기만 하면 됩니다. API 전체에서 오류 형식을 통일하는 것이 이 클래스의 목적이에요.
public record ErrorResponse(int status, String code, String message) {

}

