package com.imraninfrared.jahrvis.dtos.finance;

import com.imraninfrared.jahrvis.enums.finance.LoanDirection;
import com.imraninfrared.jahrvis.enums.finance.LoanStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record FinanceLoanDto(
        Long id,
        @NotNull(message = "A loan direction is required.")
        LoanDirection direction,
        @NotBlank(message = "A counterparty is required.")
        @Size(max = 120, message = "Counterparty must be 120 characters or fewer.")
        String counterparty,
        @NotNull(message = "A principal amount is required.")
        @DecimalMin(value = "0.01", message = "Principal must be greater than zero.")
        BigDecimal principal,
        @DecimalMin(value = "0", message = "Remaining amount cannot be negative.")
        BigDecimal remainingAmount,
        LocalDate startDate,
        LocalDate dueDate,
        LoanStatus status,
        @Size(max = 2000, message = "Notes must be 2000 characters or fewer.")
        String notes
) {
}
