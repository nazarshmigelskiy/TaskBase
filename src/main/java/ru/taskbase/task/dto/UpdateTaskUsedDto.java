package ru.taskbase.task.dto;

import jakarta.validation.constraints.NotNull;

public record UpdateTaskUsedDto(@NotNull Boolean used) {
}
