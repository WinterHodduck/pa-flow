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

// 결재 업무 중 "쓰기" 담당: 작성·상신·승인·반려·회수 (조회는 DocumentQueryService)
@Service
public class ApprovalService {
        private final ApprovalDocumentRepository documentRepository;
        private final ExpenseRequestRepository expenseRequestRepository;
        private final EmployeeRepository employeeRepository;
        private final BudgetRepository budgetRepository;
        private final ApprovalLineRepository lineRepository;
        private final ApprovalLineResolver lineResolver;
        private final BudgetLedgerService budgetLedgerService;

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
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "예산을 찾을 수 없습니다. id=" + request.budgetId()));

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

        // 상신: 결재선 생성 + DRAFT → PENDING
        // 문서 상태 변경과 결재선 저장은 "둘 다 되거나 둘 다 취소" → 한 트랜잭션
        @Transactional
        public DocumentDetailResponse submit(Integer documentId, Integer loginEmployeeId) {
                ApprovalDocument document = findDocument(documentId);
                // ① 권한 먼저 (개념 3): 기안자 본인만 상신 가능. 아니면 403
                // document.getDrafter().getId(): LAZY여도 id는 이미 알고 있어서 SELECT 없이 꺼내짐
                if (!document.getDrafter().getId().equals(loginEmployeeId)) {
                        throw new AccessDeniedException("기안자만 상신할 수 있습니다");
                }
                // ② 상태 전이: DRAFT가 아니면 여기서 409 (Step 5의 changeStatus)
                document.submit();

                // ③ 금액을 알아야 결재선을 만들 수 있음. 지출 내역의 PK = 문서 id (@MapsId)
                ExpenseRequest expense = findExpense(documentId);
                // ③-2 예산 예약. 부족하면 예외 → 위에서 바꾼 PENDING까지 전부 롤백
                budgetLedgerService.reserve(expense.getBudget(), documentId, expense.getAmount());

                // ④ 결재자 목록 (규칙은 Resolver가 담당)
                List<Employee> approvers = lineResolver.resolve(document.getDrafter(), expense.getAmount());

                // ⑤ 결재선 저장 (개념 1: 지금 시점의 결재자를 복사해 둠)
                // 인덱스 for: 첫 번째(i == 0)만 PENDING, 순서 번호는 1부터라 i + 1 (03 문서 63번)
                List<ApprovalLine> lines = new ArrayList<>();
                for (int i = 0; i < approvers.size(); i++) {
                        LineStatus status = (i == 0) ? LineStatus.PENDING : LineStatus.WAITING;
                        ApprovalLine line = new ApprovalLine(document, approvers.get(i), i + 1, status);
                        lines.add(lineRepository.save(line)); // save()는 저장된 Entity를 돌려줌 → 바로 목록에 담음
                }
                return DocumentDetailResponse.from(document, expense, lines);
        }

        // ===== 5-4 승인 · 반려 · 회수 =====

        // 승인: 내 줄 APPROVED → 다음 사람에게 바통, 다음이 없으면 문서 최종 승인
        // 여러 줄(결재선)과 문서를 함께 바꾸므로 한 트랜잭션 (중간에 실패하면 전부 취소)
        @Transactional
        public DocumentDetailResponse approve(Integer documentId, Integer loginEmployeeId, String opinion) {
                ApprovalDocument document = findDocument(documentId);
                // 결재선 전체를 순서대로 (stepNo 1, 2, 3 ...)
                List<ApprovalLine> lines = lineRepository.findByDocumentIdOrderByStepNoAsc(documentId);
                // ① 지금 차례인 줄 + 그게 나인지 확인 (아니면 409 또는 403)
                ApprovalLine current = findMyTurnLine(lines, loginEmployeeId);
                // ② 내 줄 승인 (Step 1의 approve)
                current.approve(opinion);
                // ③ 다음 순서 줄 찾기: 내 stepNo + 1인 줄
                // filter: 조건에 맞는 것만 통과 / findFirst: 첫 번째 것을 Optional로 (03 문서 66번)
                lines.stream().filter(line -> line.getStepNo() == current.getStepNo() + 1).findFirst()
                                // ifPresentOrElse(있을 때, 없을 때): Optional 안에 값이 있으면 앞, 없으면 뒤를 실행
                                .ifPresentOrElse(ApprovalLine::activate, // 다음 사람 있음 → 바통만 넘김, 예산 변화 없음
                                                // 내가 마지막 -> 최종 승인 + 예산 집행
                                                () -> {
                                                        document.approve();
                                                        ExpenseRequest expense = findExpense(documentId);
                                                        budgetLedgerService.spend(expense.getBudget(), documentId,
                                                                        expense.getAmount());
                                                });
                // document::apporve는 메서드 하나만 가리킬 수 있음. 지금은
                // 할 일이 두개가 되어버려서 람다식으로 변경

                // save()를 안 부름: 꺼내 온 Entity의 값만 바꾸면 커밋 때 변경 감지가 UPDATE (4-6과 같은 원리)
                return toDetail(document, lines);
        }

        // 반려: 내 줄 REJECTED → 뒤에 남은 줄은 SKIPPED → 문서 REJECTED
        @Transactional
        public DocumentDetailResponse reject(Integer documentId, Integer loginEmployeeId, String opinion) {
                ApprovalDocument document = findDocument(documentId);
                List<ApprovalLine> lines = lineRepository.findByDocumentIdOrderByStepNoAsc(documentId);

                ApprovalLine current = findMyTurnLine(lines, loginEmployeeId);
                current.reject(opinion);

                // 아직 차례가 오지 않은(WAITING) 줄은 더 처리할 필요가 없음 → SKIPPED
                // 향상된 for: 목록을 처음부터 끝까지 하나씩 꺼냄 (인덱스가 필요 없을 때)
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

        // 회수: 기안자가 "아무도 승인하기 전에" 문서를 거둬들임
        @Transactional
        public DocumentDetailResponse cancel(Integer documentId, Integer loginEmployeeId) {
                ApprovalDocument document = findDocument(documentId);

                // ① 기안자 본인만 (상신과 같은 검사) → 아니면 403
                if (!document.getDrafter().getId().equals(loginEmployeeId)) {
                        throw new AccessDeniedException("기안자만 회수할 수 있습니다");
                }

                List<ApprovalLine> lines = lineRepository.findByDocumentIdOrderByStepNoAsc(documentId);

                // ② 한 명이라도 승인했으면 회수 불가 (명세서 규칙) → 409
                // anyMatch: 조건에 맞는 게 "하나라도 있나?"를 true/false로 (03 문서 66번)
                boolean anyApproved = lines.stream()
                                .anyMatch(line -> line.getStatus() == LineStatus.APPROVED);
                if (anyApproved) {
                        throw new InvalidStatusException("이미 승인이 시작되어 회수할 수 없습니다");
                }

                // ③ 문서 PENDING → CANCELED (DRAFT나 끝난 문서면 여기서 409)
                document.cancel();

                // ④ 남은 줄(지금 차례 PENDING + 기다리던 WAITING)은 모두 SKIPPED
                for (ApprovalLine line : lines) {
                        if (line.getStatus() == LineStatus.PENDING || line.getStatus() == LineStatus.WAITING) {
                                line.skip();
                        }
                }
                ExpenseRequest expense = findExpense(documentId);
                budgetLedgerService.release(expense.getBudget(), documentId, expense.getAmount());
                return toDetail(document, lines);
        }

        // ===== 헬퍼 (이 클래스 안에서만 쓰는 도구 → private) =====

        // 문서 꺼내기. 없으면 404. 승인·반려·회수가 모두 똑같이 시작해서 한 곳으로 모음
        private ApprovalDocument findDocument(Integer documentId) {
                return documentRepository.findById(documentId)
                                .orElseThrow(() -> new ResourceNotFoundException("문서를 찾을 수 없습니다. id=" + documentId));
        }

        // "지금 차례인 줄"을 찾고, 그게 로그인한 사람인지 확인
        private ApprovalLine findMyTurnLine(List<ApprovalLine> lines, Integer loginEmployeeId) {
                // PENDING 줄이 없다 = 결재가 진행 중인 문서가 아님 (작성 중이거나 이미 끝남) → 409
                ApprovalLine current = lines.stream().filter(line -> line.getStatus() == LineStatus.PENDING).findFirst()
                                .orElseThrow(() -> new InvalidStatusException("결재 진행 중인 문서가 아닙니다"));

                // 차례인 줄은 있는데 결재자가 내가 아님 → 403 (상태 문제가 아니라 권한 문제)
                if (!current.getApprover().getId().equals(loginEmployeeId)) {
                        throw new AccessDeniedException("현재 결재 차례가 아닙니다");
                }
                return current;
        }

        // 지출 내역 꺼내기. 없으면 404
        private ExpenseRequest findExpense(Integer documentId) {
                return expenseRequestRepository.findById(documentId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "지출 내역을 찾을 수 없습니다. id= " + documentId));
        }

        // 응답 만들기: 지출 내역을 꺼내서 문서 + 결재선과 함께 포장
        private DocumentDetailResponse toDetail(ApprovalDocument document, List<ApprovalLine> lines) {
                return DocumentDetailResponse.from(document, findExpense(document.getId()), lines);
        }

}
