package com.paflow.employee.entity;

import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/*
 * [폴더] employee/entity : 직원과 부서 - DB 테이블의 한 줄을 자바 객체로 표현한 것
 * [역할] 직원. 로그인 정보와 소속 부서, 역할을 갖고 있음
 */
@Entity // 이 클래스는 DB 테이블을 객체로 만든거
@Table(name = "employee") // 테이블 이름 명시
public class Employee {

    private static final int MAX_FAILED_LOGIN = 5;
    // 이 클래스 전역에 영향을 끼치는 변수, fianl이라 변경 불가능한 상수는 보통 대문자로 표기

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "emp_id")
    private Integer id;

    @Column(name = "emp_no", nullable = false, length = 10)
    private String empNo;

    @Column(name = "emp_name", nullable = false, length = 30)
    private String name;

    @Column(name = "email", nullable = false, length = 100)
    private String email;

    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dept_id")
    private Department department;

    @Column(name = "position_code", nullable = false, length = 20)
    private String positionCode;

    @Column(name = "status", nullable = false, length = 10)
    private String status;

    @Column(name = "failed_login_count", nullable = false)
    private int failedLoginCount;

    // [역할] JPA가 DB에서 꺼낸 값을 담을 객체를 만들 때 쓰는 빈 생성자
    protected Employee() {
    }

    // [역할] 값을 꺼내는 메서드들 (getter). private 필드를 바깥에서 읽을 수 있게 해 줌
    public Integer getId() {
        return id;
    }

    public String getEmpNo() {
        return empNo;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public Department getDepartment() {
        return department;
    }

    public String getPositionCode() {
        return positionCode;
    }

    public String getStatus() {
        return status;
    }

    public int getFailedLoginCount() {
        return failedLoginCount;
    }

    public Set<Role> getRoles() {
        return roles;
    }

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "employee_role", joinColumns = @JoinColumn(name = "emp_id"), inverseJoinColumns = @JoinColumn(name = "role_id"))
    private Set<Role> roles = new HashSet<>();

    // [역할] 실패 횟수를 1 올리고, 5번이 되면 계정을 잠금
    public void recordLoginFailure() {
        this.failedLoginCount++;
        if (this.failedLoginCount >= MAX_FAILED_LOGIN) {
            this.status = "LOCKED";
        }
    }

    // [역할] 실패 횟수를 0으로 되돌림
    public void resetLoginFailures() {
        this.failedLoginCount = 0;
    }

    // [역할] 잠긴 계정을 다시 쓸 수 있게 함
    public void unlock() {
        this.status = "ACTIVE";
        this.failedLoginCount = 0;
    }
}
