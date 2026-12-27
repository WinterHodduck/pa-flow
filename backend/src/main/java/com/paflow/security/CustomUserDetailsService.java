package com.paflow.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.paflow.employee.entity.Employee;
import com.paflow.employee.repository.EmployeeRepository;

/*
 * [폴더] security : 로그인과 "지금 누가 로그인했나"를 담당
 * [역할] 로그인할 때 이메일로 직원을 찾아 주는 클래스. 스프링 시큐리티가 부름
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final EmployeeRepository employeeRepository;

    // [역할] 필요한 부품을 스프링이 넣어 주는 생성자 (생성자 주입)
    public CustomUserDetailsService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    // [역할] 이메일로 직원과 역할을 찾아 CustomUserDetails로 돌려줌
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) {
        Employee employee = employeeRepository.findByEmailWithRoles(username)
                .orElseThrow(() -> new UsernameNotFoundException("사용자를 찾을 수 없습니다: " + username));
        return new CustomUserDetails(employee);
    }
}
