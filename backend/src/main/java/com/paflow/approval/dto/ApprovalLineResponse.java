package com.paflow.approval.dto;

import java.time.LocalDateTime;

import com.paflow.approval.entity.ApprovalLine;
import com.paflow.approval.entity.LineStatus;

public record ApprovalLineResponse(Integer lineId, int stepNo, String approverName, LineStatus status,
        LocalDateTime actedAt, String opinion) {

    public static ApprovalLineResponse from(ApprovalLine line) {
        return new ApprovalLineResponse(line.getId(), line.getStepNo(), line.getApprover().getName(), line.getStatus(),
                line.getActedAt(), line.getOpinion());
    }
}
