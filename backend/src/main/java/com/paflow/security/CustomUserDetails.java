package com.paflow.security;

import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.paflow.employee.entity.Employee;

// implements UserDetails: Spring Security가 정한 "사용자 정보 양식"을 우리 방식으로 채우겠다는 약속
// 인터페이스(UserDetails)에 선언된 메서드를 전부 만들어야 컴파일이 됩니다.

// Employee Entity를 그대로 들고 있지 않고 필요한 값만 복사해 둡니다.
// 이 객체는 로그인 후 세션에 계속 저장되는데,
// Entity를 넣으면 트랜잭션이 끝난 뒤 LAZY 데이터를 꺼낼 때 오류가 나고, 불필요한 정보(부서 객체 등)까지 세션에 남기 때문입니다.

public class CustomUserDetails implements UserDetails {

    private final Integer employeeId; // 5단계: "내가 쓴 문서인가?" 확인할 때 사용
    private final String email;
    private final String passwordHash; // 해시임, 원본은 모름
    private final String name;
    private final String status; // ACTIVE / LOCKED / RETIRED
    private final List<SimpleGrantedAuthority> authorities; // 권한 목록 (ROLE_EMPLOYEE 등)
    private final String deptName;

    public CustomUserDetails(Employee e) {
        this.employeeId = e.getId();
        this.email = e.getEmail();
        this.passwordHash = e.getPasswordHash();
        this.name = e.getName();
        this.status = e.getStatus();
        // Role 객체들을 Spring Security가 이해하는 권한 객체(SimpleGrantedAuthority)로 변환
        // {Role(ROLE_EMPLOYEE), Role(ROLE_FINANCE)} → [권한("ROLE_EMPLOYEE"), 권한("ROLE_FINANCE")]
        this.authorities = e.getRoles().stream()
                .map(role -> new SimpleGrantedAuthority(role.getName()))
                .toList();
        this.deptName = e.getDepartment().getName();
    }

    // ----- 아래는 UserDetails 인터페이스가 "반드시 만들라"고 정한 메서드들 -----
    // @Override: "부모(인터페이스)에 선언된 메서드를 내가 구현한다"는 표시.
    // 이름이나 매개변수를 틀리게 쓰면 컴파일러가 바로 알려 줌

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities; // 이 사용자의 권한 목록 -> 4-5의 hasRole()이 이걸 봄
    }

    @Override
    public String getPassword() {
        return passwordHash; // Spring Security가 PasswordEncoder로 입력 비밀번호와 비교할 값
    }

    @Override
    public String getUsername() {
        return email; // Spring Security의 "username" = 우리 프로젝트의 로그인 아이디 = 이메일
    }

    @Override
    public boolean isAccountNonExpired() {
        return true; // 계정 만료 기능은 쓰지 않음 → 항상 "만료 안 됨"
    }

    @Override
    public boolean isAccountNonLocked() {
        // false를 돌려주면 비밀번호가 맞아도 로그인 거부 ("계정이 잠겼습니다")
        // "LOCKED".equals(status): 리터럴을 앞에 두면 status가 null이어도 NullPointerException이 안 남
        return !"LOCKED".equals(status);
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true; // 비밀번호 만료 기능은 쓰지 않음
    }

    @Override
    public boolean isEnabled() {
        return !"RETIRED".equals(status); // 퇴사자는 로그인 불가
    }

    // ----- 내가 만든 추가 getter
    public Integer getEmployeeId() {
        return employeeId;
    }

    public String getName() {
        return name;
    }

    public String getDeptName() {
        return deptName;
    }
}
