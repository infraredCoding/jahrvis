package com.imraninfrared.jahrvis.dtos.studies;

import com.imraninfrared.jahrvis.enums.studies.Priority;
import com.imraninfrared.jahrvis.enums.studies.TaskType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TaskDto(
        Long id,
        @NotNull(message = "A subject is required.")
        Long subjectId,
        @NotBlank(message = "A task title is required.")
        @Size(max = 200, message = "Title must be 200 characters or fewer.")
        String title,
        @Size(max = 4000, message = "Notes must be 4000 characters or fewer.")
        String notes,
        Priority priority,
        TaskType type,
        Boolean done,
        Integer totalUnits,
        Integer completedUnits,
        Boolean complete
) {
}
