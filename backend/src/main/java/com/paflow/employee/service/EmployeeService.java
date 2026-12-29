package com.paflow.employee.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.paflow.common.dto.PageResponse;
import com.paflow.common.exception.ResourceNotFoundException;
import com.paflow.employee.dto.AdminEmployeeResponse;
import com.paflow.employee.dto.EmployeeResponse;
import com.paflow.employee.entity.Employee;
import com.paflow.employee.repository.EmployeeRepository;

/*
 * [폴더] employee/service : 직원과 부서 - 업무 규칙을 처리하는 곳. 권한, 상태, 순서를 판단함
 * [역할] 직원 조회와 계정 잠금 풀기를 처리함
 */
// @Service: 서비스 계층임을 알려주는 어노테이션
// 이걸 붙이면 서버가 켜질 때 스프링이 이 클래스의 객체를 자동으로 만들어 스프링 컨테이너에 보관함. 그 객체를 Bean이라고 함
@Service
public class EmployeeService {

    // 객체를 만드는 줄이 아니라 빈 자리만 준비하는 줄. 이 자리는 아래의 생성자가 채움
    private final EmployeeRepository employeeRepository;

    // [역할] 필요한 부품을 스프링이 넣어 주는 생성자 (생성자 주입)
    // 생성자의 괄호는 "나를 만들려면 이게 필요하다"는 주문서
    // 스프링이 서버를 시작할 때 컨테이너에 있는 EmployeeRepository Bean을 꺼내 이 생성자에 넣어 줌
    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository; // 왼쪽은 내 필드, 오른쪽은 방금 받은 값
    }

    // [역할] 직원 목록 (페이지로 나눔)
    // readOnly = true: 읽기 전용이라 변경 감지가 일어나지 않음
    // Pageable: 몇 페이지를 몇 개씩 볼지 적은 주문서. 화면이 주소에 적은 값(?page=1&size=10)으로 컨트롤러에서 만들어져 들어옴
    @Transactional(readOnly = true)
    public PageResponse<EmployeeResponse> findAll(Pageable pageable) {

        // 직원 목록을 한 페이지만큼 조회. 전체 개수와 전체 페이지 수도 함께 담겨 있음
        Page<Employee> employeePage = employeeRepository.findAllWithDepartment(pageable);

        // 직원 하나하나에 from을 실행해 응답용 객체로 바꿈. 바꾼 뒤에도 여전히 Page
        // Page는 자체 map이 있어서 stream()이 필요 없음
        Page<EmployeeResponse> responsePage = employeePage.map(EmployeeResponse::from);

        // 스프링의 Page를 우리가 정한 모양(common/dto/PageResponse)으로 바꿔 화면에 필요한 정보만 보냄
        return PageResponse.from(responsePage);
    }

    // [역할] 직원 한 명. 없으면 404
    // 조회한 직원이 있으면 응답용 객체로 바꿔 반환하고, 없으면 예외를 던짐
    @Transactional(readOnly = true)
    public EmployeeResponse findById(Integer id) {
        Employee employee = employeeRepository.findByIdWithDepartment(id)

                .orElseThrow(() -> new ResourceNotFoundException("직원을 찾을 수 없습니다. id=" + id));

        return EmployeeResponse.from(employee);
    }

    // [역할] 잠긴 직원 목록
    // 상태가 LOCKED인 직원을 번호 오름차순으로 조회해 관리자용 응답 객체의 리스트로 바꿈
    @Transactional(readOnly = true)
    public List<AdminEmployeeResponse> findLocked() {
        return employeeRepository.findByStatusOrderByIdAsc("LOCKED")
                .stream()
                .map(AdminEmployeeResponse::from)
                .toList();
    }

    // [역할] 잠긴 계정을 풂. 없는 직원이면 404
    // 상태 데이터를 바꾸는 메서드라 변경 감지가 필요하므로 readOnly = true를 붙이지 않음
    @Transactional
    public AdminEmployeeResponse unlock(Integer id) {

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("직원을 찾을 수 없습니다. id=" + id));

        // 상태를 ACTIVE로 바꾸고 실패 횟수를 0으로 초기화. save()가 없어도 변경 감지로 저장됨
        employee.unlock();

        // 풀린 사람은 일반 직원이지만 이 결과를 보는 사람은 관리자라서 관리자용 응답에 담아 반환
        return AdminEmployeeResponse.from(employee);
    }
}