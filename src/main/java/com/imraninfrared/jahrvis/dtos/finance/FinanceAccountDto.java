package com.imraninfrared.jahrvis.dtos.finance;

import com.imraninfrared.jahrvis.enums.finance.AccountType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record FinanceAccountDto(
        Long id,
        @NotBlank(message = "An account name is required.")
        @Size(max = 120, message = "Account name must be 120 characters or fewer.")
        String name,
        @NotNull(message = "An account type is required.")
        AccountType type,
        @Size(max = 120, message = "Institution must be 120 characters or fewer.")
        String institution,
        @Size(max = 64, message = "Account number must be 64 characters or fewer.")
        String accountNumber,
        @DecimalMin(value = "0", message = "Starting balance cannot be negative.")
        BigDecimal startingBalance,
        BigDecimal currentBalance,
        @Size(max = 2000, message = "Notes must be 2000 characters or fewer.")
        String notes,
        Boolean archived
) {
}
