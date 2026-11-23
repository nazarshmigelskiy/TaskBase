package ru.taskbase.task.importer;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.taskbase.task.Task;
import ru.taskbase.task.repository.TaskRepository;
import ru.taskbase.theme.Theme;
import ru.taskbase.theme.repository.ThemeRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskImportServiceImpl implements TaskImportService{
    private final ThemeRepository themeRepository;
    private final TaskRepository taskRepository;


    @Override
    @Transactional
    public List<Task> importTasks(List<ExcelTaskRow> excelTaskRows) {
        List<Task> tasks = new ArrayList<>();

        for (ExcelTaskRow excelTaskRow : excelTaskRows) {
            Theme theme = themeRepository.findByName(excelTaskRow.themeName())
                    .orElseGet(
                            () -> themeRepository.save(new Theme(null, excelTaskRow.themeName())));
            Task task = new Task(
                    null,
                    excelTaskRow.description(),
                    excelTaskRow.taskNumber(),
                    excelTaskRow.source(),
                    theme,
                    false,
                    excelTaskRow.sourceYear(),
                    excelTaskRow.answer(),
                    LocalDateTime.now()
            );
            tasks.add(task);
        }

        return taskRepository.saveAll(tasks);
    }
}
