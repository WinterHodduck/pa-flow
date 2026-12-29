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
@Entity // 이 클래스는 DB 테이블과 연결된 객체라고 알려주는 어노테이션
@Table(name = "employee") // 연결할 테이블 이름 명시
public class Employee {

    // 로그인 실패를 몇 번까지 허용할지 정한 상수. 변경 불가능한 상수는 보통 대문자로 표기
    // static: 객체마다 따로 갖지 않고 클래스에 하나만 있어서 모든 직원이 함께 씀. final: 값을 바꿀 수 없음
    // 숫자 5를 바로 쓰지 않는 이유: 무슨 뜻인지 이름으로 보이고, 기준이 바뀌면 여기만 고치면 됨
    private static final int MAX_FAILED_LOGIN = 5;

    @Id // PK임을 알려줌
    @GeneratedValue(strategy = GenerationType.IDENTITY) // PK 번호는 DB의 auto_increment가 정함
    @Column(name = "emp_id") // 연결한 컬럼 이름 명시
    private Integer id;

    @Column(name = "emp_no", nullable = false, length = 10) // null 불가, 길이 10자 이내
    private String empNo;

    @Column(name = "emp_name", nullable = false, length = 30)
    private String name;

    @Column(name = "email", nullable = false, length = 100)
    private String email;

    // 비밀번호 원문이 아니라 알아볼 수 없게 바꾼 값(해시)을 저장함
    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    // 다대일 관계. 직원이 다, 부서가 일
    // 직원 한 명은 부서가 하나뿐이라, 외래키 dept_id는 "다"인 employee 테이블에 있음
    // LAZY: 부서 정보는 그 값을 실제로 쓸 때만 조회함
    // optional = false: 소속 부서가 반드시 있어야 함
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dept_id")
    private Department department;

    @Column(name = "position_code", nullable = false, length = 20)
    private String positionCode;

    // 계정 상태. ACTIVE(사용 가능), LOCKED(잠김) 등
    @Column(name = "status", nullable = false, length = 10)
    private String status;

    @Column(name = "failed_login_count", nullable = false)
    private int failedLoginCount;

    // [역할] JPA가 DB에서 꺼낸 값을 담을 객체를 만들 때 쓰는 빈 생성자
    // protected라서 다른 패키지에서는 이 클래스의 객체를 만들 수 없음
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

    // 다대다 관계. 직원 한 명이 역할을 여러 개 가질 수 있고, 역할 하나도 직원 여러 명이 가질 수 있음
    // 외래키 칸 하나에는 번호를 하나만 적을 수 있어서, 두 테이블 사이에 연결 다리 역할을 하는 중간 테이블을 둠
    @ManyToMany(fetch = FetchType.LAZY)
    // 중간 테이블의 이름이 employee_role. 아래 두 컬럼은 모두 외래키이고 직원과 역할의 PK를 하나씩 가리킴
    // joinColumns: 나(직원)를 가리키는 컬럼, inverseJoinColumns: 상대(역할)를 가리키는 컬럼
    @JoinTable(name = "employee_role", joinColumns = @JoinColumn(name = "emp_id"), inverseJoinColumns = @JoinColumn(name = "role_id"))
    // Set: 같은 역할이 중복으로 들어가지 않음. new HashSet<>(): null 대신 빈 상자로 시작
    private Set<Role> roles = new HashSet<>();

    // [역할] 실패 횟수를 1 올리고, 5번이 되면 계정을 잠금
    // save()가 없어도 저장되는 이유: JPA가 DB에서 꺼냈을 때의 값과 트랜잭션이 끝날 때의 값을 비교해서
    // 달라진 것이 있으면 UPDATE를 보냄. 이를 변경 감지라고 함 (트랜잭션 안에서만 됨)
    public void recordLoginFailure() {
        this.failedLoginCount++; // 이 직원 객체의 실패 횟수를 1 증가
        if (this.failedLoginCount >= MAX_FAILED_LOGIN) { // 실패 횟수가 5 이상이면
            this.status = "LOCKED"; // 이 직원의 상태를 LOCKED(잠김)로 바꿈
        }
    }

    // [역할] 실패 횟수를 0으로 되돌림
    // 로그인에 성공했을 때 사용. 상태는 그대로 둠
    public void resetLoginFailures() {
        this.failedLoginCount = 0;
    }

    // [역할] 잠긴 계정을 다시 쓸 수 있게 함
    // 관리자가 잠금을 풀 때 사용. 상태를 ACTIVE로 바꾸고 실패 횟수도 0으로 초기화함
    public void unlock() {
        this.status = "ACTIVE";
        this.failedLoginCount = 0;
    }
}