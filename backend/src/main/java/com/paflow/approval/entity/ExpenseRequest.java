package com.paflow.approval.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.paflow.budget.entity.Budget;

import jakarta.persistence.*;

// 지출결의서 고유 내용: 어느 예산에서, 얼마를 무슨 목적으로
@Entity
@Table(name = "expense_request")
public class ExpenseRequest {

    // PK. @GeneratedValue 없음: 새 번호를 만들지 않고 문서 번호를 빌려 옴
    // @Column 없음: 아래 @JoinColumn(document_id)과 같은 칸을 함께 씀
    @Id
    private Integer id;

    // @MapsId: "내 PK 값 = document의 PK 값"
    // @OneToOne: 문서 하나에 지출 내역 하나
    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "document_id")
    private ApprovalDocument document;

    // 어느 예산에서 쓸지
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "budget_id")
    private Budget budget;

    // 돈은 BigDecimal. precision 15 = 전체 자릿수, scale 0 = 소수점 아래 없음 → DECIMAL(15,0)
    // DB에 CHECK (amount > 0) 있음 → 5-2에서 입력 검증으로 먼저 막음
    @Column(name = "amount", nullable = false, precision = 15, scale = 0)
    private BigDecimal amount;

    @Column(name = "purpose", nullable = false, length = 500)
    private String purpose;

    @Column(name = "expense_date", nullable = false)
    private LocalDate expenseDate;

    protected ExpenseRequest() {

    }

    public Integer getId() {
        return id;
    }

    public ApprovalDocument getDocument() {
        return document;
    }

    public Budget getBudget() {
        return budget;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getPurpose() {
        return purpose;
    }

    public LocalDate getExpenseDate() {
        return expenseDate;
    }

    // 이번엔 static 팩토리가 아니라 그냥 생성자: 상태 같은 "정해진 규칙"이 없고 값만 받으면 되니까
    // id는 넣지 않음: @MapsId가 저장할 때 document의 id를 복사해 넣음
    public ExpenseRequest(ApprovalDocument document, Budget budget, BigDecimal amount, String purpose,
            LocalDate expenseDate) {
        this.document = document;
        this.budget = budget;
        this.amount = amount;
        this.purpose = purpose;
        this.expenseDate = expenseDate;
    }

}
