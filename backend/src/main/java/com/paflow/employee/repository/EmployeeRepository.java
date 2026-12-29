package com.paflow.employee.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.paflow.employee.entity.Employee;

/*
 * [폴더] employee/repository : 직원과 부서 - DB에서 꺼내고 저장하는 곳. 판단은 하지 않음
 * [역할] 직원을 DB에서 꺼냄
 */
// 인터페이스이므로 메서드를 선언만 한다. 구현은 스프링이 대신 해 줌
// 간단한 쿼리는 메서드 이름만으로 만들 수 있고, join fetch가 필요한 쿼리는 @Query로 직접 작성
public interface EmployeeRepository extends JpaRepository<Employee, Integer> {

    // [역할] 직원 목록을 부서와 함께 페이지로 나눠 가져옴
    // Pageable: 몇 번째 페이지를, 몇 개씩, 어떤 순서로 가져올지 적은 주문서. 페이지 번호는 0부터 시작 (두 번째 페이지 = 1)
    // Page: 조회 결과. 직원 목록과 함께 전체 개수, 전체 페이지 수가 들어 있음
    // join fetch: 소속 부서까지 한 번에 함께 가져옴. 모든 직원에게 부서가 있어서(optional = false) left는 필요 없음
    // countQuery: 전체 페이지 수를 계산하려고 전체 직원 수를 세는 쿼리. 셀 때는 부서가 필요 없어 join fetch를 뺌
    @Query(value = "select e from Employee e join fetch e.department", countQuery = "select count(e) from Employee e")
    Page<Employee> findAllWithDepartment(Pageable pageable);

    // [역할] 직원 한 명을 부서와 함께 가져옴
    // @Param("id"): 인자로 받은 값을 쿼리의 :id 자리에 넣음
    // id에 맞는 직원이 없을 수도 있어서 결과는 0명 혹은 1명. 그래서 Optional이라는 상자에 넣음
    @Query("select e from Employee e join fetch e.department where e.id = :id")
    Optional<Employee> findByIdWithDepartment(@Param("id") Integer id);

    // [역할] 이메일로 직원을 찾음. 부서와 역할까지 함께. 로그인할 때 씀
    // 위와 같은 원리로 email을 통해 직원 한 명을 조회
    // 부서는 누구나 있으므로 join fetch, 역할은 없는 직원도 있을 수 있으므로 left join fetch
    // """ """: 여러 줄의 글자를 그대로 쓰는 문법 (텍스트 블록)
    @Query("""
            select e from Employee e
            join fetch e.department
            left join fetch e.roles
            where e.email = :email
            """)
    Optional<Employee> findByEmailWithRoles(@Param("email") String email);

    // [역할] 상태로 직원을 찾음 (예: 잠긴 직원)
    // 메서드 이름을 조각내서 읽으면
    // findBy(찾아라) + Status(상태가 같은 것을) + OrderById(번호를 기준으로) + Asc(오름차순으로). 내림차순은 Desc
    List<Employee> findByStatusOrderByIdAsc(String status);

    // [역할] 이메일로 직원만 찾음. 로그인 실패를 기록할 때 씀
    // 실패 횟수만 바꿀 때는 부서와 역할이 필요 없어서 직원만 가볍게 조회
    Optional<Employee> findByEmail(String email);
}