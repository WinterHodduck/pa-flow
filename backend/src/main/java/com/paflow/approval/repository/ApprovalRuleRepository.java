package com.paflow.approval.repository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.paflow.approval.entity.ApprovalRule;

/*
 * [폴더] approval/repository : 결재 - DB에서 꺼내고 저장하는 곳. 판단은 하지 않음
 * [역할] 금액별 결재 규칙을 DB에서 꺼냄
 */
public interface ApprovalRuleRepository extends JpaRepository<ApprovalRule, Integer> {

    // [역할] 이 금액에 해당하는 규칙을 1차부터 순서대로 가져옴
    List<ApprovalRule> findByMinAmountLessThanEqualOrderByStepNoAsc(BigDecimal amount);
}
