package ru.taskbase.task.importer;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.taskbase.task.KimRange;
import ru.taskbase.task.Task;
import ru.taskbase.task.attachment.AttachmentRepository;
import ru.taskbase.task.attachment.PreparedAttachment;
import ru.taskbase.task.attachment.PreparedTaskRow;
import ru.taskbase.task.attachment.TaskAttachment;
import ru.taskbase.task.repository.TaskRepository;
import ru.taskbase.theme.Theme;
import ru.taskbase.theme.ThemeMapper;
import ru.taskbase.theme.repository.ThemeRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;
import java.util.regex.Matcher;

@Service
@RequiredArgsConstructor
public class TaskImportServiceImpl implements TaskImportService {
    private final ThemeRepository themeRepository;
    private final TaskRepository taskRepository;
    private final AttachmentRepository attachmentRepository;
    @PersistenceContext
    private EntityManager entityManager;


    @Override
    @Transactional
    public OptionalInt importTasks(String fileHash, List<PreparedTaskRow> preparedRows) {
        ExcelImport existingImport = entityManager.find(ExcelImport.class, fileHash);

        if (existingImport != null) {
            return OptionalInt.empty();
        }

        entityManager.persist(new ExcelImport(fileHash));

        List<Task> tasks = new ArrayList<>();
        List<TaskAttachment> attachments = new ArrayList<>();


        for (PreparedTaskRow preparedTaskRow : preparedRows) {
            ExcelTaskRow excelTaskRow = preparedTaskRow.row();
            Theme parsedTheme = ThemeMapper.parseName(excelTaskRow.themeName());
            Theme theme = themeRepository.findByName(parsedTheme.getName())
                    .orElseGet(() -> themeRepository.save(parsedTheme));

            KimRange range = KimRange.parse(excelTaskRow.taskNumber());
            Task task = new Task(
                    null,
                    excelTaskRow.description(),
                    excelTaskRow.taskNumber(),
                    excelTaskRow.source(),
                    theme,
                    false,
                    excelTaskRow.sourceYear(),
                    excelTaskRow.answer(),
                    LocalDateTime.now(),
                    range.from(),
                    range.to(),
                    false
            );
            tasks.add(task);
            for (PreparedAttachment image : preparedTaskRow.attachments()) {
                attachments.add(new TaskAttachment(
                        null,
                        task,
                        image.relativePath(),
                        image.originalName(),
                        image.sortOrder()
                ));
            }
        }

        taskRepository.saveAll(tasks);
        attachmentRepository.saveAll(attachments);

        return OptionalInt.of(tasks.size());
    }

    @Override
    @Transactional(readOnly = true)
    public Boolean isImported(String fileHash) {
        return entityManager.find(ExcelImport.class, fileHash) != null;
    }
}
