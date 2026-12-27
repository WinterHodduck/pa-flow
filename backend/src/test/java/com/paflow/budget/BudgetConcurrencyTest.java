package com.paflow.budget;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.ConcurrencyFailureException;

import com.paflow.approval.dto.CreateDocumentRequest;
import com.paflow.approval.service.ApprovalService;
import com.paflow.budget.entity.Budget;
import com.paflow.budget.repository.BudgetRepository;
import com.paflow.budget.repository.BudgetTransactionRepository;
import com.paflow.common.exception.InsufficientBudgetException;
import com.paflow.employee.repository.EmployeeRepository;

/*
 * [폴더] test/budget : 예산 코드를 확인하는 테스트
 * [역할] 두 사람이 동시에 상신해도 예산이 넘치지 않는지 진짜 DB로 확인
 */
// 동시에 상신해도 예산이 초과되지 않는지 확인하는 테스트
// @SpringBootTest: 서버를 켤 때처럼 모든 Bean을 준비하고, 진짜 DB에 연결함
// @Transactional을 붙이지 않는 이유: 붙이면 테스트가 만든 문서가 커밋되지 않아 다른 스레드에서 안 보임
@SpringBootTest
class BudgetConcurrencyTest {

    private static final Integer BUDGET_ID = 45;
    private static final String DRAFTER_EMAIL = "web.staff1@example.com";

    // 테스트 클래스는 JUnit이 만들기 때문에 필드에 @Autowired로 주입받음
    @Autowired
    private ApprovalService approvalService;
    @Autowired
    private BudgetRepository budgetRepository;
    @Autowired
    private BudgetTransactionRepository transactionRepository;
    @Autowired
    private EmployeeRepository employeeRepository;

    private Integer drafterId;
    private BigDecimal reservedBefore;
    // 상신에 성공한 문서 번호. 테스트가 끝나면 회수해서 예약액을 되돌림
    private final List<Integer> submittedIds = new ArrayList<>();

    // [역할] 테스트 전 준비: 기안자와 지금 예약액을 기억해 둠
    // 각 @Test 직전에 실행
    @BeforeEach
    void setUp() {
        drafterId = employeeRepository.findByEmail(DRAFTER_EMAIL).orElseThrow().getId();
        reservedBefore = findBudget().getReservedAmount();
    }

    // [역할] 테스트 후 정리: 상신한 문서를 회수해서 예약액을 되돌림
    // 각 @Test 직후에 실행 (테스트가 실패해도 실행됨)
    @AfterEach
    void cleanUp() {
        for (Integer id : submittedIds) {
            approvalService.cancel(id, drafterId);
        }
    }

    // [역할] 두 문서를 동시에 상신하면 하나만 성공하는지 확인
    @Test
    @DisplayName("남은 예산의 60%짜리 문서 2개를 동시에 상신하면 하나만 성공한다")
    void onlyOneSucceedsWhenBudgetIsNotEnoughForBoth() throws Exception {
        // given: 하나는 되지만 둘은 안 되는 금액
        BigDecimal amount = findBudget().getAvailableAmount()
                .multiply(new BigDecimal("0.6"))
                .setScale(0, RoundingMode.DOWN); // 원 단위로 버림
        Integer first = createDraft(amount);
        Integer second = createDraft(amount);

        // when: 동시에 상신
        List<Exception> failures = submitTogether(List.of(first, second));

        // then ①: 하나 성공, 하나 실패
        assertThat(submittedIds).hasSize(1);
        assertThat(failures).hasSize(1);
        // then ②: 실패 이유는 "충돌" 또는 "잔액 부족" (한쪽이 먼저 끝나면 잔액 부족이 됨)
        assertThat(failures.get(0))
                .isInstanceOfAny(ConcurrencyFailureException.class, InsufficientBudgetException.class);
        // then ③: 예약액은 딱 한 건만큼만 늘어남
        assertThat(findBudget().getReservedAmount()).isEqualByComparingTo(reservedBefore.add(amount));
        // then ④: 원장은 성공한 문서에만 1줄
        long rows = transactionRepository.countByDocumentId(first)
                + transactionRepository.countByDocumentId(second);
        assertThat(rows).isEqualTo(1);
    }

    // [역할] 상신 버튼을 동시에 두 번 눌러도 예약은 한 번인지 확인
    @Test
    @DisplayName("같은 문서를 동시에 두 번 상신해도 예약은 한 번만 된다")
    void doubleClickReservesOnlyOnce() throws Exception {
        // submitTogether가 예외를 던질 수 있어서 필요
        // given: 1000원짜리 문서 하나를 작성 (아직 DRAFT)
        // 준비
        BigDecimal amount = new BigDecimal("1000");
        Integer id = createDraft(amount); // 만들어진 문서 번호

        // when: 같은 번호를 두 번 넣음 = 상신 버튼을 동시에 두 번 누름
        // 실행
        List<Exception> failures = submitTogether(List.of(id, id));

        // then ①: 한 번은 성공, 한 번은 실패
        // 채점
        assertThat(submittedIds).hasSize(1); // hasSize(1): 목록에 1개 들어 있는지
        assertThat(failures).hasSize(1); // then ②: 예약액은 시작 전보다 1000원만 늘어남 (2000원이면 버그)

        assertThat(findBudget().getReservedAmount()).isEqualByComparingTo(reservedBefore.add(amount));
        // then ③: 원장도 한 줄만

        assertThat(transactionRepository.countByDocumentId(id)).isEqualTo(1);
    }

    // ===== 도우미 메서드 =====

    // [역할] 테스트에 쓰는 예산을 DB에서 새로 꺼냄
    private Budget findBudget() {
        return budgetRepository.findById(BUDGET_ID).orElseThrow();
    }

    // [역할] 테스트용 문서를 만들고 번호를 돌려줌
    private Integer createDraft(BigDecimal amount) {
        CreateDocumentRequest request = new CreateDocumentRequest(
                "동시성 테스트", BUDGET_ID, amount, "6-4 JUnit", LocalDate.now());
        return approvalService.create(drafterId, request).id();
    }

    // [역할] 여러 문서를 동시에 상신하고, 실패한 오류를 모아 돌려줌
    // 문서마다 스레드를 하나씩 만들어 동시에 상신하고, 실패한 예외들을 돌려줌
    private List<Exception> submitTogether(List<Integer> documentIds) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(documentIds.size()); // 일꾼(스레드) 준비
        CountDownLatch start = new CountDownLatch(1); // 출발 신호총
        List<Future<Exception>> results = new ArrayList<>(); // 나중에 받을 결과표

        for (Integer id : documentIds) {
            results.add(pool.submit(() -> {
                start.await(); // 신호가 울릴 때까지 대기
                try {
                    approvalService.submit(id, drafterId);
                    return null; // 성공하면 예외 없음
                } catch (Exception e) {
                    return e;
                }
            }));
        }
        start.countDown(); // 출발! 모든 스레드가 동시에 상신

        List<Exception> failures = new ArrayList<>();
        for (int i = 0; i < documentIds.size(); i++) {
            Exception e = results.get(i).get(); // 끝날 때까지 기다렸다가 결과를 꺼냄
            if (e == null) {
                submittedIds.add(documentIds.get(i));
            } else {
                failures.add(e);
            }
        }
        pool.shutdown(); // 일꾼 정리
        return failures;
    }
}
