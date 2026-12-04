package com.imraninfrared.jahrvis.dtos.finance;

import com.imraninfrared.jahrvis.enums.finance.TransactionType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record FinanceTransactionDto(
        Long id,
        @NotNull(message = "A transaction date is required.")
        LocalDate date,
        @NotNull(message = "A transaction type is required.")
        TransactionType type,
        @NotNull(message = "An amount is required.")
        @DecimalMin(value = "0.01", message = "Amount must be greater than zero.")
        BigDecimal amount,
        @NotNull(message = "An account is required.")
        Long accountId,
        String accountName,
        Long toAccountId,
        String toAccountName,
        Long categoryId,
        String categoryName,
        @Size(max = 2000, message = "Note must be 2000 characters or fewer.")
        String note
) {
}
