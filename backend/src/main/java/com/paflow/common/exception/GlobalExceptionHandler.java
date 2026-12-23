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

    // ===== 로그인 실패 (4-3) =====
    // AuthenticationException: Spring Security의 "인증 실패" 예외들의 부모
    // BadCredentialsException(비밀번호 틀림·없는 이메일), LockedException(잠긴 계정),
    // DisabledException(퇴사자) 등이 모두 이 자식이라 한 번에 잡힘
    // AuthController의 authenticationManager.authenticate(...)에서 던져져 Controller 밖으로
    // 나옴
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleLoginFailed(AuthenticationException e) {

        // e.getMessage()를 쓰지 않음: "Bad credentials", "User account is locked"처럼
        // 실패 이유가 드러나면 "이 이메일은 존재한다"는 단서가 되므로(계정 열거 공격) 고정 문구로 통일
        ErrorResponse body = new ErrorResponse(
                HttpStatus.UNAUTHORIZED.value(), // 401 인증 실패 (누군지 확인 못함)
                "LOGIN_FAILED",
                "이메일 혹은 비밀번호가 올바르지 않습니다");
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(body);
    }

    // ===== 요청 본문(@RequestBody) 검증 실패 (4-3) =====
    // @RequestBody @Valid로 받은 객체(LoginRequest) 안의 필드 규칙(@NotBlank, @Email)을 어기면 이
    // 예외
    // 3-6의 HandlerMethodValidationException은 @RequestParam "매개변수 자체"의 규칙 → 서로 다른 예외
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleBodyValidation(MethodArgumentNotValidException e) {
        // getBindingResult(): 검증 결과 묶음
        // getFieldErrors(): 규칙을 어긴 필드들의 목록 (email, password 둘 다 틀리면 2개)
        // get(0).getDefaultMessage(): 첫 번째 필드에 우리가 적은 message
        String message = e.getBindingResult().getFieldErrors().get(0).getDefaultMessage();
        ErrorResponse body = new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "INVALID_INPUT",
                message);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(InsufficientAuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleUnauthorized(InsufficientAuthenticationException e) {
        ErrorResponse body = new ErrorResponse(
                HttpStatus.UNAUTHORIZED.value(),
                "UNAUTHORIZED",
                "로그인이 필요합니다");
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(body);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleForbidden(AccessDeniedException e) {
        ErrorResponse body = new ErrorResponse(
                HttpStatus.FORBIDDEN.value(),
                "FORBIDDEN",
                "접근 권한이 없습니다");
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
    }

    @ExceptionHandler(CsrfException.class)
    public ResponseEntity<ErrorResponse> handleCsrf(CsrfException e) {
        ErrorResponse body = new ErrorResponse(
                HttpStatus.FORBIDDEN.value(),
                "CSRF_INVALID",
                "요청이 유효하지 않습니다. 페이지를 새로고침 한 뒤 다시 시도해주세요");
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
    }

    @ExceptionHandler(LockedException.class)
    public ResponseEntity<ErrorResponse> handleLocked(LockedException e) {
        ErrorResponse body = new ErrorResponse(
                HttpStatus.UNAUTHORIZED.value(),
                "ACCOUNT_LOCKED",
                "로그인 5회 실패로 계정이 잠겼습니다. 관리자에게 문의하세요.");
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(body);
    }

    @ExceptionHandler(InvalidStatusException.class)
    public ResponseEntity<ErrorResponse> handleStatus(InvalidStatusException e) {
        ErrorResponse body = new ErrorResponse(
                HttpStatus.CONFLICT.value(),
                "INVALID_STATUS",
                e.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleMessage(HttpMessageNotReadableException e) {
        ErrorResponse body = new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "INVALID_JSON",
                "요청 본문(JSON) 형식이 올바르지 않습니다");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    // 잔액 부족 예외
    // 에러 코드가 409이 이유: 상신으로 들어오는 예약액 자체는 정상이나, 사용 가능액의 상태와 안 맞는 상황의 에러
    @ExceptionHandler(InsufficientBudgetException.class)
    public ResponseEntity<ErrorResponse> handleBudget(InsufficientBudgetException e) {
        ErrorResponse body = new ErrorResponse(
                HttpStatus.CONFLICT.value(),
                "INSUFFICIENT_BUDGET",
                e.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
    }

    @ExceptionHandler(ConcurrencyFailureException.class)
    public ResponseEntity<ErrorResponse> handleConcurrency(ConcurrencyFailureException e) {
        ErrorResponse body = new ErrorResponse(
                HttpStatus.CONFLICT.value(),
                "CONFLICT",
                "다른 요청이 먼저 처리되었습니다. 새로고침 후 다시 시도해주세요");
        return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
    }
}
