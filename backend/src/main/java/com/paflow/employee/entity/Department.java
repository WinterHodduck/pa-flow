package com.paflow.employee.entity;

import jakarta.persistence.*;

/*
 * [폴더] employee/entity : 직원과 부서 - DB 테이블의 한 줄을 자바 객체로 표현한 것
 * [역할] 부서. 상위 부서(parent)와 부서장(head)을 알고 있어서 결재자를 찾을 때 쓰임
 */
@Entity
@Table(name = "department")
public class Department {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "dept_id")
    private Integer id;

    @Column(name = "dept_name", nullable = false, length = 50)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_dept_id")
    private Department parent;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "head_emp_id")
    private Employee head;

    // [역할] JPA가 DB에서 꺼낸 값을 담을 객체를 만들 때 쓰는 빈 생성자
    protected Department() {
    }

    // [역할] 값을 꺼내는 메서드들 (getter). private 필드를 바깥에서 읽을 수 있게 해 줌
    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Department getParent() {
        return parent;
    }

    public Employee getHead() {
        return head;
    }
}
