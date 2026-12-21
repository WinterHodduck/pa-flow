package com.paflow.approval.entity;

import java.math.BigDecimal;

import jakarta.persistence.*;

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

    protected ApprovalRule() {

    }

}
