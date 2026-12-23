package com.paflow.budget.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.paflow.budget.entity.BudgetTransaction;

public interface BudgetTransactionRepository extends JpaRepository<BudgetTransaction, Integer> {

    // 특정 문서 번호로 생긴 원장 줄 수 (테스트에서 "원장이 몇 줄 쌓였나" 확인용)
    // 메서드 이름만으로 스프링이 SELECT COUNT(*) ... WHERE document_id = ? 를 만들어 줌
    long countByDocumentId(Integer documentId);
}
