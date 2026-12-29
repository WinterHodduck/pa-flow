package com.paflow.employee.dto;

import com.paflow.employee.entity.Employee;

/*
 * [폴더] employee/dto : 직원과 부서 - 화면과 주고받는 데이터의 모양
 * [역할] 화면에 보내는 직원 정보. 비밀번호는 넣지 않음
 */
// record로 만들면 final 필드, 생성자, get이 없는 이름의 getter 등이 자동으로 생긴다
// DB가 바뀌어 Entity가 변경되더라도 화면에 보내는 값은 바꿀 필요가 없도록 DTO를 따로 만들어 둠
public record EmployeeResponse(Integer id, String empNo, String name, String email, String deptName,
        String positionCode, String status) {

    // [역할] 화면에 보낼 모양으로 바꿈 (Entity → DTO)
    // static이 붙었으므로 객체를 만들지 않고 EmployeeResponse.from(직원)처럼 클래스 이름으로 호출 가능
    public static EmployeeResponse from(Employee e) {
        // 인자값으로 받은 직원 정보에서 필요한 정보만 꺼내 새로 만든 응답 객체에 저장. 비밀번호는 보안을 위해 뺐다
        // 부서 이름을 쓰므로 Repository에서 join fetch로 부서를 함께 가져옴 (없으면 N+1 문제가 생김)
        return new EmployeeResponse(e.getId(), e.getEmpNo(), e.getName(), e.getEmail(), e.getDepartment().getName(),
                e.getPositionCode(), e.getStatus());
    }
}