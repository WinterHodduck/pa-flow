package com.paflow.budget.dto;

import java.math.BigDecimal;

import com.paflow.budget.entity.Budget;

public record BudgetResponse(Integer id, Integer year, Integer quarter, String projectName,
        String categoryName, BigDecimal allocatedAmount, BigDecimal reservedAmount, BigDecimal usedAmount,
        BigDecimal availableAmount, BigDecimal burnRate) {

    public static BudgetResponse from(Budget b) {
        return new BudgetResponse(b.getId(), b.getYear(), b.getQuarter(), b.getProject().getName(),
                b.getCategory().getName(), b.getAllocatedAmount(), b.getReservedAmount(), b.getUsedAmount(),
                b.getAvailableAmount(), b.getBurnRate());
    }
}
