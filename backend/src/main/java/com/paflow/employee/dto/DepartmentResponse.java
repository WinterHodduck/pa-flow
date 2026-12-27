package com.paflow.employee.dto;

import com.paflow.employee.entity.Department;

/*
 * [폴더] employee/dto : 직원과 부서 - 화면과 주고받는 데이터의 모양
 * [역할] 화면에 보내는 부서 정보
 */
public record DepartmentResponse(Integer id, String name, Integer parentId, String parentName) {

    // [역할] 화면에 보낼 모양으로 바꿈 (Entity → DTO). 상위 부서가 없으면 null
    public static DepartmentResponse from(Department d) {
        return new DepartmentResponse(d.getId(), d.getName(),
                d.getParent() == null ? null : d.getParent().getId(),
                d.getParent() == null ? null : d.getParent().getName());
    }
}
