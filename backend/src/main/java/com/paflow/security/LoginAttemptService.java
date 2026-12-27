package com.paflow.security;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.paflow.employee.entity.Employee;
import com.paflow.employee.repository.EmployeeRepository;

/*
 * [폴더] security : 로그인과 "지금 누가 로그인했나"를 담당
 * [역할] 로그인 실패 횟수를 관리함. 5번 실패하면 계정이 잠김
 */
@Service
public class LoginAttemptService {

    private final EmployeeRepository employeeRepository;

    // [역할] 필요한 부품을 스프링이 넣어 주는 생성자 (생성자 주입)
    public LoginAttemptService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    // [역할] 로그인 실패: 실패 횟수를 1 올림
    @Transactional
    public void recordFailure(String email) {
        employeeRepository.findByEmail(email)

                .ifPresent(Employee::recordLoginFailure);
    }

    // [역할] 로그인 성공: 실패 횟수를 0으로 되돌림
    @Transactional
    public void recordSuccess(Integer employeeId) {
        employeeRepository.findById(employeeId)
                .ifPresent(Employee::resetLoginFailures);
    }

}
