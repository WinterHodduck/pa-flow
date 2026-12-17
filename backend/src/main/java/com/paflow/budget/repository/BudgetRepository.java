package com.paflow.budget.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.paflow.budget.entity.Budget;

public interface BudgetRepository extends JpaRepository<Budget, Integer> {

        // Query가 길어져서 줄바꿈이 필요한 경우, 양 끝을 """로 배치 하고 내용물을 그 안에 작성할 것
        @Query("""
                        select b from Budget b join fetch b.project join fetch b.category
                        where b.year = :year and b.quarter = :quarter
                        order by b.project.id, b.category.id
                        """)
        // 인터페이스는 자동으로 public이라서 앞에 빼도 됨
        List<Budget> findByQuarter(@Param("year") Integer year, @Param("quarter") Integer quarter);

        @Query("""
                            select b from Budget b join fetch b.project join fetch b.category
                            where b.id = :id
                        """)
        // 마찬가지로 인터페이스이기 때문에 public 삭제
        Optional<Budget> findByIdWithDetails(@Param("id") Integer id);
}
