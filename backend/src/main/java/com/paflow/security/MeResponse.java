package com.paflow.security;

import java.util.List;

/*
 * [폴더] security : 로그인과 "지금 누가 로그인했나"를 담당
 * [역할] 화면에 보내는 "내 정보": 이름, 부서, 역할 등. 비밀번호는 넣지 않음
 */
public record MeResponse(
        Integer employeeId, String email, String name, String deptName, List<String> roles) {

    // [역할] 로그인 정보를 화면에 보낼 모양으로 바꿈
    public static MeResponse from(CustomUserDetails u) {

        List<String> roles = u.getAuthorities().stream().map(authority -> authority.getAuthority()).toList();
        return new MeResponse(u.getEmployeeId(), u.getUsername(), u.getName(), u.getDeptName(), roles);
    }
}
