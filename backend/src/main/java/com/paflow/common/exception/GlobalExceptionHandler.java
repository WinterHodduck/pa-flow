package com.paflow.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

// @RestControllerAdvice: "모든 Controller에서 터진 예외를 여기서 모아서 처리하겠다"
//   - 각 Controller마다 try-catch를 쓰지 않아도 됩니다.
//   - 반환값은 @RestController처럼 JSON으로 바뀝니다.
@RestControllerAdvice
public class GlobalExceptionHandler {

    // @ExceptionHandler(예외 클래스): 이 종류의 예외가 Controller 밖으로 튀어나오면 이 메서드가 받습니다.
    // Service에서 던진 예외도 Controller를 거쳐 올라오므로 여기서 잡힙니다.
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException e) {

        // 응답 본문(JSON)으로 보낼 오류 정보
        ErrorResponse body = new ErrorResponse(
                HttpStatus.NOT_FOUND.value(), // 404 숫자
                "NOT_FOUND", // 오류 코드 이름
                e.getMessage() // Service에서 넣은 메시지 ("직원을 찾을 수 없습니다. id=9999")
        );

        // ResponseEntity: "상태 코드 + 본문"을 함께 정할 수 있는 응답 상자
        // 그냥 객체만 반환하면 상태 코드는 항상 200이므로, 404를 직접 지정하려고 사용합니다.
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }

    // @Min, @Max 같은 규칙을 어기면 Spring MVC가 이 예외를 던집니다.
    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ErrorResponse> handleValidation(HandlerMethodValidationException e) {
        // getAllErrors(): 어긴 규칙들의 목록 (year와 quarter를 둘 다 틀리면 2개)
        // get(0): 그중 첫 번째
        // getDefaultMessage(): @Min(message = "...")에 우리가 적은 메시지
        String message = e.getAllErrors().get(0).getDefaultMessage();

        ErrorResponse body = new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "INVALID_INPUT",
                message);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    // 필수 값 누락
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> handleMissingParameter(MissingServletRequestParameterException e) {

        ErrorResponse body = new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "MISSING_PARAMETER",
                "필수 값이 없습니다: " + e.getParameterName());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    // 형식 오류
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException e) {

        ErrorResponse body = new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "TYPE_MISMATCH",
                "값의 형식이 올바르지 않습니다: " + e.getName());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }
}
