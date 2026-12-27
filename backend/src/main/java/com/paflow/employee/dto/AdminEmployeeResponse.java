package com.paflow.employee.dto;

import com.paflow.employee.entity.Employee;

/*
 * [폴더] employee/dto : 직원과 부서 - 화면과 주고받는 데이터의 모양
 * [역할] 관리자 화면에 보내는 직원 정보. 잠김 상태와 로그인 실패 횟수가 들어 있음
 */
public record AdminEmployeeResponse(Integer id, String empNo, String name, String email,
        String status, int failedLoginCount) {

    // [역할] 화면에 보낼 모양으로 바꿈 (Entity → DTO)
    public static AdminEmployeeResponse from(Employee e) {
        return new AdminEmployeeResponse(e.getId(), e.getEmpNo(), e.getName(), e.getEmail(),
                e.getStatus(), e.getFailedLoginCount());
    }
}
