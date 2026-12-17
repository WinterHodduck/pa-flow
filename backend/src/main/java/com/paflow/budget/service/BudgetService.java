package com.paflow.budget.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.paflow.budget.dto.BudgetResponse;
import com.paflow.budget.entity.Budget;
import com.paflow.budget.repository.BudgetRepository;
import com.paflow.common.exception.ResourceNotFoundException;

@Service
public class BudgetService {

    private final BudgetRepository budgetRepository;

    public BudgetService(BudgetRepository budgetRepository) {
        this.budgetRepository = budgetRepository;
    }

    @Transactional(readOnly = true)
    public List<BudgetResponse> findByQuarter(Integer year, Integer quarter) {
        return budgetRepository.findByQuarter(year, quarter)
                .stream()
                .map(BudgetResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public BudgetResponse findById(Integer id) {
        Budget budget = budgetRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("예산을 찾을 수 없습니다. id=" + id));
        return BudgetResponse.from(budget);
    }
}
