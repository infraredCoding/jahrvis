package com.imraninfrared.jahrvis.dtos.finance;

import com.imraninfrared.jahrvis.enums.finance.BudgetPeriodType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record FinanceBudgetDto(
        Long id,
        @NotBlank(message = "A budget name is required.")
        @Size(max = 120, message = "Budget name must be 120 characters or fewer.")
        String name,
        @NotNull(message = "A budget period type is required.")
        BudgetPeriodType periodType,
        @NotNull(message = "A limit amount is required.")
        @DecimalMin(value = "0", message = "Limit amount cannot be negative.")
        BigDecimal limitAmount,
        Boolean carryForwardEnabled,
        @Size(max = 2000, message = "Notes must be 2000 characters or fewer.")
        String notes,
        LocalDate periodStart,
        BigDecimal carriedOverAdjustment,
        BigDecimal spent,
        BigDecimal effectiveLimit,
        BigDecimal remaining,
        BigDecimal overspent,
        Boolean canCarryForward
) {
}
