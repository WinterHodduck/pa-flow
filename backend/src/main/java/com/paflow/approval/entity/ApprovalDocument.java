package com.paflow.approval.entity;

import java.time.LocalDateTime;
import java.util.UUID;

import com.paflow.common.exception.InvalidStatusException;
import com.paflow.employee.entity.Employee;

import jakarta.persistence.*;

// 결재 문서의 공통 부분 : 누가, 언제, 어떤 상태, 금액 및 목적은 ExpenseRequest에서 다룸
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

    // @Version: UPDATE할 때마다 JPA가 1씩 올리는 번호. 동시 수정 충돌을 막음 (6단계에서 자세히)
    @Version
    @Column(name = "version", nullable = false)
    private Integer version;

    protected ApprovalDocument() {

    }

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

    // static 팩토리 메서드: "작성 중 문서"를 만드는 유일한 방법
    // 새 문서는 항상 DRAFT로 시작한다는 규칙을 여기에 고정 → 바깥에서 상태를 고를 수 없음
    public static ApprovalDocument createDraft(Employee drafter, String title) {
        // protected 생성자도 같은 클래스 안에서는 부를 수 있음
        ApprovalDocument document = new ApprovalDocument();
        document.drafter = drafter;
        document.title = title;
        document.status = DocumentStatus.DRAFT;
        document.createdAt = LocalDateTime.now();

        // UUID.randomUUID(): 거의 겹치지 않는 36자 랜덤 문자열 → 앞 16자만 사용
        // "TMP-"(4자) + 16자 = 20자 → VARCHAR(20)에 딱 맞음
        document.documentNo = "TMP-" + UUID.randomUUID().toString().substring(0, 16);
        return document;
    }

    // 진짜 문서 번호 확정. save() 후 id가 생긴 다음에만 부를 것
    // 필드만 바꾸면 커밋 때 변경 감지가 UPDATE를 실행 (4-6과 같은 원리)
    public void assignDocumentNo() {
        // String.format: 틀(%d, %06d)에 값을 끼워 넣어 문자열을 만듦
        // %d = 정수 그대로, %06d = 6자리로 맞추고 빈 앞자리는 0으로 채움 (7 → 000007)
        // 결과 예: "EXP-2026-000007" (15자)
        this.documentNo = String.format("EXP-%d-%06d", this.createdAt.getYear(), this.id);
    }

    // ===== 상태 전이 (5-3~5-4) =====

    // 모든 상태 변경은 반드시 이 메서드를 거침 → canMoveTo 검사를 빼먹을 수 없음
    // private: 바깥에서 status를 마음대로 못 바꾸게, 이름 있는 업무 메서드(submit 등)만 공개
    // action: 오류 메시지에 쓸 행동 이름 ("상신", "승인" ...)
    private void changeStatus(DocumentStatus next, String action) {
        if (!this.status.canMoveTo(next)) {
            // 상태표에 없는 전이 → 409 INVALID_STATUS (5-1에서 만든 핸들러가 받음)
            throw new InvalidStatusException((action + "할 수 없는 상태입니다. 현재 상태: " + this.status));
        }
        this.status = next;
    }

    // 상신: DRAFT → PENDING, 상신 시각 기록
    // 값만 바꾸면 커밋 때 변경 감지가 UPDATE (save 안 부름)
    public void submit() {
        changeStatus(DocumentStatus.PENDING, "상신");
        this.submittedAt = LocalDateTime.now();
    }

    public void approve() {
        changeStatus(DocumentStatus.APPROVED, "최종 승인");
        this.completedAt = LocalDateTime.now();
    }

    public void reject() {
        changeStatus(DocumentStatus.REJECTED, "반려");
        this.completedAt = LocalDateTime.now();
    }

    public void cancel() {
        changeStatus(DocumentStatus.CANCELED, "회수");
        this.completedAt = LocalDateTime.now();
    }
}
