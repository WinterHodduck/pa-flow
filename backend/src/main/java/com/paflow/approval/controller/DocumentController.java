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

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final ApprovalService approvalService;
    private final DocumentQueryService queryService;

    public DocumentController(ApprovalService approvalService, DocumentQueryService queryService) {
        this.approvalService = approvalService;
        this.queryService = queryService;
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

    // 본문: {"opinion": "확인했습니다"} (의견은 선택). 결과는 200 + 문서와 결재선
    // 결재자는 본문으로 받지 않음 → 세션의 로그인한 사람(user)이 결재자. 남의 이름으로 승인하는 것을 막음
    @PostMapping("/{id}/approve")
    public DocumentDetailResponse approve(@PathVariable("id") Integer id,
            @AuthenticationPrincipal CustomUserDetails user,
            @RequestBody @Valid ApproveRequest request) {
        // request.opinion() : recored의 geter는 get이 안 붙음
        return approvalService.approve(id, user.getEmployeeId(), request.opinion());
    }

    // POST /api/documents/{id}/reject : 반려
    // 본문: {"opinion": "증빙 부족"} (사유 필수 → 비면 @Valid가 400)
    @PostMapping("/{id}/reject")
    public DocumentDetailResponse reject(@PathVariable("id") Integer id,
            @AuthenticationPrincipal CustomUserDetails user,
            @RequestBody @Valid RejectRequest request) {
        return approvalService.reject(id, user.getEmployeeId(), request.opinion());
    }

    // POST /api/documents/{id}/cancel : 회수
    // 본문 없음 (상신과 같은 모양). 기안자 본인만, 아무도 승인 전일 때만
    @PostMapping("/{id}/cancel")
    public DocumentDetailResponse cancel(@PathVariable("id") Integer id,
            @AuthenticationPrincipal CustomUserDetails user) {
        return approvalService.cancel(id, user.getEmployeeId());
    }

    @GetMapping("/{id}")
    public DocumentDetailResponse findById(@PathVariable("id") Integer id,
            @AuthenticationPrincipal CustomUserDetails user) {
        return queryService.findDetail(id, user.getEmployeeId());
    }

    @GetMapping
    public PageResponse<DocumentSummaryResponse> findMine(
            @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.DESC) Pageable pageable,
            @AuthenticationPrincipal CustomUserDetails user) {
        return queryService.findMine(user.getEmployeeId(), pageable);
    }

}
