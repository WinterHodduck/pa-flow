package com.paflow.employee.entity;

import jakarta.persistence.*;

/*
 * [폴더] employee/entity : 직원과 부서 - DB 테이블의 한 줄을 자바 객체로 표현한 것
 * [역할] 역할 (예: 관리자). 직원 한 명이 여러 역할을 가질 수 있음
 */
@Entity // 이 클래스는 DB 테이블과 연결된 객체라고 알려주는 어노테이션
@Table(name = "role") // 연결할 테이블 이름 명시
public class Role {

    @Id // PK임을 알려줌
    @GeneratedValue(strategy = GenerationType.IDENTITY) // PK 번호는 DB의 auto_increment가 정함
    @Column(name = "role_id") // 연결된 컬럼 이름 명시
    private Integer id;

    @Column(name = "role_name", nullable = false, length = 30) // 컬럼 이름 명시 및 null 불가, 길이 30자 이내
    private String name;

    // [역할] JPA가 DB에서 꺼낸 값을 담을 객체를 만들 때 쓰는 빈 생성자
    // protected: 다른 패키지가 마음대로 이 클래스를 객체로 만들지 못하게 막기 위함
    protected Role() {

    }

    // [역할] 값을 꺼내는 메서드들 (getter). private 필드를 바깥에서 읽을 수 있게 해 줌
    // 값을 바꾸는 메서드(setter)가 없어서 바깥에서는 읽기만 할 수 있음
    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
