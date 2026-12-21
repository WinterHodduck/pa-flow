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

@RequestMapping("/api/employees")
@RestController
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping
    public PageResponse<EmployeeResponse> findAll(
            // 요청에 page, size, sort가 없을 때 쓸 기본값
            // 예) GET /api/employees → 0페이지, 10개, id 오름차순
            // GET /api/employees?page=1&size=5 → 1페이지, 5개
            @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        return employeeService.findAll(pageable);
    }

    @GetMapping("/{id}")
    public EmployeeResponse findById(@PathVariable("id") Integer id) {
        return employeeService.findById(id);
    }

}
