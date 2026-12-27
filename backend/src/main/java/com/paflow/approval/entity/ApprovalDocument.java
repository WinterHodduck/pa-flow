package com.paflow.approval.entity;

import java.time.LocalDateTime;
import java.util.UUID;

import com.paflow.common.exception.InvalidStatusException;
import com.paflow.employee.entity.Employee;

import jakarta.persistence.*;

/*
 * [폴더] approval/entity : 결재 - DB 테이블의 한 줄을 자바 객체로 표현한 것
 * [역할] 결재 문서. 누가 썼고 지금 어떤 상태인지 알고 있으며, 상태 규칙을 스스로 지킴. 금액은 ExpenseRequest에 있음
 */
@Entity
@Table(name = "approval_document")
public class ApprovalDocument {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "document_id")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "drafter_id")
    private Employee drafter;

    @Column(name = "document_no", nullable = false, length = 20)
    private String documentNo;

    @Column(name = "title", nullable = false, length = 100)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 10)
    private DocumentStatus status;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Version
    @Column(name = "version", nullable = false)
    private Integer version;

    // [역할] JPA가 DB에서 꺼낸 값을 담을 객체를 만들 때 쓰는 빈 생성자
    protected ApprovalDocument() {

    }

    // [역할] 값을 꺼내는 메서드들 (getter). private 필드를 바깥에서 읽을 수 있게 해 줌
    public Integer getId() {
        return id;
    }

    public Employee getDrafter() {
        return drafter;
    }

    public String getDocumentNo() {
        return documentNo;
    }

    public String getTitle() {
        return title;
    }

    public DocumentStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public Integer getVersion() {
        return version;
    }

    // [역할] 새 문서를 만듦. 항상 작성 중(DRAFT)으로 시작
    public static ApprovalDocument createDraft(Employee drafter, String title) {

        ApprovalDocument document = new ApprovalDocument();
        document.drafter = drafter;
        document.title = title;
        document.status = DocumentStatus.DRAFT;
        document.createdAt = LocalDateTime.now();

        document.documentNo = "TMP-" + UUID.randomUUID().toString().substring(0, 16);
        return document;
    }

    // [역할] 진짜 문서 번호를 붙임 (예: EXP-2026-000007). DB가 id를 정해 준 다음에 부름
    public void assignDocumentNo() {

        this.documentNo = String.format("EXP-%d-%06d", this.createdAt.getYear(), this.id);
    }

    // [역할] 상태를 바꾸는 유일한 통로. 갈 수 없는 상태면 오류(409)
    private void changeStatus(DocumentStatus next, String action) {
        if (!this.status.canMoveTo(next)) {

            throw new InvalidStatusException((action + "할 수 없는 상태입니다. 현재 상태: " + this.status));
        }
        this.status = next;
    }

    // [역할] 상신: 작성 중 → 결재 중
    public void submit() {
        changeStatus(DocumentStatus.PENDING, "상신");
        this.submittedAt = LocalDateTime.now();
    }

    // [역할] 최종 승인: 결재 중 → 승인
    public void approve() {
        changeStatus(DocumentStatus.APPROVED, "최종 승인");
        this.completedAt = LocalDateTime.now();
    }

    // [역할] 반려: 결재 중 → 반려
    public void reject() {
        changeStatus(DocumentStatus.REJECTED, "반려");
        this.completedAt = LocalDateTime.now();
    }

    // [역할] 회수: 결재 중 → 회수
    public void cancel() {
        changeStatus(DocumentStatus.CANCELED, "회수");
        this.completedAt = LocalDateTime.now();
    }
}
