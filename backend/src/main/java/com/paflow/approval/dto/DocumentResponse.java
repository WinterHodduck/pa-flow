package com.paflow.approval.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.paflow.approval.entity.ApprovalDocument;
import com.paflow.approval.entity.DocumentStatus;
import com.paflow.approval.entity.ExpenseRequest;

// 문서 작성 결과로 돌려줄 응답 모양
// ① 괄호 안 = 응답 JSON에 나갈 칸들 (순서가 곧 생성자의 매개변수 순서)
public record DocumentResponse(Integer id, String documentNo, String title, DocumentStatus status,
        Integer drafterId, String drafterName, Integer budgetId, BigDecimal amount,
        String purpose, LocalDate expenseDate, LocalDateTime createdAt) {

    // ② 중괄호 안 = Entity 두 개를 받아서 응답 상자로 옮겨 담는 메서드
    // static: 객체 없이 DocumentResponse.from(...)으로 부름 (03 문서 31번)
    public static DocumentResponse from(ApprovalDocument document, ExpenseRequest expense) {

        // new DocumentResponse(...): ①이 자동으로 만든 생성자. 괄호 안 칸 순서와 똑같이 넣어야 함
        return new DocumentResponse(document.getId(), document.getDocumentNo(), document.getTitle(),
                document.getStatus(), document.getDrafter().getId(), document.getDrafter().getName(),
                expense.getBudget().getId(), expense.getAmount(), expense.getPurpose(), expense.getExpenseDate(),
                document.getCreatedAt());
    }
}
