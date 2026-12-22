package ru.taskbase.task.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record UpdateTaskDto(
        @NotBlank @Size(max = 5000) String description,
        @NotBlank @Size(max = 255) String taskNumber,
        @NotNull @Positive Long themeId,
        @Size(max = 255) String source,
        @Positive Integer sourceYear,
        @Size(max = 3000) String answer
) {
}
