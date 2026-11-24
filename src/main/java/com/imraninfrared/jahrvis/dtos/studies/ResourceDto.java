package com.imraninfrared.jahrvis.dtos.studies;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ResourceDto(
        @Size(max = 120, message = "Resource label must be 120 characters or fewer.")
        String label,
        @NotBlank(message = "A resource URL is required.")
        @Size(max = 2048, message = "Resource URL must be 2048 characters or fewer.")
        @Pattern(regexp = "^https?://\\S+$", message = "Resource URL must start with http:// or https://.")
        String url
) {
}
