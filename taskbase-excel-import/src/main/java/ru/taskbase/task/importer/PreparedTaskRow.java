package ru.taskbase.task.importer;

import ru.taskbase.task.attachment.PreparedAttachment;

import java.util.List;

public record PreparedTaskRow(
        ExcelTaskRow row,
        List<PreparedAttachment> attachments
) {}