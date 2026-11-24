package ru.taskbase.task.importer;

import jakarta.persistence.Entity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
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
import java.util.OptionalInt;

@Service
@RequiredArgsConstructor
public class TaskImportServiceImpl implements TaskImportService{
    private final ThemeRepository themeRepository;
    private final TaskRepository taskRepository;
    @PersistenceContext
    private EntityManager entityManager;


    @Override
    @Transactional
    public OptionalInt importTasks(String fileHash, List<ExcelTaskRow> excelTaskRows) {
        ExcelImport existingImport = entityManager.find(ExcelImport.class, fileHash);

        if (existingImport != null) {
            return OptionalInt.empty();
        }

        entityManager.persist(new ExcelImport(fileHash));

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

        taskRepository.saveAll(tasks);

        return OptionalInt.of(tasks.size());
    }
}
