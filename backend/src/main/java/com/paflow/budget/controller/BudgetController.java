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

// @Controller는 반환값으로 화면 이름을 주는 반면에 @RestController는 반환값으로 응답으로 보낼 데이터를 준다
// 따라서 이전 실습에서 @Controller를 활용했을 때는 html 파일의 이름이 반환값이었던 것이다. 
@RestController
@RequestMapping("/api/budgets")
public class BudgetController {

    private final BudgetService budgetService;

    public BudgetController(BudgetService budgetService) {
        this.budgetService = budgetService;
    }

    @GetMapping("/{id}")
    public BudgetResponse findById(@PathVariable("id") Integer id) {
        return budgetService.findById(id);
    }

    @GetMapping
    public List<BudgetResponse> findByQuarter(
            @RequestParam("year") @Min(value = 1945, message = "연도는 1945~2100 사이여야 합니다") @Max(value = 2100, message = "연도는 1945~2100 사이여야 합니다") Integer year,
            @RequestParam("quarter") @Min(value = 1, message = "분기는 1~4 사이여야 합니다") @Max(value = 4, message = "분기는 1~4 사이여야 합니다") Integer quarter) {
        return budgetService.findByQuarter(year, quarter);
    }

}
