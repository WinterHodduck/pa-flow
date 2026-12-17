package com.paflow.employee.dto;

import com.paflow.employee.entity.Department;

public record DepartmentResponse(Integer id, String name, Integer parentId, String parentName) {

    public static DepartmentResponse from(Department d) {
        return new DepartmentResponse(d.getId(), d.getName(),
                d.getParent() == null ? null : d.getParent().getId(),
                d.getParent() == null ? null : d.getParent().getName());
    }
}
