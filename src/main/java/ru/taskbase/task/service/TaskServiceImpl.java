package ru.taskbase.task.service;

import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import ru.taskbase.exception.NotFoundException;
import ru.taskbase.task.KimRange;
import ru.taskbase.task.Task;
import ru.taskbase.task.TaskMapper;
import ru.taskbase.task.attachment.AttachmentRepository;
import ru.taskbase.task.dto.NewTaskDto;
import ru.taskbase.task.dto.TaskDto;
import ru.taskbase.task.dto.TaskPageDto;
import ru.taskbase.task.repository.TaskRepository;
import ru.taskbase.theme.Theme;
import ru.taskbase.theme.repository.ThemeRepository;
import ru.taskbase.util.OffsetPageRequest;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {
    private final TaskRepository taskRepository;
    private final ThemeRepository themeRepository;
    private final AttachmentRepository attachmentRepository;
    public record TaskAttachmentsDeleted(List<String> relativePaths) {}
    private final ApplicationEventPublisher eventPublisher;

    @Override
    @Transactional
    public TaskDto create(NewTaskDto newTask) {
        Theme theme = themeRepository.findById(newTask.getTheme()).orElseThrow(
                () -> new NotFoundException("Тема не найдена")
        );

        Task task = TaskMapper.toTask(newTask);
        task.setTheme(theme);
        task.setCreatedOn(LocalDateTime.now());

        return TaskMapper.toDto(taskRepository.save(task));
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
                              Boolean favorite) {
        OffsetPageRequest pageRequest = new OffsetPageRequest(from, size, Sort.by(
                Sort.Direction.DESC, "createdOn"));


        Page<Task> page = taskRepository.searchTasks(q.strip(), themeId, kimNumber, sources, favorite, pageRequest);


        return new TaskPageDto(page.getContent().stream()
                .map(TaskMapper::toDto)
                .toList(),
                page.getTotalElements());
    }

    @Override
    @Transactional
    public TaskDto changeUsed(long id, Boolean used) {
        Task task = taskRepository.findById(id).orElseThrow(
                () -> new NotFoundException("Задание не найдено")
        );

        task.setUsed(used);
        return TaskMapper.toDto(task);
    }

    @Override
    @Transactional(readOnly = true)
    public TaskPageDto getFavorite(int from, int size) {
        OffsetPageRequest pageRequest = new OffsetPageRequest(from, size, Sort.by(
                Sort.Direction.DESC, "createdOn"));
        Page<Task> page = taskRepository.findAllByFavoriteTrue(pageRequest);

        return new TaskPageDto(page.getContent().stream()
                .map(TaskMapper::toDto)
                .toList(),
                page.getTotalElements());
    }

    @Override
    @Transactional
    public TaskDto changeFavorite(long id, Boolean favorite) {
        Task task = taskRepository.findById(id).orElseThrow(
                () -> new NotFoundException("Задание не найдено")
        );

        task.setFavorite(favorite);
        return TaskMapper.toDto(task);
    }

    @Override
    @Transactional
    public void delete(long id) {
        Task task = taskRepository.findById(id).orElseThrow(
                () -> new NotFoundException("Задание не найдено")
        );

        List<String> relativePaths = attachmentRepository.findRelativePathsByTaskId(id);
        taskRepository.delete(task);

        eventPublisher.publishEvent(new TaskAttachmentsDeleted(relativePaths));

    }

    @Override
    public List<String> getSources() {
        return taskRepository.findSources();
    }

    @Override
    @Transactional
    public int backfillKimRanges() {
        int updated = 0;

        for (Task task : taskRepository.findAllByKimFromIsNullAndKimToIsNull()) {
            KimRange range = KimRange.parse(task.getTaskNumber());
            if (range.from() == null) {
                continue;
            }

            task.setKimFrom(range.from());
            task.setKimTo(range.to());
            updated++;
        }

        return updated;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void deleteAttachments(TaskAttachmentsDeleted event) {

        try {
            for (String relativePatch : event.relativePaths) {
                Files.deleteIfExists(Path.of("data").resolve(relativePatch));
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
