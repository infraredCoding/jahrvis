package com.imraninfrared.jahrvis.dtos.finance;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record FinanceLoanPaymentDto(
        Long id,
        Long loanId,
        @NotNull(message = "A payment date is required.")
        LocalDate date,
        @NotNull(message = "A payment amount is required.")
        @DecimalMin(value = "0.01", message = "Payment amount must be greater than zero.")
        BigDecimal amount,
        @Size(max = 2000, message = "Note must be 2000 characters or fewer.")
        String note
) {
}
