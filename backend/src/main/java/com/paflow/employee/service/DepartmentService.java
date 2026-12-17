package com.paflow.employee.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.paflow.common.exception.ResourceNotFoundException;
import com.paflow.employee.dto.DepartmentResponse;
import com.paflow.employee.entity.Department;
import com.paflow.employee.repository.DepartmentRepository;

@Service
public class DepartmentService {

    private final DepartmentRepository departmentRepository;

    public DepartmentService(DepartmentRepository departmentRepository) {
        this.departmentRepository = departmentRepository;
    }

    @Transactional(readOnly = true)
    public List<DepartmentResponse> findAll() {
        return departmentRepository.findAllWithParent()
                .stream()
                .map(DepartmentResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public DepartmentResponse findById(Integer id) {
        Department department = departmentRepository.findByIdWithParent(id)
                .orElseThrow(() -> new ResourceNotFoundException("부서를 찾을 수 없습니다. id= " + id));
        return DepartmentResponse.from(department);
    }
}
