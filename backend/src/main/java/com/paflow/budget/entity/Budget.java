package com.paflow.budget.entity;

import java.math.BigDecimal;
import java.math.RoundingMode;

import jakarta.persistence.*;

@Entity
@Table(name = "budget")
public class Budget {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "budget_id", nullable = false)
    private Integer id;

    @Column(name = "fiscal_year", nullable = false)
    private Integer year;

    @Column(name = "fiscal_quarter", nullable = false)
    private Integer quarter;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id")
    private Project project;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id")
    private ExpenseCategory category;

    // 배정액
    @Column(name = "allocated_amount", nullable = false)
    private BigDecimal allocatedAmount;

    // 예약액
    @Column(name = "reserved_amount", nullable = false)
    private BigDecimal reservedAmount;

    // 집행액
    @Column(name = "used_amount", nullable = false)
    private BigDecimal usedAmount;

    @Version
    @Column(name = "version")
    private Integer version;

    protected Budget() {

    }

    public Integer getId() {
        return id;
    }

    public Integer getYear() {
        return year;
    }

    public Integer getQuarter() {
        return quarter;
    }

    public Project getProject() {
        return project;
    }

    public ExpenseCategory getCategory() {
        return category;
    }

    public BigDecimal getAllocatedAmount() {
        return allocatedAmount;
    }

    public BigDecimal getReservedAmount() {
        return reservedAmount;
    }

    public BigDecimal getUsedAmount() {
        return usedAmount;
    }

    // ------ 여기까지 필드들의 Getter 모음 -----

    // 사용 가능액
    public BigDecimal getAvailableAmount() {
        return allocatedAmount.subtract(reservedAmount).subtract(usedAmount);
    }

    // 소진율(%) = (예약액 + 집행액) / 배정액 x 100, 소수 첫째 자리에서 반올림
    // 예산은 배정 규칙은 고정. 따라서 서비스 마다 공식을 적용하면 어느 한 곳만 수정했을때 나머지 곳에서도
    // 전부 수정해주어야 한다. 따라서 처음 객체 생성 시, 계산 과정까지 아예 넣어버린 것
    public BigDecimal getBurnRate() {
        // signum(): 0 -> 0 / 양수 -> 1 / 음수 -> -1
        if (allocatedAmount.signum() == 0) {
            return null;
        }
        BigDecimal spent = reservedAmount.add(usedAmount);
        return spent.multiply(BigDecimal.valueOf(100))
                .divide(allocatedAmount, 1, RoundingMode.HALF_UP);
    }

}
