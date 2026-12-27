package com.paflow.budget.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.*;

/*
 * [폴더] budget/entity : 예산 - DB 테이블의 한 줄을 자바 객체로 표현한 것
 * [역할] 예산 원장 한 줄: 언제, 어떤 문서 때문에, 얼마가 예약·집행·해제됐는지. 통장의 거래 내역과 같음
 */
@Entity
@Table(name = "budget_transaction")
public class BudgetTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tx_id")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "budget_id")
    private Budget budget;

    @Column(name = "document_id", nullable = false)
    private Integer documentId;

    @Enumerated(EnumType.STRING)
    @Column(name = "tx_type", length = 10, nullable = false)
    private TransactionType type;

    @Column(name = "amount", nullable = false, precision = 15, scale = 0)
    private BigDecimal amount;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    // [역할] JPA가 DB에서 꺼낸 값을 담을 객체를 만들 때 쓰는 빈 생성자
    protected BudgetTransaction() {

    }

    // [역할] 값을 모두 받아서 새로 만드는 생성자
    public BudgetTransaction(Budget budget, Integer documentId, TransactionType type,
            BigDecimal amount) {
        this.budget = budget;
        this.documentId = documentId;
        this.type = type;
        this.amount = amount;
        this.createdAt = LocalDateTime.now();
    }

    // [역할] 값을 꺼내는 메서드들 (getter). private 필드를 바깥에서 읽을 수 있게 해 줌
    public Integer getId() {
        return id;
    }

    public Budget getBudget() {
        return budget;
    }

    public Integer getDocumentId() {
        return documentId;
    }

    public TransactionType getType() {
        return type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

}
