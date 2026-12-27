package com.paflow.approval.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/*
 * [폴더] approval/dto : 결재 - 화면과 주고받는 데이터의 모양
 * [역할] 반려할 때 화면이 보내는 값. 사유를 꼭 써야 함
 */
public record RejectRequest(
        @NotBlank(message = "반려 사유를 입력해주세요") @Size(max = 200, message = "반려 사유는 200자 이하입니다") String opinion) {

}
