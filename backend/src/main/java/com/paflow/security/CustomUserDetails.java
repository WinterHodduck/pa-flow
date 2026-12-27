package com.paflow.security;

import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.paflow.employee.entity.Employee;

/*
 * [폴더] security : 로그인과 "지금 누가 로그인했나"를 담당
 * [역할] 로그인한 사람의 정보 카드. 우리 Employee를 스프링 시큐리티가 이해하는 모양으로 바꾼 것이며 세션에 저장됨
 */
public class CustomUserDetails implements UserDetails {

    private final Integer employeeId;
    private final String email;
    private final String passwordHash;
    private final String name;
    private final String status;
    private final List<SimpleGrantedAuthority> authorities;
    private final String deptName;

    // [역할] 직원(Employee)에서 로그인에 필요한 값만 꺼내 담음
    public CustomUserDetails(Employee e) {
        this.employeeId = e.getId();
        this.email = e.getEmail();
        this.passwordHash = e.getPasswordHash();
        this.name = e.getName();
        this.status = e.getStatus();

        this.authorities = e.getRoles().stream()
                .map(role -> new SimpleGrantedAuthority(role.getName()))
                .toList();
        this.deptName = e.getDepartment().getName();
    }

    // [역할] 이 사람의 역할 목록 (예: ROLE_ADMIN)
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    // [역할] 암호화된 비밀번호. 시큐리티가 입력한 비밀번호와 비교할 때 씀
    @Override
    public String getPassword() {
        return passwordHash;
    }

    // [역할] 로그인 아이디. 우리 프로젝트에서는 이메일
    @Override
    public String getUsername() {
        return email;
    }

    // [역할] 계정 기간이 끝나지 않았나? 우리는 쓰지 않는 기능
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    // [역할] 계정이 잠기지 않았나? false면 로그인이 거절됨
    @Override
    public boolean isAccountNonLocked() {

        return !"LOCKED".equals(status);
    }

    // [역할] 비밀번호 기간이 끝나지 않았나? 우리는 쓰지 않는 기능
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    // [역할] 사용할 수 있는 계정인가? 퇴사자(RETIRED)면 false
    @Override
    public boolean isEnabled() {
        return !"RETIRED".equals(status);
    }

    // [역할] 값을 꺼내는 메서드들 (getter). private 필드를 바깥에서 읽을 수 있게 해 줌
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
