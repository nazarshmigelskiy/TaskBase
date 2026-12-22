package ru.taskbase.task.importer;


import java.util.List;
import java.util.OptionalInt;

public interface TaskImportService {

    OptionalInt importTasks(String fileHash, List<PreparedTaskRow> rows);

    Boolean isImported(String fileHash);
}
