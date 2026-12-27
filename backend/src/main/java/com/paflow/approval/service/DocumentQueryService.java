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

/*
 * [폴더] approval/service : 결재 - 업무 규칙을 처리하는 곳. 권한, 상태, 순서를 판단함
 * [역할] 문서 조회만 맡음. 바꾸는 일은 ApprovalService가 함
 */
@Service
@Transactional(readOnly = true)
public class DocumentQueryService {

    private final ApprovalDocumentRepository documentRepository;
    private final ExpenseRequestRepository expenseRequestRepository;
    private final ApprovalLineRepository lineRepository;

    // [역할] 필요한 부품을 스프링이 넣어 주는 생성자 (생성자 주입)
    public DocumentQueryService(ApprovalDocumentRepository documentRepository,
            ExpenseRequestRepository expenseRequestRepository,
            ApprovalLineRepository lineRepository) {
        this.documentRepository = documentRepository;
        this.expenseRequestRepository = expenseRequestRepository;
        this.lineRepository = lineRepository;
    }

    // [역할] 문서 상세. 기안자나 결재자가 아니면 403
    public DocumentDetailResponse findDetail(Integer documentId, Integer loginEmployeeId) {

        ApprovalDocument document = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("문서를 찾을 수 없습니다. id= " + documentId));

        List<ApprovalLine> lines = lineRepository.findByDocumentIdOrderByStepNoAsc(documentId);

        boolean isDrafter = document.getDrafter().getId().equals(loginEmployeeId);

        boolean isApprover = lines.stream()
                .anyMatch(line -> line.getApprover().getId().equals(loginEmployeeId));

        if (!(isDrafter || isApprover)) {
            throw new AccessDeniedException("이 문서를 볼 권한이 없습니다");
        }

        ExpenseRequest expense = expenseRequestRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("지출 내역을 찾을 수 없습니다"));
        return DocumentDetailResponse.from(document, expense, lines);
    }

    // [역할] 내가 쓴 문서 목록
    public PageResponse<DocumentSummaryResponse> findMine(Integer loginEmployeeId, Pageable pageable) {

        return PageResponse.from(documentRepository.findByDrafterId(loginEmployeeId, pageable)
                .map(DocumentSummaryResponse::from));
    }

    // [역할] 내가 결재할 차례인 문서 목록
    public List<PendingApprovalResponse> findPending(Integer loginEmployeeId) {
        return lineRepository.findPendingByApproverId(loginEmployeeId, LineStatus.PENDING)
                .stream().map(PendingApprovalResponse::from).toList();
    }
}
