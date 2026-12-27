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

/*
 * [폴더] employee/service : 직원과 부서 - 업무 규칙을 처리하는 곳. 권한, 상태, 순서를 판단함
 * [역할] 직원 조회와 계정 잠금 풀기를 처리함
 */
@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    // [역할] 필요한 부품을 스프링이 넣어 주는 생성자 (생성자 주입)
    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    // [역할] 직원 목록 (페이지로 나눔)
    @Transactional(readOnly = true)
    public PageResponse<EmployeeResponse> findAll(Pageable pageable) {

        Page<Employee> employeePage = employeeRepository.findAllWithDepartment(pageable);

        Page<EmployeeResponse> responsePage = employeePage.map(EmployeeResponse::from);

        return PageResponse.from(responsePage);
    }

    // [역할] 직원 한 명. 없으면 404
    @Transactional(readOnly = true)
    public EmployeeResponse findById(Integer id) {
        Employee employee = employeeRepository.findByIdWithDepartment(id)

                .orElseThrow(() -> new ResourceNotFoundException("직원을 찾을 수 없습니다. id=" + id));

        return EmployeeResponse.from(employee);
    }

    // [역할] 잠긴 직원 목록
    @Transactional(readOnly = true)
    public List<AdminEmployeeResponse> findLocked() {
        return employeeRepository.findByStatusOrderByIdAsc("LOCKED")
                .stream()
                .map(AdminEmployeeResponse::from)
                .toList();
    }

    // [역할] 잠긴 계정을 풂. 없는 직원이면 404
    @Transactional
    public AdminEmployeeResponse unlock(Integer id) {

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("직원을 찾을 수 없습니다. id=" + id));

        employee.unlock();

        return AdminEmployeeResponse.from(employee);
    }
}
