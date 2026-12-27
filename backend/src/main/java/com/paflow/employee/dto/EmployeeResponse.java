package com.paflow.employee.dto;

import com.paflow.employee.entity.Employee;

/*
 * [폴더] employee/dto : 직원과 부서 - 화면과 주고받는 데이터의 모양
 * [역할] 화면에 보내는 직원 정보. 비밀번호는 넣지 않음
 */
public record EmployeeResponse(Integer id, String empNo, String name, String email, String deptName,
        String positionCode, String status) {

    // [역할] 화면에 보낼 모양으로 바꿈 (Entity → DTO)
    public static EmployeeResponse from(Employee e) {
        return new EmployeeResponse(e.getId(), e.getEmpNo(), e.getName(), e.getEmail(), e.getDepartment().getName(),
                e.getPositionCode(), e.getStatus());
    }
}
