package com.paflow.employee.dto;

import com.paflow.employee.entity.Department;

/*
 * [폴더] employee/dto : 직원과 부서 - 화면과 주고받는 데이터의 모양
 * [역할] 화면에 보내는 부서 정보
 */
// record: 값을 담아 전달하기만 하는 클래스를 짧게 쓰는 문법
// 괄호 안의 필드를 보고 생성자와 값을 꺼내는 메서드를 자동으로 만들어 줌. 만든 뒤에는 값을 바꿀 수 없음
// record의 getter 이름에는 get이 붙지 않음: r.name()
// Entity를 그대로 보내지 않는 이유: 필요한 정보만 보내고, LAZY로 아직 안 가져온 값 때문에 생기는 문제를 막기 위해
public record DepartmentResponse(Integer id, String name, Integer parentId, String parentName) {

    // [역할] 화면에 보낼 모양으로 바꿈 (Entity → DTO). 상위 부서가 없으면 null
    // static: 객체를 만들지 않고 DepartmentResponse.from(부서)처럼 클래스 이름으로 바로 호출할 수 있음
    public static DepartmentResponse from(Department d) {
        // Department 객체에서 필요한 정보만 가져와 DepartmentResponse 객체에 넣음
        // 상위 부서의 id와 이름은 삼항 연산자로 가져옴. 조건 ? 참일 때 값 : 거짓일 때 값
        // 최상위 부서는 parent가 null이라, 검사 없이 getId()를 부르면 NullPointerException이 남
        return new DepartmentResponse(d.getId(), d.getName(),
                d.getParent() == null ? null : d.getParent().getId(),
                d.getParent() == null ? null : d.getParent().getName());
    }
}
