package com.paflow.approval.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RejectRequest(
        @NotBlank(message = "반려 사유를 입력해주세요") @Size(max = 200, message = "반려 사유는 200자 이하입니다") String opinion) {

}
