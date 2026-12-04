package com.imraninfrared.jahrvis.services;

import com.imraninfrared.jahrvis.dtos.finance.FinanceBudgetDto;
import com.imraninfrared.jahrvis.enums.finance.BudgetPeriodType;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public interface FinanceBudgetService {
    List<FinanceBudgetDto> getBudgets(BudgetPeriodType periodType, LocalDate date);

    FinanceBudgetDto getBudget(Long id, LocalDate date);

    FinanceBudgetDto addBudget(FinanceBudgetDto budget);

    FinanceBudgetDto updateBudget(Long id, FinanceBudgetDto budget);

    void deleteBudget(Long id);

    FinanceBudgetDto carryForward(Long id, LocalDate periodStart);
}
