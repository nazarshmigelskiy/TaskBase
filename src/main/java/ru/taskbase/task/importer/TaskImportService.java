package ru.taskbase.task.importer;

import ru.taskbase.task.attachment.PreparedTaskRow;

import java.util.List;
import java.util.OptionalInt;

public interface TaskImportService {

    OptionalInt importTasks(String fileHash, List<PreparedTaskRow> rows);

    Boolean isImported(String fileHash);
}
