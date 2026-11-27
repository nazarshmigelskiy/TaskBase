package ru.taskbase.task.dto;

import jakarta.validation.constraints.NotNull;

public record UpdateTaskFavoriteDto(@NotNull Boolean favorite) {
}
