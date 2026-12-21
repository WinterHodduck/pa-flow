package com.paflow.approval.dto;

import jakarta.validation.constraints.Size;

public record ApproveRequest(
        @Size(max = 200, message = "의견은 200자 이하입니다") String opinion) {

}
