package com.paflow.employee.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.paflow.employee.entity.Department;

public interface DepartmentRepository extends JpaRepository<Department, Integer> {

    @Query("select d from Department d left join fetch d.parent order by d.id")
    List<Department> findAllWithParent();

    @Query("select d from Department d left join fetch d.parent where d.id = :id")
    Optional<Department> findByIdWithParent(@Param("id") Integer id);

    // 부서 이름으로 찾기(재무팀 찾기용). 메서드 이름 쿼리라 @Query, @Param 모두 필요 없음
    Optional<Department> findByName(String name);
}
