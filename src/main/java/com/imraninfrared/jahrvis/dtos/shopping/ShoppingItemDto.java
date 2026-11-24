package com.imraninfrared.jahrvis.dtos.shopping;

import com.imraninfrared.jahrvis.enums.shopping.Priority;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ShoppingItemDto(
        Long id,
        @Size(max = 2048, message = "Image URL must be 2048 characters or fewer.")
        String imageUrl,
        @NotBlank(message = "An item title is required.")
        @Size(max = 200, message = "Title must be 200 characters or fewer.")
        String title,
        Priority priority,
        @NotNull(message = "A cost is required.")
        @DecimalMin(value = "0.01", message = "Cost must be greater than zero.")
        BigDecimal cost,
        @NotNull(message = "An eligibility threshold is required.")
        @DecimalMin(value = "0.01", message = "Eligibility must be greater than zero.")
        BigDecimal eligibility,
        @DecimalMin(value = "0", message = "Saved amount cannot be negative.")
        BigDecimal savedAmount,
        Boolean bought
) {
}
