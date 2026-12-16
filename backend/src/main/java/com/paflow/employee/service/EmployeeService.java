package com.paflow.employee.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.paflow.common.exception.ResourceNotFoundException;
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
    public List<EmployeeResponse> findAll() {
        return employeeRepository.findAllWithDepartment() // DB에서 List<Employee>를 가져옴
                .stream() // 리스트를 하나씩 흘려보냄. 마치 컨베이너 벨트에 올려 놓는 것과 같음
                .map(EmployeeResponse::from) // 각 Employee를 EmployResponse로 변환
                .toList(); // 다시 List로 모음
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
}
