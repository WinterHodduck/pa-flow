package com.paflow.approval.dto;

import jakarta.validation.constraints.Size;

/*
 * [폴더] approval/dto : 결재 - 화면과 주고받는 데이터의 모양
 * [역할] 승인할 때 화면이 보내는 값. 의견은 없어도 됨
 */
public record ApproveRequest(
        @Size(max = 200, message = "의견은 200자 이하입니다") String opinion) {

}
