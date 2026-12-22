package com.paflow.approval.dto;

import java.time.LocalDateTime;

import com.paflow.approval.entity.ApprovalDocument;
import com.paflow.approval.entity.DocumentStatus;

public record DocumentSummaryResponse(Integer id, String documentNo, String title,
        DocumentStatus status, LocalDateTime createdAt, LocalDateTime submittedAt,
        LocalDateTime completedAt) {

    public static DocumentSummaryResponse from(ApprovalDocument document) {
        return new DocumentSummaryResponse(document.getId(), document.getDocumentNo(), document.getTitle(),
                document.getStatus(), document.getCreatedAt(), document.getSubmittedAt(), document.getCompletedAt());
    }
}
