package com.paflow.approval.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.paflow.approval.dto.CreateDocumentRequest;
import com.paflow.approval.dto.DocumentDetailResponse;
import com.paflow.approval.dto.DocumentResponse;
import com.paflow.approval.service.ApprovalService;
import com.paflow.security.CustomUserDetails;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final ApprovalService approvalService;

    public DocumentController(ApprovalService approvalService) {
        this.approvalService = approvalService;
    }

    // POST /api/documents : 지출결의서 작성
    // @AuthenticationPrincipal: 세션의 로그인 정보를 꺼내 줌 (4-3 /api/me와 같음)
    // → 기안자를 요청 본문에서 받지 않음! 본문으로 받으면 남의 이름으로 문서를 쓸 수 있으니까
    // @RequestBody @Valid: 본문 JSON → CreateDocumentRequest, 검증 실패면 400
    // INVALID_INPUT (4-3)
    @PostMapping
    public ResponseEntity<DocumentResponse> create(@AuthenticationPrincipal CustomUserDetails user,
            @RequestBody @Valid CreateDocumentRequest request) {
        DocumentResponse response = approvalService.create(user.getEmployeeId(), request);
        // 201 Created: "새로 만들어졌다". 그냥 객체를 반환하면 200이라 ResponseEntity로 직접 지정
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // POST /api/documents/{id}/submit : 상신
    // 본문 없음 (상신에 필요한 정보는 모두 DB와 세션에 있음). 결과는 200 + 문서와 결재선
    @PostMapping("/{id}/submit")
    public DocumentDetailResponse submit(@PathVariable("id") Integer id,
            @AuthenticationPrincipal CustomUserDetails user) {
        return approvalService.submit(id, user.getEmployeeId());
    }

}
