package com.paflow.approval.repository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.paflow.approval.entity.ApprovalRule;

public interface ApprovalRuleRepository extends JpaRepository<ApprovalRule, Integer> {

    // 메서드 이름을 DB 쿼리문으로 설정
    List<ApprovalRule> findByMinAmountLessThanEqualOrderByStepNoAsc(BigDecimal amount);
}
