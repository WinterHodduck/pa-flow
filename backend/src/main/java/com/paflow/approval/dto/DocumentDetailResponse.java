package com.paflow.approval.dto;

import java.util.List;

import com.paflow.approval.entity.ApprovalDocument;
import com.paflow.approval.entity.ApprovalLine;
import com.paflow.approval.entity.ExpenseRequest;

public record DocumentDetailResponse(DocumentResponse document, List<ApprovalLineResponse> lines) {

    public static DocumentDetailResponse from(ApprovalDocument document, ExpenseRequest expense,
            List<ApprovalLine> lines) {
        return new DocumentDetailResponse(
                // 같은 코드를 두번 쓰지 않기 위한 메서드 호출
                DocumentResponse.from(document, expense),
                lines.stream().map(ApprovalLineResponse::from)
                        .toList());
    }
}
