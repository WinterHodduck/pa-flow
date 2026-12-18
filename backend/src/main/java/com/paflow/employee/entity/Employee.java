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

@Entity
@Table(name = "employee")
public class Employee {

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

    // 사용자가 설정한 비밀번호는 어디에도 저장되지 않음. 저장되는건 비밀번호의 해시
    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    // 여러 직원이 한 부서에 속함. 즉, 외래키. 자바측에서는 int dept_id 대신에 department 객체를 들고 있음
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dept_id")
    private Department department;

    @Column(name = "position_code", nullable = false, length = 20)
    private String positionCode;

    @Column(name = "status", nullable = false, length = 10)
    private String status;

    @Column(name = "failed_login_count", nullable = false)
    private int failedLoginCount; // Null이 허용되지 않는 숫자 컬럼이라 null이 될 수 없는 int를 사용

    // @Getter를 사용하면 해결될 일이지만 하나하나 눈으로 익히기 위해 직접 수동 입력
    protected Employee() {
    }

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

    // 다대다(N:M): 직원 한 명이 여러 역할, 역할 하나도 여러 직원
    // @JoinTable: 중간 연결 테이블(employee_role)을 거쳐서 연결한다고 알려 줌
    // joinColumns → 연결 테이블에서 "나(Employee)"를 가리키는 컬럼
    // inverseJoinColumns → 연결 테이블에서 "상대(Role)"를 가리키는 컬럼
    // 연결 테이블은 컬럼이 두 개뿐이라 따로 Entity를 만들지 않아도 JPA가 알아서 다룸
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "employee_role", joinColumns = @JoinColumn(name = "emp_id"), inverseJoinColumns = @JoinColumn(name = "role_id"))
    private Set<Role> roles = new HashSet<>();

    public Set<Role> getRoles() {
        return roles;
    }

    // ===== 로그인 잠금 규칙 (4-6) =====
    // static final: 모든 직원이 공유하는 바뀌지 않는 값 = 상수 (03 문서 25번)
    // 숫자 5를 코드 곳곳에 직접 쓰지 않고 이름을 붙여 두면, 규칙이 바뀌어도 이 한 줄만 고치면 됨
    private static final int MAX_FAILED_LOGIN = 5;

    // 로그인 실패 1회 기록. 5회가 되면 계정을 잠금
    // setter(setFailedLoginCount) 대신 "무슨 일이 일어났는지"를 이름으로 드러내는 메서드
    // → 아무 데서나 count를 마음대로 바꾸지 못하고, 반드시 이 규칙을 거쳐야 함
    public void recordLoginFailure() {
        this.failedLoginCount++;
        if (this.failedLoginCount >= MAX_FAILED_LOGIN) {
            this.status = "LOCKED";
        }
    }

    // 로그인 성공: 실패 횟수 초기화
    // 이미 0이면 값이 바뀌지 않으므로 변경 감지가 UPDATE를 실행하지 않음
    public void resetLoginFailures() {
        this.failedLoginCount = 0;
    }

    // 관리자의 잠금 해제: 상태와 실패 횟수를 함께 되돌림
    // 둘 중 하나만 되돌리면 "ACTIVE인데 count 5" 같은 어긋난 상태가 생길 수 있어서 한 메서드로 묶음
    public void unlock() {
        this.status = "ACTIVE";
        this.failedLoginCount = 0;
    }
}
