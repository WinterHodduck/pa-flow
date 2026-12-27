package com.paflow.budget.dto;

import java.math.BigDecimal;

import com.paflow.budget.entity.Budget;

/*
 * [폴더] budget/dto : 예산 - 화면과 주고받는 데이터의 모양
 * [역할] 화면에 보내는 예산 정보. 사용 가능액과 소진율까지 계산해서 담음
 */
public record BudgetResponse(Integer id, Integer year, Integer quarter, String projectName,
        String categoryName, BigDecimal allocatedAmount, BigDecimal reservedAmount, BigDecimal usedAmount,
        BigDecimal availableAmount, BigDecimal burnRate) {

    // [역할] 화면에 보낼 모양으로 바꿈 (Entity → DTO)
    public static BudgetResponse from(Budget b) {
        return new BudgetResponse(b.getId(), b.getYear(), b.getQuarter(), b.getProject().getName(),
                b.getCategory().getName(), b.getAllocatedAmount(), b.getReservedAmount(), b.getUsedAmount(),
                b.getAvailableAmount(), b.getBurnRate());
    }
}
