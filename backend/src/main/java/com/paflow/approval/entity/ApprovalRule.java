package com.paflow.approval.entity;

import java.math.BigDecimal;

import jakarta.persistence.*;

/*
 * [폴더] approval/entity : 결재 - DB 테이블의 한 줄을 자바 객체로 표현한 것
 * [역할] 금액별 결재 규칙 한 줄 (예: 100만 원 이상이면 2차는 본부장)
 */
@Entity
@Table(name = "approval_rule")
public class ApprovalRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "rule_id", nullable = false)
    private Integer id;

    @Column(name = "min_amount", nullable = false, precision = 15, scale = 0)
    private BigDecimal minAmount;

    @Column(name = "step_no", nullable = false)
    private int stepNo;

    @Enumerated(EnumType.STRING)
    @Column(name = "approver_type", nullable = false, length = 20)
    private ApproverType approverType;

    // [역할] 값을 꺼내는 메서드들 (getter). private 필드를 바깥에서 읽을 수 있게 해 줌
    public Integer getId() {
        return id;
    }

    public BigDecimal getMinAmount() {
        return minAmount;
    }

    public int getStepNo() {
        return stepNo;
    }

    public ApproverType getApproverType() {
        return approverType;
    }

    // [역할] JPA가 DB에서 꺼낸 값을 담을 객체를 만들 때 쓰는 빈 생성자
    protected ApprovalRule() {

    }

}
