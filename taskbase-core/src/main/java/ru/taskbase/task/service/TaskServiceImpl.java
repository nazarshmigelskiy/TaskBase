package ru.taskbase.task.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import ru.taskbase.exception.NotFoundException;
import ru.taskbase.storage.DataDirectory;
import ru.taskbase.task.KimRange;
import ru.taskbase.task.Task;
import ru.taskbase.task.TaskMapper;
import ru.taskbase.task.attachment.*;
import ru.taskbase.task.dto.NewTaskDto;
import ru.taskbase.task.dto.TaskDto;
import ru.taskbase.task.dto.TaskPageDto;
import ru.taskbase.task.dto.UpdateTaskDto;
import ru.taskbase.task.repository.TaskRepository;
import ru.taskbase.theme.Theme;
import ru.taskbase.theme.repository.ThemeRepository;
import ru.taskbase.util.OffsetPageRequest;

import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TaskServiceImpl implements TaskService {
    private final TaskRepository taskRepository;
    private final ThemeRepository themeRepository;
    private final AttachmentRepository attachmentRepository;
    private final DataDirectory dataDirectory;

    public record TaskAttachmentsDeleted(List<String> relativePaths) {
    }

    private final ApplicationEventPublisher eventPublisher;

    @Override
    @Transactional
    public TaskDto create(NewTaskDto newTask) {
        return create(newTask, List.of());
    }

    @Override
    @Transactional
    public TaskDto create(NewTaskDto newTask, List<PreparedAttachment> images) {
        Theme theme = themeRepository.findById(newTask.getTheme())
                .orElseThrow(() -> new NotFoundException("Тема не найдена"));

        Task task = TaskMapper.toTask(newTask);
        task.setTheme(theme);
        task.setCreatedOn(LocalDateTime.now());

        Task savedTask = taskRepository.save(task);
        saveAttachments(savedTask, images);
        return TaskMapper.toDto(savedTask);
    }

    private void saveAttachments(Task task, List<PreparedAttachment> images) {
        List<TaskAttachment> attachments = images.stream()
                .map(image -> new TaskAttachment(
                        null,
                        task,
                        image.relativePath(),
                        image.originalName(),
                        image.sortOrder()
                ))
                .toList();

        attachmentRepository.saveAll(attachments);
    }

    @Override
    @Transactional(readOnly = true)
    public TaskDto getById(long id) {
        return TaskMapper.toDto(taskRepository.findById(id).orElseThrow(
                () -> new NotFoundException("Задание не найдено"))
        );
    }

    @Override
    @Transactional(readOnly = true)
    public TaskPageDto getAll(int from, int size, String q, Long themeId, Integer kimNumber, String sources,
                              Boolean favorite, Boolean used) {
        OffsetPageRequest pageRequest = new OffsetPageRequest(from, size, Sort.by(
                Sort.Direction.DESC, "createdOn"));


        Page<Task> page = taskRepository.searchTasks(q.strip(), themeId, kimNumber, sources, favorite, used, pageRequest);


        return toTaskPage(page);
    }

    @Override
    @Transactional
    public TaskDto changeUsed(long id, Boolean used) {
        Task task = findTaskForUpdate(id);

        task.setUsed(used);
        return TaskMapper.toDto(task);
    }

    @Override
    @Transactional(readOnly = true)
    public TaskPageDto getFavorite(int from, int size) {
        OffsetPageRequest pageRequest = new OffsetPageRequest(from, size, Sort.by(
                Sort.Direction.DESC, "createdOn"));
        Page<Task> page = taskRepository.findAllByFavoriteTrue(pageRequest);

        return toTaskPage(page);
    }

    private TaskPageDto toTaskPage(Page<Task> page) {
        List<TaskDto> tasks = page.getContent().stream().map(TaskMapper::toDto).toList();
        if (tasks.isEmpty()) {
            return new TaskPageDto(tasks, page.getTotalElements(), Map.of());
        }

        List<Long> taskIds = tasks.stream().map(TaskDto::getId).toList();
        Map<Long, List<TaskAttachmentDto>> attachmentsByTaskId =
                attachmentRepository.findAllByTaskIdInOrderBySortOrderAsc(taskIds).stream()
                        .collect(Collectors.groupingBy(attachment -> attachment.getTask().getId(),
                                Collectors.mapping(AttachmentMapper::toDto, Collectors.toList())));
        return new TaskPageDto(tasks, page.getTotalElements(), attachmentsByTaskId);
    }

    @Override
    @Transactional
    public TaskDto changeFavorite(long id, Boolean favorite) {
        Task task = findTaskForUpdate(id);

        task.setFavorite(favorite);
        return TaskMapper.toDto(task);
    }

    @Override
    @Transactional
    public void delete(long id) {
        Task task = findTaskForUpdate(id);

        List<String> relativePaths = attachmentRepository.findRelativePathsByTaskId(id);
        taskRepository.delete(task);

        eventPublisher.publishEvent(new TaskAttachmentsDeleted(relativePaths));

    }

    @Override
    @Transactional
    public TaskDto update(long id, UpdateTaskDto dto) {
        return update(id, dto, List.of());
    }

    @Override
    @Transactional
    public TaskDto update(long id, UpdateTaskDto dto, List<PreparedAttachment> images) {
        Task task = findTaskForUpdate(id);
        Theme theme = themeRepository.findById(dto.themeId()).orElseThrow(
                () -> new NotFoundException("Тема не найдена"));
        KimRange range = KimRange.parse(dto.taskNumber());

        task.setDescription(dto.description());
        task.setTaskNumber(dto.taskNumber());
        task.setKimFrom(range.from());
        task.setKimTo(range.to());
        task.setTheme(theme);
        task.setSource(dto.source());
        task.setSourceYear(dto.sourceYear());
        task.setAnswer(dto.answer());

        if (!images.isEmpty()) {
            List<TaskAttachment> previous = attachmentRepository.findAllByTaskIdOrderBySortOrderAsc(id);
            List<String> previousPaths = previous.stream().map(TaskAttachment::getRelativePath).toList();
            attachmentRepository.deleteAll(previous);
            attachmentRepository.flush();
            saveAttachments(task, images);
            eventPublisher.publishEvent(new TaskAttachmentsDeleted(previousPaths));
        }

        return TaskMapper.toDto(task);
    }

    private Task findTaskForUpdate(long id) {
        return taskRepository.findForUpdate(id).orElseThrow(
                () -> new NotFoundException("Задание не найдено"));
    }

    @Override
    public List<String> getSources() {
        return taskRepository.findSources();
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void deleteAttachments(TaskAttachmentsDeleted event) {
        for (String relativePath : event.relativePaths()) {
            try {
                Files.deleteIfExists(dataDirectory.resolveAttachment(relativePath));
            } catch (IOException | IllegalArgumentException e) {
                log.warn("Не удалось удалить вложение {}", relativePath, e);
            }
        }
    }
}
