package com.paflow.approval.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.paflow.approval.entity.ExpenseRequest;

public interface ExpenseRequestRepository extends JpaRepository<ExpenseRequest, Integer> {

}
