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
@RequestMapping("/api/employees") // 이 클래스의 기본 요청 주소
@RestController // 그냥 @Controller와는 다르게 반환값을 JSON 데이터로 바꿔 보냄
public class EmployeeController {

    // 필드에 받을 자리만 준비해 둠. 값은 아래 생성자가 채움
    private final EmployeeService employeeService;

    // [역할] 필요한 부품을 스프링이 넣어 주는 생성자 (생성자 주입)
    // 서버가 켜질 때 스프링이 컨테이너에서 EmployeeService Bean을 꺼내 이 생성자를 통해 넣어 줌
    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    // [역할] 직원 목록 (페이지로 나눔, 기본 10명씩)
    // 스프링이 주소의 ?page=1&size=20&sort=name 같은 값을 읽어 Pageable(주문서)을 만들어 줌
    // @PageableDefault: 주소에 값이 없을 때 쓸 기본값. 10명씩(size = 10), 번호 오름차순(sort = "id"), 첫 페이지(0번)
    @GetMapping // GET /api/employees
    public PageResponse<EmployeeResponse> findAll(

            @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        return employeeService.findAll(pageable); // 만들어진 주문서를 서비스에 그대로 넘김
    }

    // [역할] 직원 한 명
    // 주소의 {id} 자리에 있는 값을 @PathVariable이 꺼내 id 변수에 넣음. 예: GET /api/employees/3
    @GetMapping("/{id}")
    public EmployeeResponse findById(@PathVariable("id") Integer id) {
        return employeeService.findById(id);
    }

}