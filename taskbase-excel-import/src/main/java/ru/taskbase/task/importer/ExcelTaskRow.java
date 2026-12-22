package ru.taskbase.task.importer;


public record ExcelTaskRow(int rowNumber,
                           String themeName,
                           String taskNumber,
                           String description,
                           String answer,
                           String source,
                           Integer sourceYear,
                           String imagePath,
                           Integer imageCount) {
}
