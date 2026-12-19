package com.paflow.approval.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.paflow.approval.dto.CreateDocumentRequest;
import com.paflow.approval.dto.DocumentResponse;
import com.paflow.approval.entity.ApprovalDocument;
import com.paflow.approval.entity.ExpenseRequest;
import com.paflow.approval.repository.ApprovalDocumentRepository;
import com.paflow.approval.repository.ExpenseRequestRepository;
import com.paflow.budget.entity.Budget;
import com.paflow.budget.repository.BudgetRepository;
import com.paflow.common.exception.ResourceNotFoundException;
import com.paflow.employee.entity.Employee;
import com.paflow.employee.repository.EmployeeRepository;

// 결재 업무 담당 (5-3 상신, 5-4 승인·반려도 여기에 추가)
@Service
public class ApprovalService {
    private final ApprovalDocumentRepository documentRepository;
    private final ExpenseRequestRepository expenseRequestRepository;
    private final EmployeeRepository employeeRepository;
    private final BudgetRepository budgetRepository;

    public ApprovalService(ApprovalDocumentRepository documentRepository,
            ExpenseRequestRepository expenseRequestRepository, EmployeeRepository employeeRepository,
            BudgetRepository budgetRepository) {
        this.documentRepository = documentRepository;
        this.expenseRequestRepository = expenseRequestRepository;
        this.employeeRepository = employeeRepository;
        this.budgetRepository = budgetRepository;
    }

    // 지출결의서 작성 (DRAFT)
    // @Transactional (readOnly 없음): 저장하는 메서드
    // 문서와 지출 내역은 "둘 다 저장되거나 둘 다 취소"되어야 함
    // → 중간에 예외가 나면 이미 INSERT된 문서도 롤백 (지출 내역 없는 문서가 남지 않음)
    @Transactional
    public DocumentResponse create(Integer drafterId, CreateDocumentRequest request) {
        // ① 기안자 = 로그인한 직원. 세션에는 id만 있으니 Entity를 DB에서 가져옴
        Employee drafter = employeeRepository.findById(drafterId)
                .orElseThrow(() -> new ResourceNotFoundException("직원을 찾을 수 없습니다. id=" + drafterId));

        // ② 예산: 사용자가 고른 번호가 실제로 있어야 함. 없으면 404
        Budget budget = budgetRepository.findById(request.budgetId())
                .orElseThrow(() -> new ResourceNotFoundException("예산을 찾을 수 없습니다. id=" + request.budgetId()));

        // ③ 문서 저장. IDENTITY라 save() 하는 즉시 INSERT → 이 줄이 끝나면 document에 id가 생김 (03 문서
        // 59번)
        ApprovalDocument document = ApprovalDocument.createDraft(drafter, request.title());
        documentRepository.save(document);

        // ④ id로 진짜 문서 번호 확정. 필드만 바꿈 → 커밋 때 변경 감지가 UPDATE
        document.assignDocumentNo();

        // ⑤ 지출 내역 저장. @MapsId가 document의 id를 자기 PK로 복사
        ExpenseRequest expense = new ExpenseRequest(document, budget, request.amount(), request.purpose(),
                request.expenseDate());
        expenseRequestRepository.save(expense);

        // ⑥ 응답 DTO는 트랜잭션 안에서 만듦
        // open-in-view=false라서, 메서드 밖(Controller)에서 drafter.getName() 같은 LAZY 값을 꺼내면
        // 오류(2단계)
        return DocumentResponse.from(document, expense);

    }
}
