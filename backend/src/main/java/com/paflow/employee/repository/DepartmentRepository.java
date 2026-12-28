package com.paflow.employee.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.paflow.employee.entity.Department;

/*
 * [폴더] employee/repository : 직원과 부서 - DB에서 꺼내고 저장하는 곳. 판단은 하지 않음
 * [역할] 부서를 DB에서 꺼냄
 */
// 인터페이스이므로 메서드를 선언만 해 놓은 상태. 구현 객체는 서버가 켜질 때 스프링이 대신 만들어 줌
// JpaRepository<Entity 클래스, PK의 자바 타입>: 어느 Entity를 다룰지 알려 줌
// 물려받은 덕분에 findAll(), findById(), save()를 바로 쓸 수 있음
public interface DepartmentRepository extends JpaRepository<Department, Integer> {

    // [역할] 모든 부서를 상위 부서와 함께 한 번에 가져옴
    // @Query: 실행할 쿼리를 직접 작성. SQL이 아니라 JPQL이라서 테이블과 컬럼 대신 클래스와 필드 이름을 씀
    // left join: 상위 부서가 없는(parent가 null인) 부서도 조회 결과에 나옴
    // fetch: 상위 부서까지 한 번의 조회로 함께 가져옴
    //        없으면 상위 부서 이름을 쓸 때마다 조회가 더 나감 (N+1 문제)
    // order by d.id: 부서의 id를 오름차순으로 정렬 (내림차순은 끝에 desc)
    @Query("select d from Department d left join fetch d.parent order by d.id")
    // Department 객체를 여러 개 반환하므로 List
    List<Department> findAllWithParent();

    // [역할] 부서 하나를 상위 부서와 함께 가져옴
    // 전반적으로 위와 동일. where로 id가 같은 부서만 가져옴
    // :id는 나중에 값을 넣을 빈칸
    @Query("select d from Department d left join fetch d.parent where d.id = :id")
    // 검색 결과가 1개일 수도, 없을 수도 있어서 Optional이라는 상자에 담아 반환
    // @Param("id"): 받은 값을 쿼리의 :id 자리에 넣음 (컬럼명 dept_id가 아니라 빈칸의 이름)
    Optional<Department> findByIdWithParent(@Param("id") Integer id);

    // [역할] 이름으로 부서를 찾음. 재무팀을 찾을 때 씀
    // @Query가 없는 이유: 메서드 이름이 곧 쿼리. findBy(찾기) + Name(name 필드가 같은 것)
    // 그래서 이름을 마음대로 바꾸면 안 됨
    Optional<Department> findByName(String name);
}
