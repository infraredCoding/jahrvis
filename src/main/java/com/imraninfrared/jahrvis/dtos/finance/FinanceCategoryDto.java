package com.imraninfrared.jahrvis.dtos.finance;

import com.imraninfrared.jahrvis.enums.finance.FinanceCategoryKind;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record FinanceCategoryDto(
        Long id,
        @NotBlank(message = "A category name is required.")
        @Size(max = 120, message = "Category name must be 120 characters or fewer.")
        String name,
        @NotNull(message = "A category kind is required.")
        FinanceCategoryKind kind,
        Boolean archived
) {
}
