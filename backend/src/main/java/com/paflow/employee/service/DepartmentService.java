package com.paflow.employee.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.paflow.common.exception.ResourceNotFoundException;
import com.paflow.employee.dto.DepartmentResponse;
import com.paflow.employee.entity.Department;
import com.paflow.employee.repository.DepartmentRepository;

/*
 * [폴더] employee/service : 직원과 부서 - 업무 규칙을 처리하는 곳. 권한, 상태, 순서를 판단함
 * [역할] 부서 조회를 처리함
 */
@Service
public class DepartmentService {

    private final DepartmentRepository departmentRepository;

    // [역할] 필요한 부품을 스프링이 넣어 주는 생성자 (생성자 주입)
    public DepartmentService(DepartmentRepository departmentRepository) {
        this.departmentRepository = departmentRepository;
    }

    // [역할] 부서 전체 목록
    @Transactional(readOnly = true)
    public List<DepartmentResponse> findAll() {
        return departmentRepository.findAllWithParent()
                .stream()
                .map(DepartmentResponse::from)
                .toList();
    }

    // [역할] 부서 하나. 없으면 404
    @Transactional(readOnly = true)
    public DepartmentResponse findById(Integer id) {
        Department department = departmentRepository.findByIdWithParent(id)
                .orElseThrow(() -> new ResourceNotFoundException("부서를 찾을 수 없습니다. id= " + id));
        return DepartmentResponse.from(department);
    }
}
