package ru.taskbase.task.dto;

import java.util.List;

public record TaskPageDto(List<TaskDto> items, long total) {
}