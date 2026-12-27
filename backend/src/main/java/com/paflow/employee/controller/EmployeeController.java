package com.paflow.employee.controller;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.paflow.common.dto.PageResponse;
import com.paflow.employee.dto.EmployeeResponse;
import com.paflow.employee.service.EmployeeService;

/*
 * [폴더] employee/controller : 직원과 부서 - 요청을 받는 창구. 주소(URL)와 메서드를 연결하고 실제 일은 Service에 맡김
 * [역할] 직원을 조회하는 창구
 */
@RequestMapping("/api/employees")
@RestController
public class EmployeeController {

    private final EmployeeService employeeService;

    // [역할] 필요한 부품을 스프링이 넣어 주는 생성자 (생성자 주입)
    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    // [역할] 직원 목록 (페이지로 나눔, 기본 10명씩)
    @GetMapping
    public PageResponse<EmployeeResponse> findAll(

            @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        return employeeService.findAll(pageable);
    }

    // [역할] 직원 한 명
    @GetMapping("/{id}")
    public EmployeeResponse findById(@PathVariable("id") Integer id) {
        return employeeService.findById(id);
    }

}
