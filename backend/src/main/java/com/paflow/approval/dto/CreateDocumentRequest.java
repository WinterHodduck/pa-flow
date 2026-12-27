package com.paflow.approval.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/*
 * [폴더] approval/dto : 결재 - 화면과 주고받는 데이터의 모양
 * [역할] 문서를 작성할 때 화면이 보내는 값: 제목, 예산, 금액, 목적, 지출일. 빈칸과 0원 이하를 막음
 */
public record CreateDocumentRequest(
        @NotBlank(message = "제목을 입력해주세요") @Size(max = 100, message = "제목은 100자 이하입니다") String title,
        @NotNull(message = "예산을 선택해주세요") Integer budgetId,
        @NotNull(message = "금액을 입력해주세요") @Positive(message = "금액은 0보다 커야 합니다") BigDecimal amount,
        @NotBlank(message = "목적을 입력해주세요") @Size(max = 500) String purpose,
        @NotNull(message = "지출일을 입력해주세요") LocalDate expenseDate) {

}
