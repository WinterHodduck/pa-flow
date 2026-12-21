package com.paflow.employee.entity;

import jakarta.persistence.*; // JPA 어노테이셔들 @Entity, @Id, @Colum 등등

@Entity // 이 클래스는 DB 테이블과 연결된다는 의미
@Table(name = "department") // 연결할 테이블 이름
public class Department {

    @Id // PK
    @GeneratedValue(strategy = GenerationType.IDENTITY) // PK는 DB의 auto_increment가 만듦
    @Column(name = "dept_id") // 연결할 컬럼 이름
    private Integer id; // MySQL INT = Java Integer

    @Column(name = "dept_name", nullable = false, length = 50)
    private String name;

    // 자기 참조: 상위 부서도 Department
    // @ManyToOne:여러 부서가 하나의 상위 부서에 속한다
    // LAZY: 상위 부서 정보는 실제로 꺼내 쓸 때 DB에서 가져온다(필요없는 조회 방지)
    // 자식이 호출된다고 항상 딸려나가는게 아니라 getParent().getName()하면 그때 출동
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_dept_id")
    private Department parent;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "head_emp_id")
    private Employee head;

    // JPA는 DB에서 읽은 값으로 객체를 만들 때, "빈 생성자"가 필요합니다
    // protected: JPA는 쓸 수 있지만, 다른 코드에서 아무렇게나 new하지 못하게 막는다
    protected Department() {
    }

    // 아무 데서나 값을 바꾸지 못하도록 getter만 만들고 setter는 만들지 않는다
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
