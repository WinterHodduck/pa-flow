package com.paflow.approval.entity;

import java.time.LocalDateTime;

import com.paflow.common.exception.InvalidStatusException;
import com.paflow.employee.entity.Employee;

import jakarta.persistence.*;

@Entity
@Table(name = "approval_line")
public class ApprovalLine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "line_id")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "document_id")
    private ApprovalDocument document;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "approver_id")
    private Employee approver;

    @Column(name = "step_no", nullable = false)
    private int stepNo;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 10)
    private LineStatus status;

    @Column(name = "acted_at", nullable = true)
    private LocalDateTime actedAt;

    @Column(name = "opinion", nullable = true, length = 200)
    private String opinion;

    protected ApprovalLine() {

    }

    public Integer getId() {
        return id;
    }

    public ApprovalDocument getDocument() {
        return document;
    }

    public Employee getApprover() {
        return approver;
    }

    public int getStepNo() {
        return stepNo;
    }

    public LineStatus getStatus() {
        return status;
    }

    public LocalDateTime getActedAt() {
        return actedAt;
    }

    public String getOpinion() {
        return opinion;
    }

    public ApprovalLine(ApprovalDocument document, Employee approver, int stepNo, LineStatus status) {
        this.document = document;
        this.approver = approver;
        this.stepNo = stepNo;
        this.status = status;
    }

    // 승인: 지금 내 차례(PENDING)일 때만
    public void approve(String opinion) {
        if (this.status != LineStatus.PENDING) {
            throw new InvalidStatusException("승인할 수 없는 결재선 상태입니다. 현재 상태: " + this.status);
        }
        this.status = LineStatus.APPROVED;
        this.actedAt = LocalDateTime.now();
        this.opinion = opinion;
    }

    public void reject(String opinion) {
        if (this.status != LineStatus.PENDING) {
            throw new InvalidStatusException("반려할 수 없는 결재선 상태입니다. 현재 상태: " + this.status);
        }
        this.status = LineStatus.REJECTED;
        this.actedAt = LocalDateTime.now();
        this.opinion = opinion;
    }

    public void activate() {
        if (this.status != LineStatus.PENDING) {
            throw new InvalidStatusException("차례를 넘겨받을 수 없는 결재선 상태입니다. 현재 상태: " + this.status);
        }
        this.status = LineStatus.PENDING;
    }

    public void skip() {
        if (this.status != LineStatus.PENDING && this.status != LineStatus.WAITING) {
            throw new InvalidStatusException("건너뛸 수 없는 결재선 상태입니다. 현재 상태: " + this.status);
        }
        this.status = LineStatus.SKIPPED;
    }

}
