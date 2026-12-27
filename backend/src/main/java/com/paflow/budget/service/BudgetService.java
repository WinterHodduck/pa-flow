package com.paflow.budget.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.paflow.budget.dto.BudgetResponse;
import com.paflow.budget.entity.Budget;
import com.paflow.budget.repository.BudgetRepository;
import com.paflow.common.exception.ResourceNotFoundException;

/*
 * [폴더] budget/service : 예산 - 업무 규칙을 처리하는 곳. 권한, 상태, 순서를 판단함
 * [역할] 예산 조회를 처리함
 */
@Service
public class BudgetService {

    private final BudgetRepository budgetRepository;

    // [역할] 필요한 부품을 스프링이 넣어 주는 생성자 (생성자 주입)
    public BudgetService(BudgetRepository budgetRepository) {
        this.budgetRepository = budgetRepository;
    }

    // [역할] 한 분기의 예산 목록
    @Transactional(readOnly = true)
    public List<BudgetResponse> findByQuarter(Integer year, Integer quarter) {
        return budgetRepository.findByQuarter(year, quarter)
                .stream()
                .map(BudgetResponse::from)
                .toList();
    }

    // [역할] 예산 하나. 없으면 404
    @Transactional(readOnly = true)
    public BudgetResponse findById(Integer id) {
        Budget budget = budgetRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("예산을 찾을 수 없습니다. id=" + id));
        return BudgetResponse.from(budget);
    }
}
