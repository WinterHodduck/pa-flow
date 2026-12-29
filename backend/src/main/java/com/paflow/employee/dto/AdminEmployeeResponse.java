package com.paflow.employee.dto;

import com.paflow.employee.entity.Employee;

/*
 * [폴더] employee/dto : 직원과 부서 - 화면과 주고받는 데이터의 모양
 * [역할] 관리자 화면에 보내는 직원 정보. 잠김 상태와 로그인 실패 횟수가 들어 있음
 */
// 관리자가 잠긴 계정을 찾아 풀어 줄 때 쓰는 응답
// EmployeeResponse와 비교: 부서 이름과 직급은 없고, 로그인 실패 횟수(failedLoginCount)가 더 있음
// 나눈 이유: 실패 횟수는 관리자만 보면 되는 정보라서 일반 직원용 응답에 섞이지 않게 함
public record AdminEmployeeResponse(Integer id, String empNo, String name, String email,
        String status, int failedLoginCount) {

    // [역할] 화면에 보낼 모양으로 바꿈 (Entity → DTO)
    // static이 붙었으므로 객체 없이 AdminEmployeeResponse.from(직원)처럼 클래스 이름으로 호출 가능
    // 부서를 쓰지 않으므로 Repository에서 부서를 함께 가져올 필요가 없음
    public static AdminEmployeeResponse from(Employee e) {
        return new AdminEmployeeResponse(e.getId(), e.getEmpNo(), e.getName(), e.getEmail(),
                e.getStatus(), e.getFailedLoginCount());
    }
}