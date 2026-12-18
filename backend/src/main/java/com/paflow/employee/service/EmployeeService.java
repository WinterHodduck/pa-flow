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
}
