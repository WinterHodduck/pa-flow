package com.paflow.employee.entity;

import jakarta.persistence.*;

/*
 * [폴더] employee/entity : 직원과 부서 - DB 테이블의 한 줄을 자바 객체로 표현한 것
 * [역할] 역할 (예: 관리자). 직원 한 명이 여러 역할을 가질 수 있음
 */
@Entity
@Table(name = "role")
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "role_id")
    private Integer id;

    @Column(name = "role_name", nullable = false, length = 30)
    private String name;

    // [역할] JPA가 DB에서 꺼낸 값을 담을 객체를 만들 때 쓰는 빈 생성자
    protected Role() {

    }

    // [역할] 값을 꺼내는 메서드들 (getter). private 필드를 바깥에서 읽을 수 있게 해 줌
    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
