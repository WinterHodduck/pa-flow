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

// "금액과 기안자를 보고 결재자 목록을 정하는" 규칙 담당 (명세서 7-2)
// @Component: Bean 등록. @Service와 기능은 같고, 업무 흐름이 아닌 "도구" 성격이라 이걸 씀
@Component
public class ApprovalLineResolver {

    // 재무팀을 찾을 부서 이름 (DB의 dept_name과 정확히 같아야 함 → 위 쿼리로 확인)
    private static final String FINANCE_DEPT_NAME = "재무팀";

    private final ApprovalRuleRepository ruleRepository;
    private final DepartmentRepository departmentRepository;

    public ApprovalLineResolver(ApprovalRuleRepository ruleRepository, DepartmentRepository departmentRepository) {
        this.ruleRepository = ruleRepository;
        this.departmentRepository = departmentRepository;
    }

    // 결재자 목록을 결재 순서대로 돌려줌
    public List<Employee> resolve(Employee drafter, BigDecimal amount) {
        // ① 금액에 해당하는 규칙들 (step_no 순). 500만원이면 TEAM_LEAD, DIVISION_HEAD 두 줄
        List<ApprovalRule> rules = ruleRepository.findByMinAmountLessThanEqualOrderByStepNoAsc(amount);
        List<Employee> approvers = new ArrayList<>(); // 결과: 순서가 중요해서 List
        Set<Integer> addedIds = new HashSet<>(); // 이미 넣은 사람의 id (중복 확인용)

        // 기안자 본인을 처음부터 "이미 넣은 사람"으로 등록 → 아래에서 자동으로 제외됨
        addedIds.add(drafter.getId());

        // ② 규칙 하나하나를 실제 사람으로 바꿈 (향상된 for: 순서 번호가 필요 없으니까)
        for (ApprovalRule rule : rules) {
            Employee approver = findApprover(rule.getApproverType(), drafter);
            // Set.add()는 새로 들어가면 true, 이미 있으면 false를 돌려줌
            // → "처음 보는 사람일 때만" 결과에 추가 = 중복 제거 + 기안자 제외를 한 줄로
            if (approver != null && addedIds.add(approver.getId())) {
                approvers.add(approver);
            }
        }

        // ③ 결재선이 비었으면 (팀장이 100만원 미만 기안 등) 대체 결재자 한 명
        if (approvers.isEmpty()) {
            approvers.add(fallbackApprover(drafter));
        }
        return approvers;
    }

    // 결재자 종료 -> 실제 사람
    private Employee findApprover(ApproverType type, Employee drafter) {
        Department myDept = drafter.getDepartment(); // 기안자의 부서 (보통 팀)

        // switch 식 (03 문서 58번). enum 세 개를 모두 다뤄서 default 없음
        return switch (type) {
            case TEAM_LEAD -> myDept.getHead(); // 내 팀의 팀장
            case DIVISION_HEAD -> (myDept.getParent() == null) ? null : myDept.getParent().getHead();
            case FINANCE_HEAD -> findFinanceDept().getHead();
        };
    }

    // 대체 결재자: 재무팀장. 기안자가 재무팀장 본인이면 그 위 본부장(경영지원본부장)
    private Employee fallbackApprover(Employee drafter) {
        Department financeDept = findFinanceDept();
        Employee financeHead = financeDept.getHead();
        // Integer끼리는 == 말고 equals (03 문서 22번과 같은 이유: 객체 비교)
        if ((financeHead != null && !financeHead.getId().equals(drafter.getId()))) {
            return financeHead;
        }
        return financeDept.getParent().getHead();
    }

    private Department findFinanceDept() {
        return departmentRepository.findByName(FINANCE_DEPT_NAME)
                // 재무팀이 없으면 데이터 설정 오류 → 사용자 잘못이 아니라 500이 맞음
                .orElseThrow(() -> new IllegalStateException("재무팀 부서가 없습니다: " + FINANCE_DEPT_NAME));
    }

}
