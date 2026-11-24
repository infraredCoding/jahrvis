package com.imraninfrared.jahrvis.dtos.studies;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoryDto(
        Long id,
        @NotBlank(message = "A category designation is required.")
        @Size(max = 120, message = "Designation must be 120 characters or fewer.")
        String name
) {
}
