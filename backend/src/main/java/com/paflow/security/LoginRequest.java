package com.paflow.security;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/*
 * [폴더] security : 로그인과 "지금 누가 로그인했나"를 담당
 * [역할] 로그인할 때 화면이 보내는 값: 이메일, 비밀번호. 빈칸과 이메일 형식을 검사함
 */
public record LoginRequest(
        @NotBlank(message = "이메일을 입력해 주세요") @Email(message = "이메일 형식이 올바르지 않습니다") String email,
        @NotBlank(message = "비밀번호를 입력해 주세요") String password) {

}
