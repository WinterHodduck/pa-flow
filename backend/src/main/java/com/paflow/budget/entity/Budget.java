package com.paflow.budget.entity;

import java.math.BigDecimal;
import java.math.RoundingMode;

import com.paflow.common.exception.InsufficientBudgetException;

import jakarta.persistence.*;

/*
 * [폴더] budget/entity : 예산 - DB 테이블의 한 줄을 자바 객체로 표현한 것
 * [역할] 예산 한 칸: 어느 분기, 어느 프로젝트, 어느 항목에 얼마를 쓸 수 있는지. 금액 규칙을 스스로 지킴
 *        배정액 = 예약액 + 집행액 + 사용 가능액
 */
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

    @Column(name = "allocated_amount", nullable = false)
    private BigDecimal allocatedAmount;

    @Column(name = "reserved_amount", nullable = false)
    private BigDecimal reservedAmount;

    @Column(name = "used_amount", nullable = false)
    private BigDecimal usedAmount;

    @Version
    @Column(name = "version")
    private Integer version;

    // [역할] JPA가 DB에서 꺼낸 값을 담을 객체를 만들 때 쓰는 빈 생성자
    protected Budget() {

    }

    // [역할] 값을 꺼내는 메서드들 (getter). private 필드를 바깥에서 읽을 수 있게 해 줌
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

    // [역할] 사용 가능액 = 배정 - 예약 - 집행. DB에 저장하지 않고 계산함
    public BigDecimal getAvailableAmount() {
        return allocatedAmount.subtract(reservedAmount).subtract(usedAmount);
    }

    // [역할] 소진율(%) = (예약 + 집행) ÷ 배정. 배정이 0이면 나눌 수 없어 null
    public BigDecimal getBurnRate() {

        if (allocatedAmount.signum() == 0) {
            return null;
        }
        BigDecimal spent = reservedAmount.add(usedAmount);
        return spent.multiply(BigDecimal.valueOf(100))
                .divide(allocatedAmount, 1, RoundingMode.HALF_UP);
    }

    // [역할] 예약: 상신할 때 돈을 잡아 둠. 모자라면 오류(409)
    public void reserve(BigDecimal amount) {

        if (getAvailableAmount().compareTo(amount) < 0) {
            throw new InsufficientBudgetException("예산이 부족합니다. 사용 가능액: " + getAvailableAmount());
        }

        this.reservedAmount = this.reservedAmount.add(amount);
    }

    // [역할] 예약해 둔 금액이 충분한지 확인함. 부족하면 프로그램 잘못이라 500
    private void checkReserved(BigDecimal amount) {
        if (this.reservedAmount.compareTo(amount) < 0) {
            throw new IllegalStateException("예약액이 부족합니다. budgetId=" + id);
        }
    }

    // [역할] 집행: 최종 승인 때 예약액을 집행액으로 옮김
    public void spend(BigDecimal amount) {
        checkReserved(amount);
        this.reservedAmount = this.reservedAmount.subtract(amount);
        this.usedAmount = this.usedAmount.add(amount);
    }

    // [역할] 해제: 반려나 회수 때 예약을 풀어 줌
    public void release(BigDecimal amount) {
        checkReserved(amount);
        this.reservedAmount = this.reservedAmount.subtract(amount);
    }
}
