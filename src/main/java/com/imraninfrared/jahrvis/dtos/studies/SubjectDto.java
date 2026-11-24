package com.imraninfrared.jahrvis.dtos.studies;

import com.imraninfrared.jahrvis.enums.studies.StudyStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record SubjectDto(
        Long id,
        @NotNull(message = "A category is required.")
        Long categoryId,
        @NotBlank(message = "A subject title is required.")
        @Size(max = 200, message = "Title must be 200 characters or fewer.")
        String title,
        @Size(max = 4000, message = "Description must be 4000 characters or fewer.")
        String description,
        StudyStatus status,
        List<@Valid ResourceDto> resources
) {
}
