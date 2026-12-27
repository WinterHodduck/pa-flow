package com.paflow.approval.dto;

import java.time.LocalDateTime;

import com.paflow.approval.entity.ApprovalDocument;
import com.paflow.approval.entity.DocumentStatus;

/*
 * [폴더] approval/dto : 결재 - 화면과 주고받는 데이터의 모양
 * [역할] 목록에 보여 줄 문서의 요약. 금액 같은 자세한 내용은 뺌
 */
public record DocumentSummaryResponse(Integer id, String documentNo, String title,
        DocumentStatus status, LocalDateTime createdAt, LocalDateTime submittedAt,
        LocalDateTime completedAt) {

    // [역할] 화면에 보낼 모양으로 바꿈 (Entity → DTO)
    public static DocumentSummaryResponse from(ApprovalDocument document) {
        return new DocumentSummaryResponse(document.getId(), document.getDocumentNo(), document.getTitle(),
                document.getStatus(), document.getCreatedAt(), document.getSubmittedAt(), document.getCompletedAt());
    }
}
