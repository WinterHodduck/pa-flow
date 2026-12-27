package com.paflow.employee.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.paflow.employee.entity.Department;

/*
 * [폴더] employee/repository : 직원과 부서 - DB에서 꺼내고 저장하는 곳. 판단은 하지 않음
 * [역할] 부서를 DB에서 꺼냄
 */
public interface DepartmentRepository extends JpaRepository<Department, Integer> {

    // [역할] 모든 부서를 상위 부서와 함께 한 번에 가져옴
    @Query("select d from Department d left join fetch d.parent order by d.id")
    List<Department> findAllWithParent();

    // [역할] 부서 하나를 상위 부서와 함께 가져옴
    @Query("select d from Department d left join fetch d.parent where d.id = :id")
    Optional<Department> findByIdWithParent(@Param("id") Integer id);

    // [역할] 이름으로 부서를 찾음. 재무팀을 찾을 때 씀
    Optional<Department> findByName(String name);
}
