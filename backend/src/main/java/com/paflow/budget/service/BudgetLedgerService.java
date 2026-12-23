package com.paflow.budget.service;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.paflow.budget.entity.Budget;
import com.paflow.budget.entity.BudgetTransaction;
import com.paflow.budget.entity.TransactionType;
import com.paflow.budget.repository.BudgetTransactionRepository;

// 예산 금액 변경 + 원장 기록을 항상 한 묶음으로 처리하는 창구
// @Transactional: 결재 쪽에서 이미 시작한 트랜잭션이 있으면 거기에 합류함
// → 여기서 예외가 나면 결재 쪽에서 바꾼 것까지 전부 취소
@Service
@Transactional
public class BudgetLedgerService {

    private final BudgetTransactionRepository transactionRepository;

    public BudgetLedgerService(BudgetTransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    // 상신: 예약
    public void reserve(Budget budget, Integer documentId, BigDecimal amount) {
        budget.reserve(amount); // 잔액이 부족하면 여기서 예외 -> 아래는 실행 안됨
        record(budget, documentId, TransactionType.RESERVE, amount);
    }

    // 최종 승인: 집행
    public void spend(Budget budget, Integer documentId, BigDecimal amount) {
        budget.spend(amount);
        record(budget, documentId, TransactionType.SPEND, amount);
    }

    // 반려 · 회수: 해제
    public void release(Budget budget, Integer documentId, BigDecimal amount) {
        budget.release(amount);
        record(budget, documentId, TransactionType.RELEASE, amount);

    }

    // 원장은 새로 만든 객체라 save() 필요. Budget은 꺼내온 Entity라 변경 감지로 충분
    private void record(Budget budget, Integer documentId, TransactionType type, BigDecimal amount) {
        // 미뤄 둔 예산 UPDATE를 지금 DB로 보냄 (확정은 아님, 예외가 나면 롤백됨)
        // 이 줄이 없으면 원장 INSERT가 먼저 나가서 동시 요청끼리 데드락이 생김
        transactionRepository.flush();
        transactionRepository.save(new BudgetTransaction(budget, documentId, type, amount));
    }
}
