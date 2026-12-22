package com.paflow.budget.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.paflow.budget.entity.BudgetTransaction;

public interface BudgetTransactionRepository extends JpaRepository<BudgetTransaction, Integer> {

}
