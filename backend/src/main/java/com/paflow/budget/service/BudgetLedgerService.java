package com.paflow.budget.service;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.paflow.budget.entity.Budget;
import com.paflow.budget.entity.BudgetTransaction;
import com.paflow.budget.entity.TransactionType;
import com.paflow.budget.repository.BudgetTransactionRepository;

/*
 * [폴더] budget/service : 예산 - 업무 규칙을 처리하는 곳. 권한, 상태, 순서를 판단함
 * [역할] 예산 금액을 바꾸면서 원장에도 꼭 기록을 남김. 둘 중 하나만 바뀌는 일을 막음
 */
@Service
@Transactional
public class BudgetLedgerService {

    private final BudgetTransactionRepository transactionRepository;

    // [역할] 필요한 부품을 스프링이 넣어 주는 생성자 (생성자 주입)
    public BudgetLedgerService(BudgetTransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    // [역할] 예약하고 원장에 기록
    public void reserve(Budget budget, Integer documentId, BigDecimal amount) {
        budget.reserve(amount);
        record(budget, documentId, TransactionType.RESERVE, amount);
    }

    // [역할] 집행하고 원장에 기록
    public void spend(Budget budget, Integer documentId, BigDecimal amount) {
        budget.spend(amount);
        record(budget, documentId, TransactionType.SPEND, amount);
    }

    // [역할] 예약을 풀고 원장에 기록
    public void release(Budget budget, Integer documentId, BigDecimal amount) {
        budget.release(amount);
        record(budget, documentId, TransactionType.RELEASE, amount);

    }

    // [역할] 원장에 한 줄을 남김. 그 전에 예산 변경을 DB에 먼저 보냄(flush) → 데드락 방지
    private void record(Budget budget, Integer documentId, TransactionType type, BigDecimal amount) {

        transactionRepository.flush();
        transactionRepository.save(new BudgetTransaction(budget, documentId, type, amount));
    }
}
