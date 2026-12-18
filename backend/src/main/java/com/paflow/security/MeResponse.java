package com.paflow.security;

import java.util.List;

public record MeResponse(
        Integer employeeId, String email, String name, String deptName, List<String> roles) {

    public static MeResponse from(CustomUserDetails u) {
        // 권한 객체 모음 → 글자 목록으로 변환
        // [권한("ROLE_EMPLOYEE"), 권한("ROLE_FINANCE")] → ["ROLE_EMPLOYEE", "ROLE_FINANCE"]
        // GrantedAuthority::getAuthority = authority -> authority.getAuthority()를 줄인 메서드 참조
        List<String> roles = u.getAuthorities().stream().map(authority -> authority.getAuthority()).toList();
        return new MeResponse(u.getEmployeeId(), u.getUsername(), u.getName(), u.getDeptName(), roles);
    }
}
