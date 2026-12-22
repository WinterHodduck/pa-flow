package com.paflow.approval.dto;

import java.time.LocalDateTime;

import com.paflow.approval.entity.ApprovalLine;

public record PendingApprovalResponse(Integer documentId, String documentNo, String title,
        String drafterName, int stepNo, LocalDateTime submittedAt) {

    public static PendingApprovalResponse from(ApprovalLine line) {
        return new PendingApprovalResponse(line.getDocument().getId(), line.getDocument().getDocumentNo(),
                line.getDocument().getTitle(), line.getDocument().getDrafter().getName(), line.getStepNo(),
                line.getDocument().getSubmittedAt());
    }
}
