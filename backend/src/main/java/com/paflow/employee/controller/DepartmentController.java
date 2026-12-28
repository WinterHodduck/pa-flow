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
// @RestController: 이 클래스가 요청을 받는 컨트롤러임을 나타내는 어노테이션. Service처럼 Bean으로 등록됨
// 메서드가 돌려준 객체를 JSON으로 바꿔 화면에 보냄 (@Controller는 돌려준 값을 HTML 화면의 이름으로 봄)
@RestController
@RequestMapping("/api/departments") // 이 클래스가 받는 기본 요청 주소
public class DepartmentController {

    // 마찬가지로 Service를 필드로 가짐. new로 객체를 만드는 과정은 스프링이 알아서 해 줌
    private final DepartmentService departmentService;

    // [역할] 필요한 부품을 스프링이 넣어 주는 생성자 (생성자 주입)
    public DepartmentController(DepartmentService departmentService) {
        this.departmentService = departmentService;
    }

    // [역할] 부서 전체 목록
    // GET 요청을 받음. 주소를 따로 적지 않으면 맨 위의 기본 주소를 사용: GET /api/departments
    @GetMapping
    public List<DepartmentResponse> findAll() {
        return departmentService.findAll(); // 실제 일은 서비스단의 findAll 메서드에 맡김
    }

    // [역할] 부서 하나
    // 기본 주소 뒤에 id라는 변수가 붙은 요청을 받음: GET /api/departments/3
    @GetMapping("/{id}")
    // DepartmentResponse는 반환 타입(돌려줄 것의 모양)
    // @PathVariable("id"): 주소의 {id} 자리에 있는 값을 꺼내 Integer id에 넣어 줌. 글자 "3"을 숫자 3으로 바꿔 줌
    public DepartmentResponse findById(@PathVariable("id") Integer id) {
        // 받은 id를 넘겨 서비스단의 메서드를 실행. 돌려받은 객체는 JSON이 되어 화면으로 감
        return departmentService.findById(id);
    }
}
