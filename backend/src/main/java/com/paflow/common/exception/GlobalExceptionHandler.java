package com.paflow.common.exception;

import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.csrf.CsrfException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/*
 * [폴더] common/exception : 오류의 종류와, 오류를 응답으로 바꾸는 곳
 * [역할] 어디서 오류가 나든 여기로 모아서 같은 모양(ErrorResponse)으로 바꿔 보냄. 메서드 하나가 오류 한 종류를 맡음
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    // [역할] 404: 찾는 데이터가 없음
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException e) {

        ErrorResponse body = new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                "NOT_FOUND",
                e.getMessage()
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }

    // [역할] 400: 주소의 값이 규칙에 어긋남 (예: 5분기)
    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ErrorResponse> handleValidation(HandlerMethodValidationException e) {

        String message = e.getAllErrors().get(0).getDefaultMessage();

        ErrorResponse body = new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "INVALID_INPUT",
                message);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    // [역할] 400: 꼭 있어야 할 값이 주소에 없음
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> handleMissingParameter(MissingServletRequestParameterException e) {

        ErrorResponse body = new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "MISSING_PARAMETER",
                "필수 값이 없습니다: " + e.getParameterName());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    // [역할] 400: 값의 종류가 다름 (예: 숫자 자리에 글자)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException e) {

        ErrorResponse body = new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "TYPE_MISMATCH",
                "값의 형식이 올바르지 않습니다: " + e.getName());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    // [역할] 401: 이메일이나 비밀번호가 틀림. 어느 쪽이 틀렸는지는 알려 주지 않음
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleLoginFailed(AuthenticationException e) {

        ErrorResponse body = new ErrorResponse(
                HttpStatus.UNAUTHORIZED.value(),
                "LOGIN_FAILED",
                "이메일 혹은 비밀번호가 올바르지 않습니다");
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(body);
    }

    // [역할] 400: 화면이 보낸 본문의 값이 규칙에 어긋남 (예: 제목이 빈칸)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleBodyValidation(MethodArgumentNotValidException e) {

        String message = e.getBindingResult().getFieldErrors().get(0).getDefaultMessage();
        ErrorResponse body = new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "INVALID_INPUT",
                message);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    // [역할] 401: 로그인하지 않고 요청함
    @ExceptionHandler(InsufficientAuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleUnauthorized(InsufficientAuthenticationException e) {
        ErrorResponse body = new ErrorResponse(
                HttpStatus.UNAUTHORIZED.value(),
                "UNAUTHORIZED",
                "로그인이 필요합니다");
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(body);
    }

    // [역할] 403: 로그인은 했지만 권한이 없음
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleForbidden(AccessDeniedException e) {
        ErrorResponse body = new ErrorResponse(
                HttpStatus.FORBIDDEN.value(),
                "FORBIDDEN",
                "접근 권한이 없습니다");
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
    }

    // [역할] 403: CSRF 토큰이 없거나 맞지 않음
    @ExceptionHandler(CsrfException.class)
    public ResponseEntity<ErrorResponse> handleCsrf(CsrfException e) {
        ErrorResponse body = new ErrorResponse(
                HttpStatus.FORBIDDEN.value(),
                "CSRF_INVALID",
                "요청이 유효하지 않습니다. 페이지를 새로고침 한 뒤 다시 시도해주세요");
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
    }

    // [역할] 401: 5번 실패해서 잠긴 계정
    @ExceptionHandler(LockedException.class)
    public ResponseEntity<ErrorResponse> handleLocked(LockedException e) {
        ErrorResponse body = new ErrorResponse(
                HttpStatus.UNAUTHORIZED.value(),
                "ACCOUNT_LOCKED",
                "로그인 5회 실패로 계정이 잠겼습니다. 관리자에게 문의하세요.");
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(body);
    }

    // [역할] 409: 지금 상태에서는 할 수 없는 일
    @ExceptionHandler(InvalidStatusException.class)
    public ResponseEntity<ErrorResponse> handleStatus(InvalidStatusException e) {
        ErrorResponse body = new ErrorResponse(
                HttpStatus.CONFLICT.value(),
                "INVALID_STATUS",
                e.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
    }

    // [역할] 400: 보낸 JSON의 모양이 깨짐
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleMessage(HttpMessageNotReadableException e) {
        ErrorResponse body = new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "INVALID_JSON",
                "요청 본문(JSON) 형식이 올바르지 않습니다");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    // [역할] 409: 예산이 부족함
    @ExceptionHandler(InsufficientBudgetException.class)
    public ResponseEntity<ErrorResponse> handleBudget(InsufficientBudgetException e) {
        ErrorResponse body = new ErrorResponse(
                HttpStatus.CONFLICT.value(),
                "INSUFFICIENT_BUDGET",
                e.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
    }

    // [역할] 409: 다른 사람이 먼저 바꿈 (낙관적 락 충돌, 데드락)
    @ExceptionHandler(ConcurrencyFailureException.class)
    public ResponseEntity<ErrorResponse> handleConcurrency(ConcurrencyFailureException e) {
        ErrorResponse body = new ErrorResponse(
                HttpStatus.CONFLICT.value(),
                "CONFLICT",
                "다른 요청이 먼저 처리되었습니다. 새로고침 후 다시 시도해주세요");
        return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
    }
}
