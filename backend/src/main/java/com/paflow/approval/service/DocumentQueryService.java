package com.paflow.approval.service;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.paflow.approval.dto.DocumentDetailResponse;
import com.paflow.approval.dto.DocumentSummaryResponse;
import com.paflow.approval.dto.PendingApprovalResponse;
import com.paflow.approval.entity.ApprovalDocument;
import com.paflow.approval.entity.ApprovalLine;
import com.paflow.approval.entity.ExpenseRequest;
import com.paflow.approval.entity.LineStatus;
import com.paflow.approval.repository.ApprovalDocumentRepository;
import com.paflow.approval.repository.ApprovalLineRepository;
import com.paflow.approval.repository.ExpenseRequestRepository;
import com.paflow.common.dto.PageResponse;
import com.paflow.common.exception.ResourceNotFoundException;

// 결재 문서 "조회 전용" 서비스
// 클래스에 @Transactional(readOnly = true)를 붙이면 모든 메서드에 적용됨
// readOnly: 값을 바꾸지 않으니 변경 감지(스냅샷 비교)를 생략 → 조금 더 가벼움 (3단계)
// LAZY 필드(getDrafter().getName() 등)를 꺼낼 수 있도록 트랜잭션은 꼭 필요 (open-in-view=false라서)
@Service
@Transactional(readOnly = true)
public class DocumentQueryService {

    private final ApprovalDocumentRepository documentRepository;
    private final ExpenseRequestRepository expenseRequestRepository;
    private final ApprovalLineRepository lineRepository;

    public DocumentQueryService(ApprovalDocumentRepository documentRepository,
            ExpenseRequestRepository expenseRequestRepository,
            ApprovalLineRepository lineRepository) {
        this.documentRepository = documentRepository;
        this.expenseRequestRepository = expenseRequestRepository;
        this.lineRepository = lineRepository;
    }

    // 문서 상세: 기안자 또는 결재선에 있는 사람만 볼 수 있음 (데이터 단위 권한, 03 문서 67번)
    public DocumentDetailResponse findDetail(Integer documentId, Integer loginEmployeeId) {
        // ① 문서 꺼내기. 없으면 404
        ApprovalDocument document = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("문서를 찾을 수 없습니다. id= " + documentId));

        // ② 결재선 전체 (권한 확인에도, 응답에도 씀)
        List<ApprovalLine> lines = lineRepository.findByDocumentIdOrderByStepNoAsc(documentId);

        // ③ 권한 확인: 기안자인가? 또는 결재선 중 한 줄의 결재자인가?
        boolean isDrafter = document.getDrafter().getId().equals(loginEmployeeId);
        // anyMatch: 하나라도 있으면 true (03 문서 66번)
        boolean isApprover = lines.stream()
                .anyMatch(line -> line.getApprover().getId().equals(loginEmployeeId));
        // 둘 다 아니면 403. "!(A || B)" = "A도 아니고 B도 아니면"
        if (!(isDrafter || isApprover)) {
            throw new AccessDeniedException("이 문서를 볼 권한이 없습니다");
        }
        // ④ 지출 내역과 함께 포장 (상신·승인 응답과 같은 모양)
        ExpenseRequest expense = expenseRequestRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("지출 내역을 찾을 수 없습니다"));
        return DocumentDetailResponse.from(document, expense, lines);
    }

    // 내가 쓴 문서 목록 (페이징). 내 것만 가져오니 권한 확인이 따로 필요 없음
    public PageResponse<DocumentSummaryResponse> findMine(Integer loginEmployeeId, Pageable pageable) {
        // Page.map: 내용만 Entity → DTO로 바꾸고 페이지 정보(전체 개수 등)는 유지 (3단계 직원 목록과 같음)
        return PageResponse.from(documentRepository.findByDrafterId(loginEmployeeId, pageable)
                .map(DocumentSummaryResponse::from));
    }

    // 결재 대기함: 지금 내 차례(PENDING)인 결재선 → 응답 목록
    // 5-1에서 LineStatus에 PENDING(지금 차례)을 따로 둔 덕분에 조건 하나로 끝남
    public List<PendingApprovalResponse> findPending(Integer loginEmployeeId) {
        return lineRepository.findPendingByApproverId(loginEmployeeId, LineStatus.PENDING)
                .stream().map(PendingApprovalResponse::from).toList();
    }
}
