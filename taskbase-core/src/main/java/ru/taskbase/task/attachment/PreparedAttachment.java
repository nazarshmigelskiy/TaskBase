package ru.taskbase.task.attachment;

public record PreparedAttachment(
        String relativePath,
        String originalName,
        int sortOrder
) {}