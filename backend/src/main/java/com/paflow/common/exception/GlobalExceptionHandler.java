package com.paflow.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;

// @RestControllerAdvice: "모든 Controller에서 터진 예외를 여기서 모아서 처리하겠다"
//   - 각 Controller마다 try-catch를 쓰지 않아도 됩니다.
//   - 반환값은 @RestController처럼 JSON으로 바뀝니다.
@RestController
public class GlobalExceptionHandler {

     // @ExceptionHandler(예외 클래스): 이 종류의 예외가 Controller 밖으로 튀어나오면 이 메서드가 받습니다.
    //   Service에서 던진 예외도 Controller를 거쳐 올라오므로 여기서 잡힙니다.
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException e){

          // 응답 본문(JSON)으로 보낼 오류 정보
          ErrorResponse body = new ErrorResponse(
            HttpStatus.NOT_FOUND.value(),   // 404 숫자
            "NOT_FOUND",    // 오류 코드 이름
            e.getMessage()      // Service에서 넣은 메시지  ("직원을 찾을 수 없습니다. id=9999")
        );
        
        // ResponseEntity: "상태 코드 + 본문"을 함께 정할 수 있는 응답 상자
        //   그냥 객체만 반환하면 상태 코드는 항상 200이므로, 404를 직접 지정하려고 사용합니다.
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }
}
