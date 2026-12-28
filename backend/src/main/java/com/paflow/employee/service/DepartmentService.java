package com.paflow.employee.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.paflow.common.exception.ResourceNotFoundException;
import com.paflow.employee.dto.DepartmentResponse;
import com.paflow.employee.entity.Department;
import com.paflow.employee.repository.DepartmentRepository;

/*
 * [폴더] employee/service : 직원과 부서 - 업무 규칙을 처리하는 곳. 권한, 상태, 순서를 판단함
 * [역할] 부서 조회를 처리함
 */
// @Service: 이 클래스가 서비스 계층임을 알리는 어노테이션
// 서버가 켜질 때 스프링이 이 클래스의 객체를 하나 만들어 관리함. 이런 객체를 Bean(빈)이라고 함
@Service
public class DepartmentService {

    // 앞서 만든 Repository를 필드로 가짐. final이라 생성자에서 한 번 넣으면 바뀌지 않음
    // Repository는 인터페이스라서 new로 직접 만들 수 없고, 스프링이 만든 구현 객체를 받아야 함
    private final DepartmentRepository departmentRepository;

    // [역할] 필요한 부품을 스프링이 넣어 주는 생성자 (생성자 주입)
    // 생성자는 new로 객체를 만들 때 실행되는데, 그 new를 우리가 아니라 스프링이 대신 해 줌
    // 이렇게 필요한 부품을 바깥에서 넣어 주는 것을 의존성 주입(DI)이라고 함
    // 주입받는 것은 Service, Repository 같은 Bean뿐. DTO처럼 데이터를 담는 객체는 필요할 때 직접 new로 만듦
    public DepartmentService(DepartmentRepository departmentRepository) {
        this.departmentRepository = departmentRepository;
    }

    // [역할] 부서 전체 목록
    // @Transactional: 메서드 안의 DB 작업을 하나로 묶어 모두 성공하거나 모두 취소함
    // readOnly = true: 조회만 하므로 바뀐 값을 찾아 저장하는 일(변경 감지)을 생략하게 함
    @Transactional(readOnly = true)
    public List<DepartmentResponse> findAll() { // DepartmentResponse 객체 여러 개를 반환
        return departmentRepository.findAllWithParent() // Repository의 메서드 실행. 결과는 Department 리스트
                .stream() // 리스트의 요소를 하나하나 컨베이어 벨트에 올림
                .map(DepartmentResponse::from) // 하나마다 from을 실행해 DepartmentResponse로 바꿈. d -> DepartmentResponse.from(d)와 같음
                .toList(); // 나온 결과물을 다시 리스트로 만듦
    }

    // [역할] 부서 하나. 없으면 404
    @Transactional(readOnly = true)
    public DepartmentResponse findById(Integer id) { // 부서 하나를 응답용 객체에 담아 반환
        // 반환값이 Optional이라 값이 없을 때 할 일을 정해야 함
        // 받은 id에 해당하는 부서가 없으면 예외를 던짐. () -> 뒤의 코드는 값이 없을 때만 실행됨
        // 던진 예외는 GlobalExceptionHandler가 받아서 404 응답으로 바꿈
        Department department = departmentRepository.findByIdWithParent(id)
                .orElseThrow(() -> new ResourceNotFoundException("부서를 찾을 수 없습니다. id= " + id));
        // 부서가 있으면 응답용 객체에 담아 반환
        return DepartmentResponse.from(department);
    }
}
