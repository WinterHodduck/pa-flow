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
@RestController // EmployeeController와 마찬가지로 반환값을 JSON으로 보냄
// 기본 요청 주소. 이 클래스에는 관리자인지 검사하는 코드가 없음
// SecurityConfig가 /api/admin으로 시작하는 주소는 관리자(ROLE_ADMIN)만 들어오게 미리 막아 줌
@RequestMapping("/api/admin")
public class AdminController {

    // 필드에 받을 자리만 준비해 둠
    private final EmployeeService employeeService;

    // [역할] 필요한 부품을 스프링이 넣어 주는 생성자 (생성자 주입)
    // 서버가 켜질 때 스프링이 컨테이너에서 EmployeeService Bean을 꺼내 이 생성자를 통해 넣어 줌
    public AdminController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    // [역할] 잠긴 직원 목록
    // 서비스의 findLocked 메서드를 실행한 결과를 반환. GET /api/admin/locked-employees
    @GetMapping("/locked-employees")
    public List<AdminEmployeeResponse> findLocked() {
        return employeeService.findLocked();
    }

    // [역할] 직원 한 명의 잠금을 풂
    // GET이 아니라 POST인 이유: 조회가 아니라 상태를 바꾸는 요청이기 때문
    // 주소에서 받은 id를 넘겨 서비스의 unlock 메서드를 실행한 결과를 반환
    @PostMapping("/employees/{id}/unlock")
    public AdminEmployeeResponse unlock(@PathVariable("id") Integer id) {
        return employeeService.unlock(id);
    }

}