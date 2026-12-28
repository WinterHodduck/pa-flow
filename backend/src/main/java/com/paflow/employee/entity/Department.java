package com.paflow.employee.entity;

import jakarta.persistence.*;

/*
 * [폴더] employee/entity : 직원과 부서 - DB 테이블의 한 줄을 자바 객체로 표현한 것
 * [역할] 부서. 상위 부서(parent)와 부서장(head)을 알고 있어서 결재자를 찾을 때 쓰임
 */
@Entity // DB 테이블과 연결된 객체임을 JPA에게 알리는 어노테이션
@Table(name = "department") // 연결할 DB 테이블 이름 지정
public class Department {

    @Id // 아래의 변수가 PK임을 알리는 어노테이션
    @GeneratedValue(strategy = GenerationType.IDENTITY) // PK 번호는 DB의 auto_increment가 정함
    @Column(name = "dept_id") // DB의 dept_id 컬럼과 연결됨
    private Integer id;

    // dept_name 컬럼과 연결. null 값은 가질 수 없음. 길이는 50자 이내로 제한
    // (우리 테이블은 SQL 파일로 만들었으므로 실제 제한은 DB에도 걸려 있음)
    @Column(name = "dept_name", nullable = false, length = 50)
    private String name;

    // 다대일 관계. 부서 여러 개(다)가 같은 상위 부서 하나(일)를 가질 수 있음
    // 외래키는 "다" 쪽 테이블이 가지고 있고, "일"의 PK를 가리킴
    // LAZY: 부서를 조회할 때 상위 부서는 바로 가져오지 않고, getParent().getName()처럼 값을 실제로 쓸 때 가져옴
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_dept_id") // 외래키의 경우 @Column 대신 @JoinColumn 사용. 괄호 안은 외래키 컬럼 이름
    private Department parent; // 자기 자신을 참조하는 경우. DB에는 부서 번호(숫자)가 있지만 자바에서는 Department 객체로 다룸

    // 마찬가지로 다대일. 부서(다)가 직원(일)을 부서장으로 가리킴
    // 외래키 head_emp_id는 "다"인 department 테이블에 있음
    // (비교: 직원의 소속 부서는 직원이 "다"라서 외래키 dept_id가 employee 테이블에 있음)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "head_emp_id")
    private Employee head;

    // [역할] JPA가 DB에서 꺼낸 값을 담을 객체를 만들 때 쓰는 빈 생성자
    // JPA는 빈 생성자가 꼭 필요함
    // protected: 다른 패키지에서 new Department()로 빈 부서를 만드는 것을 막음 (같은 패키지와 자식 클래스는 가능)
    protected Department() {
    }

    // [역할] 값을 꺼내는 메서드들 (getter). private 필드를 바깥에서 읽을 수 있게 해 줌
    // 이름은 DB 컬럼이 아니라 필드 이름을 따름: head → getHead() (getHeadEmpId()가 아님)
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
