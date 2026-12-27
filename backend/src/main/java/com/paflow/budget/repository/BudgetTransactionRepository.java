package com.paflow.budget.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.paflow.budget.entity.BudgetTransaction;

/*
 * [폴더] budget/repository : 예산 - DB에서 꺼내고 저장하는 곳. 판단은 하지 않음
 * [역할] 원장을 DB에 저장하고 셈
 */
public interface BudgetTransactionRepository extends JpaRepository<BudgetTransaction, Integer> {

    // [역할] 한 문서의 원장이 몇 줄인지 셈. 테스트에서 확인할 때 씀
    long countByDocumentId(Integer documentId);
}
