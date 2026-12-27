package com.paflow.approval.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.paflow.approval.dto.CreateDocumentRequest;
import com.paflow.approval.dto.DocumentDetailResponse;
import com.paflow.approval.dto.DocumentResponse;
import com.paflow.approval.entity.ApprovalDocument;
import com.paflow.approval.entity.ApprovalLine;
import com.paflow.approval.entity.ExpenseRequest;
import com.paflow.approval.entity.LineStatus;
import com.paflow.approval.repository.ApprovalDocumentRepository;
import com.paflow.approval.repository.ApprovalLineRepository;
import com.paflow.approval.repository.ExpenseRequestRepository;
import com.paflow.budget.entity.Budget;
import com.paflow.budget.repository.BudgetRepository;
import com.paflow.budget.service.BudgetLedgerService;
import com.paflow.common.exception.InvalidStatusException;
import com.paflow.common.exception.ResourceNotFoundException;
import com.paflow.employee.entity.Employee;
import com.paflow.employee.repository.EmployeeRepository;

/*
 * [폴더] approval/service : 결재 - 업무 규칙을 처리하는 곳. 권한, 상태, 순서를 판단함
 * [역할] 결재의 핵심: 작성, 상신, 승인, 반려, 회수를 처리함. 문서, 결재선, 예산을 함께 바꿈
 */
@Service
public class ApprovalService {
        private final ApprovalDocumentRepository documentRepository;
        private final ExpenseRequestRepository expenseRequestRepository;
        private final EmployeeRepository employeeRepository;
        private final BudgetRepository budgetRepository;
        private final ApprovalLineRepository lineRepository;
        private final ApprovalLineResolver lineResolver;
        private final BudgetLedgerService budgetLedgerService;

        // [역할] 필요한 부품을 스프링이 넣어 주는 생성자 (생성자 주입)
        public ApprovalService(ApprovalDocumentRepository documentRepository,
                        ExpenseRequestRepository expenseRequestRepository, EmployeeRepository employeeRepository,
                        BudgetRepository budgetRepository, ApprovalLineRepository lineRepository,
                        ApprovalLineResolver lineResolver, BudgetLedgerService budgetLedgerService) {
                this.documentRepository = documentRepository;
                this.expenseRequestRepository = expenseRequestRepository;
                this.employeeRepository = employeeRepository;
                this.budgetRepository = budgetRepository;
                this.lineRepository = lineRepository;
                this.lineResolver = lineResolver;
                this.budgetLedgerService = budgetLedgerService;
        }

