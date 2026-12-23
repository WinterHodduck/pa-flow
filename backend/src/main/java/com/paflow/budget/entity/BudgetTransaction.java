package com.paflow.budget.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.*;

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

    // @ManyToOne으로 하면 budget이 approval을 알아야 해서 두 폴더가 서로 얽힘 (양방향 import)
    // 원장（元帐）에는 문서 번호만 있으면 충분하고, 없는 번호는 DB의 외래키가 막아 줌
    // 위 문장 여러번 반복해서 읽기.
    @Column(name = "document_id", nullable = false)
    private Integer documentId;

    @Enumerated(EnumType.STRING)
    @Column(name = "tx_type", length = 10, nullable = false)
    private TransactionType type;

    @Column(name = "amount", nullable = false, precision = 15, scale = 0)
    private BigDecimal amount;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    protected BudgetTransaction() {

    }

    public BudgetTransaction(Budget budget, Integer documentId, TransactionType type,
            BigDecimal amount) {
        this.budget = budget;
        this.documentId = documentId;
        this.type = type;
        this.amount = amount;
        this.createdAt = LocalDateTime.now();
    }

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
