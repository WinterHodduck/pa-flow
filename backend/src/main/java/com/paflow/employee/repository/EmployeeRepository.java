package com.paflow.employee.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.paflow.employee.entity.Employee;

// repository 파일은 따로 구현하지 않아도 JPARepository에 구현할 객체와 PK 타입을 넘겨주면 JPA가 알아서 구현체를 넣어줌
public interface EmployeeRepository extends JpaRepository<Employee, Integer> {

    // @Query: 실행할 쿼리를 직접 작성, 이 쿼리는 SQL이 아니라 JPQL이므로 Entity와 필드 이름으로 작성
    @Query("select e from Employee e join fetch e.department")
    List<Employee> findAllWithDepartment();

    @Query("select e from Employee e join fetch e.department where e.id = :id")
    Optional<Employee> findByIdWithDepartment(@Param("id") Integer id);
}
