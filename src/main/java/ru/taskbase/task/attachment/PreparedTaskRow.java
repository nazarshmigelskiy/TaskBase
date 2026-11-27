package ru.taskbase.task.attachment;

import ru.taskbase.task.importer.ExcelTaskRow;

import java.util.List;

public record PreparedTaskRow(
        ExcelTaskRow row,
        List<PreparedAttachment> attachments
) {}