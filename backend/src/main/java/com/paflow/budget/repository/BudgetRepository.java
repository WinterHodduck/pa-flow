package com.paflow.budget.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.paflow.budget.entity.Budget;

/*
 * [폴더] budget/repository : 예산 - DB에서 꺼내고 저장하는 곳. 판단은 하지 않음
 * [역할] 예산을 DB에서 꺼냄
 */
public interface BudgetRepository extends JpaRepository<Budget, Integer> {

        @Query("""
                        select b from Budget b join fetch b.project join fetch b.category
                        where b.year = :year and b.quarter = :quarter
                        order by b.project.id, b.category.id
                        """)

        // [역할] 한 분기의 예산을 프로젝트, 계정과목과 함께 가져옴
        List<Budget> findByQuarter(@Param("year") Integer year, @Param("quarter") Integer quarter);

        @Query("""
                            select b from Budget b join fetch b.project join fetch b.category
                            where b.id = :id
                        """)

        // [역할] 예산 하나를 프로젝트, 계정과목과 함께 가져옴
        Optional<Budget> findByIdWithDetails(@Param("id") Integer id);
}
