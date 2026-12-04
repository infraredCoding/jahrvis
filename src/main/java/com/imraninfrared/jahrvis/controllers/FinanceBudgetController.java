package com.imraninfrared.jahrvis.controllers;

import com.imraninfrared.jahrvis.dtos.finance.FinanceBudgetDto;
import com.imraninfrared.jahrvis.enums.finance.BudgetPeriodType;
import com.imraninfrared.jahrvis.services.FinanceBudgetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("api/v1/finance/budgets")
@RequiredArgsConstructor
public class FinanceBudgetController {
    private final FinanceBudgetService financeBudgetService;

    @GetMapping
    public ResponseEntity<List<FinanceBudgetDto>> getBudgets(
            @RequestParam(required = false) BudgetPeriodType periodType,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return ResponseEntity.ok(financeBudgetService.getBudgets(periodType, date));
    }

    @GetMapping("/{id}")
    public ResponseEntity<FinanceBudgetDto> getBudget(
            @PathVariable Long id,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return ResponseEntity.ok(financeBudgetService.getBudget(id, date));
    }

    @PostMapping
    public ResponseEntity<FinanceBudgetDto> addBudget(@Valid @RequestBody FinanceBudgetDto budget) {
        return new ResponseEntity<>(financeBudgetService.addBudget(budget), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<FinanceBudgetDto> updateBudget(@PathVariable Long id, @Valid @RequestBody FinanceBudgetDto budget) {
        return ResponseEntity.ok(financeBudgetService.updateBudget(id, budget));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBudget(@PathVariable Long id) {
        financeBudgetService.deleteBudget(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/carry-forward")
    public ResponseEntity<FinanceBudgetDto> carryForward(
            @PathVariable Long id,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodStart
    ) {
        return ResponseEntity.ok(financeBudgetService.carryForward(id, periodStart));
    }
}
