package com.paflow.employee.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.paflow.common.dto.PageResponse;
import com.paflow.common.exception.ResourceNotFoundException;
import com.paflow.employee.dto.AdminEmployeeResponse;
import com.paflow.employee.dto.EmployeeResponse;
import com.paflow.employee.entity.Employee;
import com.paflow.employee.repository.EmployeeRepository;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<EmployeeResponse> findAll(Pageable pageable) {
        // ① Repository에게 "이 요청서(pageable)대로 한 페이지만 가져와 줘"
        // 결과: 직원 Entity가 담긴 Page (내용 + 전체 개수 등 페이지 정보)
        Page<Employee> employeePage = employeeRepository.findAllWithDepartment(pageable);
        // ② 상자 안의 Employee를 하나씩 EmployeeResponse로 바꿈
        // Page의 map은 내용만 바꾸고 페이지 정보(전체 개수, 페이지 번호...)는 그대로 유지
        // 결과: Page<Employee> → Page<EmployeeResponse>
        Page<EmployeeResponse> responsePage = employeePage.map(EmployeeResponse::from);

        // ③ Spring의 Page를 우리가 정한 응답 모양(PageResponse)으로 옮겨 담아 반환
        return PageResponse.from(responsePage);
    }

    @Transactional(readOnly = true)
    public EmployeeResponse findById(Integer id) {
        Employee employee = employeeRepository.findByIdWithDepartment(id) // employee 변수의 타입이 Optional<Employee>가 아닌 이유를
                // 설명할 수 있어야 함
                // orElseThrow는 Optional 상자를 열어 Employee를 꺼내
                // 주므로
                .orElseThrow(() -> new ResourceNotFoundException("직원을 찾을 수 없습니다. id=" + id));

        return EmployeeResponse.from(employee);
    }

    @Transactional(readOnly = true)
    public List<AdminEmployeeResponse> findLocked() {
        return employeeRepository.findByStatusOrderByIdAsc("LOCKED")
                .stream()
                .map(AdminEmployeeResponse::from)
                .toList();
    }

    // 관리자의 잠금 해제 (4-6)
    // @Transactional (readOnly 없음!): employee.unlock()으로 값을 바꾸니까 변경 감지가 동작해야 함 (03 문서 46번)
    @Transactional
    public AdminEmployeeResponse unlock(Integer id) {
        // ① 직원 조회. 관리자가 "이 직원을 풀어 줘"라고 지목했는데 없으면 오류가 맞으니 orElseThrow → 404
        //    (로그인 실패 기록은 "없어도 그만"이라 ifPresent였던 것과 비교: 03 문서 49번)
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("직원을 찾을 수 없습니다. id=" + id));
        // ② 잠금 해제 규칙은 Employee가 갖고 있음 (status = ACTIVE, count = 0을 한 번에)
        //    save()를 안 부름: 트랜잭션이 끝날 때 JPA가 바뀐 칸을 보고 UPDATE를 실행
        employee.unlock();
        // ③ 바뀐 결과를 응답으로 돌려줌
        //    아직 커밋 전이지만 자바 객체의 값은 이미 바뀌어서, 응답에는 ACTIVE / 0이 담김
        return AdminEmployeeResponse.from(employee);
    }
}
