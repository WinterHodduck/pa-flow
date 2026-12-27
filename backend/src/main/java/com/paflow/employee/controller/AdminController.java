package com.paflow.employee.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.paflow.employee.dto.AdminEmployeeResponse;
import com.paflow.employee.service.EmployeeService;

/*
 * [폴더] employee/controller : 직원과 부서 - 요청을 받는 창구. 주소(URL)와 메서드를 연결하고 실제 일은 Service에 맡김
 * [역할] 관리자만 쓰는 창구: 잠긴 계정 보기와 풀기
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final EmployeeService employeeService;

    // [역할] 필요한 부품을 스프링이 넣어 주는 생성자 (생성자 주입)
    public AdminController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    // [역할] 잠긴 직원 목록
    @GetMapping("/locked-employees")
    public List<AdminEmployeeResponse> findLocked() {
        return employeeService.findLocked();
    }

    // [역할] 직원 한 명의 잠금을 풂
    @PostMapping("/employees/{id}/unlock")
    public AdminEmployeeResponse unlock(@PathVariable("id") Integer id) {
        return employeeService.unlock(id);
    }

}
