package ru.taskbase.task.dto;

import ru.taskbase.task.attachment.TaskAttachmentDto;

import java.util.List;
import java.util.Map;

public record TaskPageDto(
        List<TaskDto> items,
        long total,
        Map<Long, List<TaskAttachmentDto>> attachmentsByTaskId
) {
}
