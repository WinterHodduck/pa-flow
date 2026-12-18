package com.paflow.employee.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.paflow.employee.entity.Employee;

// repository 파일은 따로 구현하지 않아도 JPARepository에 구현할 객체와 PK 타입을 넘겨주면 JPA가 알아서 구현체를 넣어줌
public interface EmployeeRepository extends JpaRepository<Employee, Integer> {

    // value: 실제 데이터를 가져오는 쿼리 (직원 + 부서를 fetch join)
    // countQuery: 전체 개수를 세는 쿼리. 개수만 세면 되므로 부서 join이 필요 없음
    // 매개변수 Pageable: Spring Data가 이걸 보고 value 쿼리 뒤에 정렬(order by)과
    // LIMIT/OFFSET을 자동으로 붙여 줍니다.
    @Query(value = "select e from Employee e join fetch e.department", countQuery = "select count(e) from Employee e")
    Page<Employee> findAllWithDepartment(Pageable pageable);

    @Query("select e from Employee e join fetch e.department where e.id = :id")
    Optional<Employee> findByIdWithDepartment(@Param("id") Integer id);

    // 로그인용: 이메일로 직원을 찾으면서 역할(roles)과 부서(department)까지 한 번에 가져옴
    // left join fetch e.roles : 역할은 "여러 개"인 컬렉션. 역할이 없는 직원도 찾을 수 있게 left
    // join fetch e.department : 4-3의 "내 정보" API에서 부서 이름을 쓰기 위해
    // 이메일은 UNIQUE라 결과는 최대 1명 → Optional
    @Query("""
            select e from Employee e
            join fetch e.department
            left join fetch e.roles
            where e.email = :email
            """)
    Optional<Employee> findByEmailWithRoles(@Param("email") String email);

    // @Query를 이용하여 직접 쿼리문을 작성하는 위 코드들과는 다르게
    // 메서드 이름을 규칙대로 지어 Spring Data로 하여금 직접 쿼리를 만들어 주는 방식
    List<Employee> findByStatusOrderByIdAsc(String status);

    // 이미 findByEmailWithRoles가 있지만 그건 부서 테이블과 fetch join이 되어 있고
    // 어차피 실패 횟수만 바꿀거라면 그냥 가볍게 쿼리문을 다룰 수 있는 메서드를 하나 만들어 놓자
    Optional<Employee> findByEmail(String emmail);
}
