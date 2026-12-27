package com.paflow.approval.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.paflow.budget.entity.Budget;

import jakarta.persistence.*;

/*
 * [폴더] approval/entity : 결재 - DB 테이블의 한 줄을 자바 객체로 표현한 것
 * [역할] 지출 내역: 어느 예산에서, 얼마를, 왜, 언제 쓰는지. 결재 문서와 1:1로 짝을 이룸
 */
@Entity
@Table(name = "expense_request")
public class ExpenseRequest {

    @Id
    private Integer id;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "document_id")
    private ApprovalDocument document;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "budget_id")
    private Budget budget;

    @Column(name = "amount", nullable = false, precision = 15, scale = 0)
    private BigDecimal amount;

    @Column(name = "purpose", nullable = false, length = 500)
    private String purpose;

    @Column(name = "expense_date", nullable = false)
    private LocalDate expenseDate;

    // [역할] JPA가 DB에서 꺼낸 값을 담을 객체를 만들 때 쓰는 빈 생성자
    protected ExpenseRequest() {

    }

    // [역할] 값을 꺼내는 메서드들 (getter). private 필드를 바깥에서 읽을 수 있게 해 줌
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

    // [역할] 값을 모두 받아서 새로 만드는 생성자
    public ExpenseRequest(ApprovalDocument document, Budget budget, BigDecimal amount, String purpose,
            LocalDate expenseDate) {
        this.document = document;
        this.budget = budget;
        this.amount = amount;
        this.purpose = purpose;
        this.expenseDate = expenseDate;
    }

}
