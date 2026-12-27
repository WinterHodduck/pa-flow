package com.paflow.approval.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Component;

import com.paflow.approval.entity.ApprovalRule;
import com.paflow.approval.entity.ApproverType;
import com.paflow.approval.repository.ApprovalRuleRepository;
import com.paflow.employee.entity.Department;
import com.paflow.employee.entity.Employee;
import com.paflow.employee.repository.DepartmentRepository;

/*
 * [폴더] approval/service : 결재 - 업무 규칙을 처리하는 곳. 권한, 상태, 순서를 판단함
 * [역할] 금액과 기안자를 보고 누가 결재할지 정함
 */
@Component
public class ApprovalLineResolver {

    private static final String FINANCE_DEPT_NAME = "재무팀";

    private final ApprovalRuleRepository ruleRepository;
    private final DepartmentRepository departmentRepository;

    // [역할] 필요한 부품을 스프링이 넣어 주는 생성자 (생성자 주입)
    public ApprovalLineResolver(ApprovalRuleRepository ruleRepository, DepartmentRepository departmentRepository) {
        this.ruleRepository = ruleRepository;
        this.departmentRepository = departmentRepository;
    }

    // [역할] 결재자 목록을 순서대로 만듦. 기안자 본인과 중복된 사람은 뺌
    public List<Employee> resolve(Employee drafter, BigDecimal amount) {

        List<ApprovalRule> rules = ruleRepository.findByMinAmountLessThanEqualOrderByStepNoAsc(amount);
        List<Employee> approvers = new ArrayList<>();
        Set<Integer> addedIds = new HashSet<>();

        addedIds.add(drafter.getId());

        for (ApprovalRule rule : rules) {
            Employee approver = findApprover(rule.getApproverType(), drafter);

            if (approver != null && addedIds.add(approver.getId())) {
                approvers.add(approver);
            }
        }

        if (approvers.isEmpty()) {
            approvers.add(fallbackApprover(drafter));
        }
        return approvers;
    }

    // [역할] 결재자 종류(팀장 등)를 실제 직원으로 바꿈
    private Employee findApprover(ApproverType type, Employee drafter) {
        Department myDept = drafter.getDepartment();

        return switch (type) {
            case TEAM_LEAD -> myDept.getHead();
            case DIVISION_HEAD -> (myDept.getParent() == null) ? null : myDept.getParent().getHead();
            case FINANCE_HEAD -> findFinanceDept().getHead();
        };
    }

    // [역할] 결재자가 한 명도 안 남았을 때 대신 결재할 사람을 정함
    private Employee fallbackApprover(Employee drafter) {
        Department financeDept = findFinanceDept();
        Employee financeHead = financeDept.getHead();

        if ((financeHead != null && !financeHead.getId().equals(drafter.getId()))) {
            return financeHead;
        }
        return financeDept.getParent().getHead();
    }

    // [역할] 재무팀 부서를 찾음
    private Department findFinanceDept() {
        return departmentRepository.findByName(FINANCE_DEPT_NAME)

                .orElseThrow(() -> new IllegalStateException("재무팀 부서가 없습니다: " + FINANCE_DEPT_NAME));
    }

}
