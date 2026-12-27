package com.paflow.approval.entity;

import java.time.LocalDateTime;

import com.paflow.common.exception.InvalidStatusException;
import com.paflow.employee.entity.Employee;

import jakarta.persistence.*;

/*
 * [폴더] approval/entity : 결재 - DB 테이블의 한 줄을 자바 객체로 표현한 것
 * [역할] 결재선의 한 줄: 이 문서를 몇 번째로 누가 결재하고, 지금 상태가 무엇인지
 */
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

    // [역할] 값을 꺼내는 메서드들 (getter). private 필드를 바깥에서 읽을 수 있게 해 줌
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

    // [역할] JPA가 DB에서 꺼낸 값을 담을 객체를 만들 때 쓰는 빈 생성자
    protected ApprovalLine() {

    }

    // [역할] 값을 모두 받아서 새로 만드는 생성자
    public ApprovalLine(ApprovalDocument document, Employee approver, int stepNo, LineStatus status) {
        this.document = document;
        this.approver = approver;
        this.stepNo = stepNo;
        this.status = status;
    }

    // [역할] 이 줄을 승인함. 내 차례(PENDING)일 때만
    public void approve(String opinion) {
        if (this.status != LineStatus.PENDING) {
            throw new InvalidStatusException("승인할 수 없는 결재선 상태입니다. 현재 상태: " + this.status);
        }
        this.status = LineStatus.APPROVED;
        this.actedAt = LocalDateTime.now();
        this.opinion = opinion;
    }

    // [역할] 이 줄을 반려함. 내 차례일 때만
    public void reject(String opinion) {
        if (this.status != LineStatus.PENDING) {
            throw new InvalidStatusException("반려할 수 없는 결재선 상태입니다. 현재 상태: " + this.status);
        }
        this.status = LineStatus.REJECTED;
        this.actedAt = LocalDateTime.now();
        this.opinion = opinion;
    }

    // [역할] 차례를 넘겨받음: 대기 → 내 차례
    public void activate() {
        if (this.status != LineStatus.WAITING) {
            throw new InvalidStatusException("차례를 넘겨받을 수 없는 결재선 상태입니다. 현재 상태: " + this.status);
        }
        this.status = LineStatus.PENDING;
    }

    // [역할] 처리할 필요가 없어진 줄을 생략으로 바꿈
    public void skip() {
        if (this.status != LineStatus.PENDING && this.status != LineStatus.WAITING) {
            throw new InvalidStatusException("건너뛸 수 없는 결재선 상태입니다. 현재 상태: " + this.status);
        }
        this.status = LineStatus.SKIPPED;
    }

}
