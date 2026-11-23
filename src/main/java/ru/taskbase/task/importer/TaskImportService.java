package ru.taskbase.task.importer;

import ru.taskbase.task.Task;

import java.util.List;

public interface TaskImportService {

    List<Task> importTasks(List<ExcelTaskRow> excelTaskRows);
}
