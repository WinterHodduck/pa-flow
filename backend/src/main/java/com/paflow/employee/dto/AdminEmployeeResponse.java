package com.paflow.employee.dto;

import com.paflow.employee.entity.Employee;

public record AdminEmployeeResponse(Integer id, String empNo, String name, String email,
        String status, int failedLoginCount) {

    public static AdminEmployeeResponse from(Employee e) {
        return new AdminEmployeeResponse(e.getId(), e.getEmpNo(), e.getName(), e.getEmail(),
                e.getStatus(), e.getFailedLoginCount());
    }
}
