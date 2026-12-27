package com.paflow.budget.entity;

import jakarta.persistence.*;

/*
 * [폴더] budget/entity : 예산 - DB 테이블의 한 줄을 자바 객체로 표현한 것
 * [역할] 프로젝트: 예산을 쓰는 게임이나 사업 (예: 검은사막 PC)
 */
@Entity
@Table(name = "project")
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "project_id")
    private Integer id;

    @Column(name = "project_code", nullable = false, length = 20)
    private String code;

    @Column(name = "project_name", nullable = false, length = 50)
    private String name;

    // [역할] JPA가 DB에서 꺼낸 값을 담을 객체를 만들 때 쓰는 빈 생성자
    protected Project() {

    }

    // [역할] 값을 꺼내는 메서드들 (getter). private 필드를 바깥에서 읽을 수 있게 해 줌
    public Integer getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

}
