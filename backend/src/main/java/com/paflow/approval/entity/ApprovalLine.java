package com.paflow.approval.entity;

import java.time.LocalDateTime;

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

}
