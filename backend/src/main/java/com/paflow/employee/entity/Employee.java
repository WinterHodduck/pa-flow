package com.paflow.employee.entity;

import jakarta.persistence.*;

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
}
