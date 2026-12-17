package com.paflow.budget.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "expense_category")
public class ExpenseCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "category_id", nullable = false)
    private Integer id;

    @Column(name = "category_name", nullable = false, length = 30)
    private String name;

    protected ExpenseCategory() {

    }

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
