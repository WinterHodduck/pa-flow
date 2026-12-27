package com.paflow.approval.dto;

import java.time.LocalDateTime;

import com.paflow.approval.entity.ApprovalLine;

/*
 * [폴더] approval/dto : 결재 - 화면과 주고받는 데이터의 모양
 * [역할] 결재함 목록의 한 줄: 문서 제목, 기안자, 내가 몇 차인지
 */
public record PendingApprovalResponse(Integer documentId, String documentNo, String title,
        String drafterName, int stepNo, LocalDateTime submittedAt) {

    // [역할] 화면에 보낼 모양으로 바꿈 (Entity → DTO)
    public static PendingApprovalResponse from(ApprovalLine line) {
        return new PendingApprovalResponse(line.getDocument().getId(), line.getDocument().getDocumentNo(),
                line.getDocument().getTitle(), line.getDocument().getDrafter().getName(), line.getStepNo(),
                line.getDocument().getSubmittedAt());
    }
}
