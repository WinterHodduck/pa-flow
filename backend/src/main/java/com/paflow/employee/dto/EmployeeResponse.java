package com.paflow.employee.dto;

import com.paflow.employee.entity.Employee;

public record EmployeeResponse(Integer id, String empNo, String name, String email, String deptName,
        String positionCode, String status) {

    public static EmployeeResponse from(Employee e) {
        return new EmployeeResponse(e.getId(), e.getEmpNo(), e.getName(), e.getEmail(), e.getDepartment().getName(),
                e.getPositionCode(), e.getStatus());
    }
}
