package com.paflow.security;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.paflow.employee.entity.Employee;
import com.paflow.employee.repository.EmployeeRepository;

// 로그인 시도 결과(성공·실패)를 DB에 기록하는 담당
// AuthController와 "다른 Bean"이어야 @Transactional이 동작하므로 따로 만듦
@Service
public class LoginAttemptService {

    private final EmployeeRepository employeeRepository;

    public LoginAttemptService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    // 로그인 실패 기록
    // @Transactional (readOnly 없음!): 값을 바꾸는 메서드라 변경 감지가 동작해야 함 (03 문서 46번)
    // 이 메서드가 정상적으로 끝나는 순간 커밋 → UPDATE가 DB에 확정됨
    // 그 뒤에 Controller가 예외를 던져도 이미 끝난 트랜잭션이라 롤백되지 않음
    @Transactional
    public void recordFailure(String email) {
        employeeRepository.findByEmail(email)
                // 없는 이메일이면 아무것도 안 함 (오류도 아니고, 단서도 주지 않음)
                // Employee::recordLoginFailure = e -> e.recordLoginFailure() (메서드 참조, 03 문서 35번)
                .ifPresent(Employee::recordLoginFailure);
    }

    // 로그인 성공 기록: 실패 횟수 초기화
    // 성공한 사람은 반드시 존재하지만, 모양을 맞추려고 ifPresent 사용
    @Transactional
    public void recordSuccess(Integer employeeId) {
        employeeRepository.findById(employeeId)
                .ifPresent(Employee::resetLoginFailures);
    }

}
