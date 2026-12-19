package com.paflow.employee.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.paflow.employee.dto.AdminEmployeeResponse;
import com.paflow.employee.service.EmployeeService;


@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final EmployeeService employeeService;

    public AdminController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping("/locked-employees")
    public List<AdminEmployeeResponse> findLocked() {
        return employeeService.findLocked();
    }

    @PostMapping("/employees/{id}/unlock")
    public AdminEmployeeResponse unlock(@PathVariable("id") Integer id) {
        return employeeService.unlock(id);
    }
    
}
