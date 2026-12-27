package com.paflow.approval.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.paflow.approval.entity.ApprovalDocument;
import com.paflow.approval.entity.DocumentStatus;
import com.paflow.approval.entity.ExpenseRequest;

/*
 * [폴더] approval/dto : 결재 - 화면과 주고받는 데이터의 모양
 * [역할] 화면에 보내는 문서 정보. 문서와 지출 내역을 합친 것
 */
public record DocumentResponse(Integer id, String documentNo, String title, DocumentStatus status,
        Integer drafterId, String drafterName, Integer budgetId, BigDecimal amount,
        String purpose, LocalDate expenseDate, LocalDateTime createdAt) {

    // [역할] 화면에 보낼 모양으로 바꿈 (Entity → DTO)
    public static DocumentResponse from(ApprovalDocument document, ExpenseRequest expense) {

        return new DocumentResponse(document.getId(), document.getDocumentNo(), document.getTitle(),
                document.getStatus(), document.getDrafter().getId(), document.getDrafter().getName(),
                expense.getBudget().getId(), expense.getAmount(), expense.getPurpose(), expense.getExpenseDate(),
                document.getCreatedAt());
    }
}
