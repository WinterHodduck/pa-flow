package com.paflow.approval.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.paflow.approval.entity.ExpenseRequest;

/*
 * [폴더] approval/repository : 결재 - DB에서 꺼내고 저장하는 곳. 판단은 하지 않음
 * [역할] 지출 내역을 DB에서 꺼내고 저장함. 기본 기능(findById, save)만으로 충분해서 비어 있음
 */
public interface ExpenseRequestRepository extends JpaRepository<ExpenseRequest, Integer> {

}
