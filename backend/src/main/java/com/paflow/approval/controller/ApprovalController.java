package com.paflow.approval.controller;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.paflow.approval.dto.PendingApprovalResponse;
import com.paflow.approval.service.DocumentQueryService;
import com.paflow.security.CustomUserDetails;

@RestController
@RequestMapping("/api/approvals")
public class ApprovalController {

    private final DocumentQueryService queryService;

    public ApprovalController(DocumentQueryService queryService) {
        this.queryService = queryService;
    }

    @GetMapping("/pending")
    public List<PendingApprovalResponse> findPending(@AuthenticationPrincipal CustomUserDetails user) {
        return queryService.findPending(user.getEmployeeId());
    }

}