        // [역할] 작성: 문서와 지출 내역을 저장함. 아직 결재는 올라가지 않음
        @Transactional
        public DocumentResponse create(Integer drafterId, CreateDocumentRequest request) {

                Employee drafter = employeeRepository.findById(drafterId)
                                .orElseThrow(() -> new ResourceNotFoundException("직원을 찾을 수 없습니다. id=" + drafterId));

                Budget budget = budgetRepository.findById(request.budgetId())
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "예산을 찾을 수 없습니다. id=" + request.budgetId()));

                ApprovalDocument document = ApprovalDocument.createDraft(drafter, request.title());
                documentRepository.save(document);

                document.assignDocumentNo();

                ExpenseRequest expense = new ExpenseRequest(document, budget, request.amount(), request.purpose(),
                                request.expenseDate());
                expenseRequestRepository.save(expense);

                return DocumentResponse.from(document, expense);

        }

        // [역할] 상신: 본인 확인 → 상태 변경 → 예산 예약 → 결재선 만들기
        @Transactional
        public DocumentDetailResponse submit(Integer documentId, Integer loginEmployeeId) {
                ApprovalDocument document = findDocument(documentId);

                if (!document.getDrafter().getId().equals(loginEmployeeId)) {
                        throw new AccessDeniedException("기안자만 상신할 수 있습니다");
                }

                document.submit();

                ExpenseRequest expense = findExpense(documentId);

                budgetLedgerService.reserve(expense.getBudget(), documentId, expense.getAmount());

                List<Employee> approvers = lineResolver.resolve(document.getDrafter(), expense.getAmount());

                List<ApprovalLine> lines = new ArrayList<>();
                for (int i = 0; i < approvers.size(); i++) {

                        LineStatus status = (i == 0) ? LineStatus.PENDING : LineStatus.WAITING;
                        ApprovalLine line = new ApprovalLine(document, approvers.get(i), i + 1, status);
                        lines.add(lineRepository.save(line));
                }
                return DocumentDetailResponse.from(document, expense, lines);
        }

        // [역할] 승인: 다음 사람이 있으면 차례를 넘기고, 마지막이면 문서를 승인하고 예산을 집행함
        @Transactional
        public DocumentDetailResponse approve(Integer documentId, Integer loginEmployeeId, String opinion) {
                ApprovalDocument document = findDocument(documentId);

                List<ApprovalLine> lines = lineRepository.findByDocumentIdOrderByStepNoAsc(documentId);

                ApprovalLine current = findMyTurnLine(lines, loginEmployeeId);

                current.approve(opinion);

                lines.stream().filter(line -> line.getStepNo() == current.getStepNo() + 1).findFirst()

                                .ifPresentOrElse(ApprovalLine::activate,

                                                () -> {
                                                        document.approve();
                                                        ExpenseRequest expense = findExpense(documentId);
                                                        budgetLedgerService.spend(expense.getBudget(), documentId,
                                                                        expense.getAmount());
                                                });

                return toDetail(document, lines);
        }

        // [역할] 반려: 남은 결재선을 생략하고, 문서를 반려하고, 예약한 예산을 풀어 줌
        @Transactional
        public DocumentDetailResponse reject(Integer documentId, Integer loginEmployeeId, String opinion) {
                ApprovalDocument document = findDocument(documentId);
                List<ApprovalLine> lines = lineRepository.findByDocumentIdOrderByStepNoAsc(documentId);

                ApprovalLine current = findMyTurnLine(lines, loginEmployeeId);
                current.reject(opinion);

                for (ApprovalLine line : lines) {
                        if (line.getStatus() == LineStatus.WAITING) {
                                line.skip();
                        }
                }
                document.reject();
                ExpenseRequest expense = findExpense(documentId);
                budgetLedgerService.release(expense.getBudget(), documentId, expense.getAmount());
                return toDetail(document, lines);
        }

        // [역할] 회수: 아무도 승인하기 전에 기안자가 거두고, 예약한 예산을 풀어 줌
        @Transactional
        public DocumentDetailResponse cancel(Integer documentId, Integer loginEmployeeId) {
                ApprovalDocument document = findDocument(documentId);

                if (!document.getDrafter().getId().equals(loginEmployeeId)) {
                        throw new AccessDeniedException("기안자만 회수할 수 있습니다");
                }

                List<ApprovalLine> lines = lineRepository.findByDocumentIdOrderByStepNoAsc(documentId);

                boolean anyApproved = lines.stream()
                                .anyMatch(line -> line.getStatus() == LineStatus.APPROVED);
                if (anyApproved) {
                        throw new InvalidStatusException("이미 승인이 시작되어 회수할 수 없습니다");
                }

                document.cancel();

                for (ApprovalLine line : lines) {
                        if (line.getStatus() == LineStatus.PENDING || line.getStatus() == LineStatus.WAITING) {
                                line.skip();
                        }
                }
                ExpenseRequest expense = findExpense(documentId);
                budgetLedgerService.release(expense.getBudget(), documentId, expense.getAmount());
                return toDetail(document, lines);
        }

        // [역할] 문서를 찾음. 없으면 404
        private ApprovalDocument findDocument(Integer documentId) {
                return documentRepository.findById(documentId)
                                .orElseThrow(() -> new ResourceNotFoundException("문서를 찾을 수 없습니다. id=" + documentId));
        }

        // [역할] 지금 차례인 결재선을 찾고 그게 나인지 확인함. 차례가 없으면 409, 내가 아니면 403
        private ApprovalLine findMyTurnLine(List<ApprovalLine> lines, Integer loginEmployeeId) {

                ApprovalLine current = lines.stream().filter(line -> line.getStatus() == LineStatus.PENDING).findFirst()
                                .orElseThrow(() -> new InvalidStatusException("결재 진행 중인 문서가 아닙니다"));

                if (!current.getApprover().getId().equals(loginEmployeeId)) {
                        throw new AccessDeniedException("현재 결재 차례가 아닙니다");
                }
                return current;
        }

        // [역할] 문서의 지출 내역을 찾음. 없으면 404
        private ExpenseRequest findExpense(Integer documentId) {
                return expenseRequestRepository.findById(documentId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "지출 내역을 찾을 수 없습니다. id= " + documentId));
        }

        // [역할] 바뀐 결과를 화면에 보낼 모양으로 묶음
        private DocumentDetailResponse toDetail(ApprovalDocument document, List<ApprovalLine> lines) {
                return DocumentDetailResponse.from(document, findExpense(document.getId()), lines);
        }

}
