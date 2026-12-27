package com.paflow.approval.controller;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.paflow.approval.dto.ApproveRequest;
import com.paflow.approval.dto.CreateDocumentRequest;
import com.paflow.approval.dto.DocumentDetailResponse;
import com.paflow.approval.dto.DocumentResponse;
import com.paflow.approval.dto.RejectRequest;
import com.paflow.approval.service.ApprovalService;
import com.paflow.approval.service.DocumentQueryService;
import com.paflow.security.CustomUserDetails;
import com.paflow.approval.dto.DocumentSummaryResponse;
import com.paflow.common.dto.PageResponse;

import jakarta.validation.Valid;

/*
 * [폴더] approval/controller : 결재 - 요청을 받는 창구. 주소(URL)와 메서드를 연결하고 실제 일은 Service에 맡김
 * [역할] 지출결의서 창구: 작성, 상신, 승인, 반려, 회수, 조회
 */
@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final ApprovalService approvalService;
    private final DocumentQueryService queryService;

    // [역할] 필요한 부품을 스프링이 넣어 주는 생성자 (생성자 주입)
    public DocumentController(ApprovalService approvalService, DocumentQueryService queryService) {
        this.approvalService = approvalService;
        this.queryService = queryService;
    }

    // [역할] 문서 작성. 성공하면 201
    @PostMapping
    public ResponseEntity<DocumentResponse> create(@AuthenticationPrincipal CustomUserDetails user,
            @RequestBody @Valid CreateDocumentRequest request) {
        DocumentResponse response = approvalService.create(user.getEmployeeId(), request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // [역할] 상신: 결재를 올림
    @PostMapping("/{id}/submit")
    public DocumentDetailResponse submit(@PathVariable("id") Integer id,
            @AuthenticationPrincipal CustomUserDetails user) {
        return approvalService.submit(id, user.getEmployeeId());
    }

    // [역할] 승인
    @PostMapping("/{id}/approve")
    public DocumentDetailResponse approve(@PathVariable("id") Integer id,
            @AuthenticationPrincipal CustomUserDetails user,
            @RequestBody @Valid ApproveRequest request) {

        return approvalService.approve(id, user.getEmployeeId(), request.opinion());
    }

    // [역할] 반려. 사유가 꼭 필요함
    @PostMapping("/{id}/reject")
    public DocumentDetailResponse reject(@PathVariable("id") Integer id,
            @AuthenticationPrincipal CustomUserDetails user,
            @RequestBody @Valid RejectRequest request) {
        return approvalService.reject(id, user.getEmployeeId(), request.opinion());
    }

    // [역할] 회수: 기안자가 올린 문서를 거둠
    @PostMapping("/{id}/cancel")
    public DocumentDetailResponse cancel(@PathVariable("id") Integer id,
            @AuthenticationPrincipal CustomUserDetails user) {
        return approvalService.cancel(id, user.getEmployeeId());
    }

    // [역할] 문서 하나를 결재선과 함께 자세히 봄
    @GetMapping("/{id}")
    public DocumentDetailResponse findById(@PathVariable("id") Integer id,
            @AuthenticationPrincipal CustomUserDetails user) {
        return queryService.findDetail(id, user.getEmployeeId());
    }

    // [역할] 내가 쓴 문서 목록 (최신순, 10건씩)
    @GetMapping
    public PageResponse<DocumentSummaryResponse> findMine(
            @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.DESC) Pageable pageable,
            @AuthenticationPrincipal CustomUserDetails user) {
        return queryService.findMine(user.getEmployeeId(), pageable);
    }

}
