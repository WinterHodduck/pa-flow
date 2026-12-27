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
public interface EmployeeRepository extends JpaRepository<Employee, Integer> {

    // [역할] 직원 목록을 부서와 함께 페이지로 나눠 가져옴
    @Query(value = "select e from Employee e join fetch e.department", countQuery = "select count(e) from Employee e")
    Page<Employee> findAllWithDepartment(Pageable pageable);

    // [역할] 직원 한 명을 부서와 함께 가져옴
    @Query("select e from Employee e join fetch e.department where e.id = :id")
    Optional<Employee> findByIdWithDepartment(@Param("id") Integer id);

    // [역할] 이메일로 직원을 찾음. 부서와 역할까지 함께. 로그인할 때 씀
    @Query("""
            select e from Employee e
            join fetch e.department
            left join fetch e.roles
            where e.email = :email
            """)
    Optional<Employee> findByEmailWithRoles(@Param("email") String email);

    // [역할] 상태로 직원을 찾음 (예: 잠긴 직원)
    List<Employee> findByStatusOrderByIdAsc(String status);

    // [역할] 이메일로 직원만 찾음. 로그인 실패를 기록할 때 씀
    Optional<Employee> findByEmail(String email);
}
