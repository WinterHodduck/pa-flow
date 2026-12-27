package com.paflow.budget.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.paflow.budget.dto.BudgetResponse;
import com.paflow.budget.service.BudgetService;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/*
 * [폴더] budget/controller : 예산 - 요청을 받는 창구. 주소(URL)와 메서드를 연결하고 실제 일은 Service에 맡김
 * [역할] 예산을 조회하는 창구
 */
@RestController
@RequestMapping("/api/budgets")
public class BudgetController {

    private final BudgetService budgetService;

    // [역할] 필요한 부품을 스프링이 넣어 주는 생성자 (생성자 주입)
    public BudgetController(BudgetService budgetService) {
        this.budgetService = budgetService;
    }

    // [역할] 예산 하나
    @GetMapping("/{id}")
    public BudgetResponse findById(@PathVariable("id") Integer id) {
        return budgetService.findById(id);
    }

    // [역할] 한 분기의 예산 목록. 연도와 분기가 맞는 범위인지 검사함
    @GetMapping
    public List<BudgetResponse> findByQuarter(
            @RequestParam("year") @Min(value = 1945, message = "연도는 1945~2100 사이여야 합니다") @Max(value = 2100, message = "연도는 1945~2100 사이여야 합니다") Integer year,
            @RequestParam("quarter") @Min(value = 1, message = "분기는 1~4 사이여야 합니다") @Max(value = 4, message = "분기는 1~4 사이여야 합니다") Integer quarter) {
        return budgetService.findByQuarter(year, quarter);
    }

}
