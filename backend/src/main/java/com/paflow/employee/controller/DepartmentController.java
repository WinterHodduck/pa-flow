package com.paflow.employee.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.paflow.employee.dto.DepartmentResponse;
import com.paflow.employee.service.DepartmentService;

/*
 * [폴더] employee/controller : 직원과 부서 - 요청을 받는 창구. 주소(URL)와 메서드를 연결하고 실제 일은 Service에 맡김
 * [역할] 부서를 조회하는 창구
 */
@RestController
@RequestMapping("/api/departments")
public class DepartmentController {

    private final DepartmentService departmentService;

    // [역할] 필요한 부품을 스프링이 넣어 주는 생성자 (생성자 주입)
    public DepartmentController(DepartmentService departmentService) {
        this.departmentService = departmentService;
    }

    // [역할] 부서 전체 목록
    @GetMapping
    public List<DepartmentResponse> findAll() {
        return departmentService.findAll();
    }

    // [역할] 부서 하나
    @GetMapping("/{id}")
    public DepartmentResponse findById(@PathVariable("id") Integer id) {
        return departmentService.findById(id);
    }
}
