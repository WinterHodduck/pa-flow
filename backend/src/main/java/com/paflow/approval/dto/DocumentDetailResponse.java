package com.paflow.approval.dto;

import java.util.List;

import com.paflow.approval.entity.ApprovalDocument;
import com.paflow.approval.entity.ApprovalLine;
import com.paflow.approval.entity.ExpenseRequest;

/*
 * [폴더] approval/dto : 결재 - 화면과 주고받는 데이터의 모양
 * [역할] 문서 상세 화면에 보내는 값: 문서 정보 + 결재선 목록
 */
public record DocumentDetailResponse(DocumentResponse document, List<ApprovalLineResponse> lines) {

    // [역할] 문서, 지출 내역, 결재선을 하나로 묶음
    public static DocumentDetailResponse from(ApprovalDocument document, ExpenseRequest expense,
            List<ApprovalLine> lines) {
        return new DocumentDetailResponse(

                DocumentResponse.from(document, expense),
                lines.stream().map(ApprovalLineResponse::from)
                        .toList());
    }
}
