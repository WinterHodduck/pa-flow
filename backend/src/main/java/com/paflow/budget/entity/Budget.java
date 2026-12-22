package com.paflow.budget.entity;

import java.math.BigDecimal;
import java.math.RoundingMode;

import com.paflow.common.exception.InsufficientBudgetException;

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

    // ===== 금액 변경 (6단계) =====
    // setter 대신 이름 있는 메서드만 공개 → 검사를 건너뛰고 금액을 바꿀 수 없음

    // 예약: 상신할 때 돈을 잡아 둠
    public void reserve(BigDecimal amount) {
        // compareTo(...) < 0 은 "사용 가능액 < 요청 금액"으로 읽기 (03 문서 68번)
        if (getAvailableAmount().compareTo(amount) < 0) {
            throw new InsufficientBudgetException("예산이 부족합니다. 사용 가능액: " + getAvailableAmount());
        }
        // BigDecimal은 값이 안 바뀌는 객체 → add 결과를 꼭 다시 담아야 함
        this.reservedAmount = this.reservedAmount.add(amount);
    }

    // 집행·해제 전에: 잡아 둔 돈이 그만큼 있는지 확인
    // 부족하면 사용자 잘못이 아니라 코드나 데이터가 잘못된 것 → 500으로 드러나게 함
    private void checkReserved(BigDecimal amount) {
        if (this.reservedAmount.compareTo(amount) < 0) {
            throw new IllegalStateException("예약액이 부족합니다. budgetId=" + id);
        }
    }

    public void spend(BigDecimal amount) {
        checkReserved(amount); // 근데 이걸 첫번째 줄에 갑자기 왜 쓰는거?
        this.reservedAmount = this.reservedAmount.subtract(amount);
        this.usedAmount = this.usedAmount.add(amount);
    }

    public void release(BigDecimal amount) {
        checkReserved(amount);
        this.reservedAmount = this.reservedAmount.subtract(amount);
    }
}
