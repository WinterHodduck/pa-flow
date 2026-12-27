package com.paflow.approval.controller;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.paflow.approval.dto.PendingApprovalResponse;
import com.paflow.approval.service.DocumentQueryService;
import com.paflow.security.CustomUserDetails;

/*
 * [폴더] approval/controller : 결재 - 요청을 받는 창구. 주소(URL)와 메서드를 연결하고 실제 일은 Service에 맡김
 * [역할] 결재함 창구
 */
@RestController
@RequestMapping("/api/approvals")
public class ApprovalController {

    private final DocumentQueryService queryService;

    // [역할] 필요한 부품을 스프링이 넣어 주는 생성자 (생성자 주입)
    public ApprovalController(DocumentQueryService queryService) {
        this.queryService = queryService;
    }

    // [역할] 지금 내가 결재할 차례인 문서 목록
    @GetMapping("/pending")
    public List<PendingApprovalResponse> findPending(@AuthenticationPrincipal CustomUserDetails user) {
        return queryService.findPending(user.getEmployeeId());
    }

}
