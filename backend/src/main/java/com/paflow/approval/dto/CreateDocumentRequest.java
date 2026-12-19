package com.paflow.approval.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateDocumentRequest(
        @NotBlank(message = "제목을 입력해주세요") @Size(max = 100, message = "제목은 100자 이하입니다") String title,
        @NotNull(message = "예산을 선택해주세요") Integer budgetId,
        @NotNull(message = "금액을 입력해주세요") @Positive(message = "금액은 0보다 커야 합니다") BigDecimal amount,
        @NotBlank(message = "목적을 입력해주세요") @Size(max = 500) String purpose,
        @NotNull(message = "지출일을 입력해주세요") LocalDate expenseDate) {

}
