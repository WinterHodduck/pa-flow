package com.paflow.approval.dto;

import java.time.LocalDateTime;

import com.paflow.approval.entity.ApprovalLine;
import com.paflow.approval.entity.LineStatus;

/*
 * [폴더] approval/dto : 결재 - 화면과 주고받는 데이터의 모양
 * [역할] 화면에 보내는 결재선 한 줄: 몇 차, 누가, 상태, 의견
 */
public record ApprovalLineResponse(Integer lineId, int stepNo, String approverName, Integer approverId,
        LineStatus status, LocalDateTime actedAt, String opinion) {

    // [역할] 화면에 보낼 모양으로 바꿈 (Entity → DTO)
    public static ApprovalLineResponse from(ApprovalLine line) {
        return new ApprovalLineResponse(line.getId(), line.getStepNo(), line.getApprover().getName(),
                line.getApprover().getId(), line.getStatus(), line.getActedAt(), line.getOpinion());
    }
}
