package com.paflow.budget.entity;

import jakarta.persistence.*;

/*
 * [폴더] budget/entity : 예산 - DB 테이블의 한 줄을 자바 객체로 표현한 것
 * [역할] 계정과목: 지출의 종류 (예: 광고선전비, 지급수수료)
 */
@Entity
@Table(name = "expense_category")
public class ExpenseCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "category_id", nullable = false)
    private Integer id;

    @Column(name = "category_name", nullable = false, length = 30)
    private String name;

    // [역할] JPA가 DB에서 꺼낸 값을 담을 객체를 만들 때 쓰는 빈 생성자
    protected ExpenseCategory() {

    }

    // [역할] 값을 꺼내는 메서드들 (getter). private 필드를 바깥에서 읽을 수 있게 해 줌
    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
